package com.farmacia.v1.service.impl;

import com.farmacia.v1.dto.DestructionSummaryDTO.*;
import com.farmacia.v1.entity.DestructionSummaryEntity;
import com.farmacia.v1.entity.DestructionSummaryItemEntity;
import com.farmacia.v1.repository.*;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly=true)
public class DestructionSummaryServiceImpl {
    public static final String BORRADOR="BORRADOR", EMITIDA="EMITIDA", ANULADA="ANULADA";
    private final DestructionSummaryRepository summaries;
    private final DestructionSummaryItemRepository items;
    private final UserRepository users;
    private final MethodDestructionRepository methods;
    private final JdbcTemplate jdbc;

    public DestructionSummaryServiceImpl(DestructionSummaryRepository summaries,
            DestructionSummaryItemRepository items, UserRepository users,
            MethodDestructionRepository methods, JdbcTemplate jdbc) {
        this.summaries=summaries; this.items=items; this.users=users; this.methods=methods; this.jdbc=jdbc;
    }

    public Page<Header> list(String actNumber, String state, Pageable pageable) {
        if (state != null && !Set.of(BORRADOR, EMITIDA, ANULADA).contains(state))
            throw error(HttpStatus.BAD_REQUEST, "Estado no reconocido");
        return summaries.search(actNumber, state, pageable).map(this::header);
    }
    public Detail get(Long id) { return detail(active(id)); }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Detail create(Request request, String email) {
        Set<Integer> ids = validatedIds(request);
        String number = request.actNumber().trim();
        if (summaries.existsByActNumber(number)) throw conflict("Número de acta resumen ya utilizado");
        Integer user = users.findByEmailIgnoreCase(email).orElseThrow(() -> error(HttpStatus.FORBIDDEN, "Usuario no disponible")).getId();
        validateMethod(request.methodDestructionId());
        Map<Integer,String> sources = lockAndValidate(ids, 0L);
        DestructionSummaryEntity s = new DestructionSummaryEntity();
        apply(s, request); s.setState(BORRADOR); s.setUserId(user);
        s = summaries.saveAndFlush(s);
        for (Integer id : ids) add(s.getId(), id, sources.get(id));
        items.flush();
        return detail(s);
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Detail update(Long id, Request request) {
        DestructionSummaryEntity s = locked(id); requireDraft(s);
        Set<Integer> desired = validatedIds(request);
        if (summaries.existsByActNumberAndIdNot(request.actNumber().trim(), id)) throw conflict("Número de acta resumen ya utilizado");
        validateMethod(request.methodDestructionId());
        Map<Integer,DestructionSummaryItemEntity> old = items.findByDestructionSummaryIdOrderByIdAsc(id).stream()
                .collect(Collectors.toMap(DestructionSummaryItemEntity::getDestructionHeaderId, Function.identity()));
        // Bloqueo estable de todas las actas involucradas, incluso las que salen del borrador.
        Set<Integer> lockIds = new TreeSet<>(desired); lockIds.addAll(old.keySet());
        Map<Integer,String> sources = new HashMap<>();
        for (Integer headerId : lockIds) {
            Source source = lockSource(headerId);
            if (desired.contains(headerId)) { validateSource(source, headerId, id); sources.put(headerId, source.number()); }
        }
        for (var previous : old.values()) if (!desired.contains(previous.getDestructionHeaderId())) items.delete(previous);
        for (Integer headerId : desired) if (!old.containsKey(headerId)) add(id, headerId, sources.get(headerId));
        apply(s, request); s.setUpdatedAt(LocalDateTime.now());
        summaries.saveAndFlush(s); items.flush();
        return detail(s);
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Detail emit(Long id) {
        DestructionSummaryEntity s = locked(id); requireDraft(s);
        if (s.getMethodDestructionId() == null) throw error(HttpStatus.BAD_REQUEST, "Se requiere método de destrucción para emitir");
        validateMethod(s.getMethodDestructionId());
        List<DestructionSummaryItemEntity> links = items.findByDestructionSummaryIdOrderByIdAsc(id);
        if (links.isEmpty()) throw conflict("El resumen no tiene actas individuales");
        Map<Integer,String> sources=lockAndValidate(links.stream().map(DestructionSummaryItemEntity::getDestructionHeaderId)
                .collect(Collectors.toCollection(TreeSet::new)), id);
        for (var link: links) if (!Objects.equals(sources.get(link.getDestructionHeaderId()), link.getSourceActNumber()))
            throw conflict("El número original del acta cambió: " + link.getDestructionHeaderId() + ". Retire y vuelva a incorporar el acta en el borrador.");
        s.setState(EMITIDA); summaries.saveAndFlush(s); return detail(s);
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Detail annul(Long id) {
        DestructionSummaryEntity s = locked(id);
        if (!EMITIDA.equals(s.getState())) throw conflict("Solo se puede anular un resumen emitido");
        lockLinkedSources(id);
        s.setState(ANULADA); summaries.saveAndFlush(s); return detail(s);
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public void deleteDraft(Long id) {
        DestructionSummaryEntity s = locked(id); requireDraft(s); lockLinkedSources(id);
        s.setDeletedAt(LocalDateTime.now()); summaries.saveAndFlush(s);
    }

    // Las consultas directas conservan referencias a registros eliminados lógicamente.
    public Page<Trace> trace(Long id, Pageable pageable) {
        active(id);
        String from="""
            FROM destruction_summary_items i
            JOIN destructions_headers h ON h.id=i.destruction_header_id
            LEFT JOIN destructions_details d ON d.destruction_header_id=h.id
            LEFT JOIN substances b ON b.id=d.substance_id
            WHERE i.destruction_summary_id=?
            """;
        Long total=jdbc.queryForObject("SELECT COUNT(*) " + from, Long.class, id);
        List<Trace> content=jdbc.query("""
            SELECT i.id item_id, h.id header_id, i.source_act_number, h.act_number current_number,
                   h.state header_state, h.date_destruction original_date, h.deleted_at header_deleted,
                   d.id detail_id, d.deleted_at detail_deleted, d.substance_id, b.nue, b.nsubstance,
                   b.deleted_at substance_deleted, d.storage_id, d.state detail_state, d.weight,
                   d.measurement_type, d.unit_quantity
            """ + from + " ORDER BY i.id, d.id LIMIT ? OFFSET ?", (rs,n)->new Trace(
                rs.getLong("item_id"), rs.getInt("header_id"), rs.getString("source_act_number"),
                rs.getString("current_number"), rs.getString("header_state"), rs.getString("original_date"),
                rs.getTimestamp("header_deleted")!=null, rs.getObject("detail_id",Integer.class),
                rs.getTimestamp("detail_deleted")!=null, rs.getObject("substance_id",Integer.class),
                rs.getString("nue"), rs.getString("nsubstance"), rs.getTimestamp("substance_deleted")!=null,
                rs.getObject("storage_id",Integer.class), rs.getString("detail_state"), rs.getString("weight"),
                rs.getString("measurement_type"), rs.getString("unit_quantity")), id, pageable.getPageSize(), pageable.getOffset());
        return new PageImpl<>(content,pageable,total==null?0:total);
    }

    public Page<Candidate> candidates(Long summaryId, Pageable pageable) {
        if (summaryId != null) active(summaryId);
        String from="""
            FROM destructions_headers h
            WHERE h.deleted_at IS NULL AND h.act_number IS NOT NULL
              AND CHAR_LENGTH(TRIM(h.act_number)) BETWEEN 1 AND 100
              AND CHAR_LENGTH(h.act_number)<=100
              AND NOT EXISTS (SELECT 1 FROM destruction_summary_items i
                  JOIN destruction_summaries s ON s.id=i.destruction_summary_id
                  WHERE i.destruction_header_id=h.id AND s.deleted_at IS NULL
                    AND s.state <> 'ANULADA' AND s.id<>?)
            """;
        long except=summaryId==null?0L:summaryId;
        Long total=jdbc.queryForObject("SELECT COUNT(*) " + from, Long.class, except);
        List<Candidate> rows=jdbc.query("SELECT h.id,h.act_number,h.date_destruction,h.state,h.method_destruction_id " + from + " ORDER BY h.id DESC LIMIT ? OFFSET ?",
            (rs,n)->new Candidate(rs.getInt("id"),rs.getString("act_number"),rs.getString("date_destruction"),rs.getString("state"),rs.getObject("method_destruction_id",Integer.class)), except,pageable.getPageSize(),pageable.getOffset());
        return new PageImpl<>(rows,pageable,total==null?0:total);
    }

    private record Source(String number, boolean deleted) {}
    private Source lockSource(Integer id) {
        List<Source> rows=jdbc.query("SELECT act_number,deleted_at FROM destructions_headers WHERE id=? FOR UPDATE",
                (rs,n)->new Source(rs.getString(1),rs.getTimestamp(2)!=null),id);
        if (rows.isEmpty()) throw error(HttpStatus.NOT_FOUND,"Acta individual inexistente: " + id);
        return rows.get(0);
    }
    private void validateSource(Source source, Integer id, Long exclude) {
        if (source.deleted()) throw conflict("Acta individual eliminada: " + id);
        if (source.number()==null || source.number().isBlank() || source.number().length()>100)
            throw error(HttpStatus.BAD_REQUEST,"Número de acta individual vacío o superior a 100 caracteres: " + id);
        if (items.countOtherActive(id,exclude)>0) throw conflict("Acta individual ya incluida en otro resumen vigente: " + id);
    }
    private Map<Integer,String> lockAndValidate(Set<Integer> ids, Long exclude) {
        Map<Integer,String> sources=new HashMap<>();
        for (Integer id : new TreeSet<>(ids)) { Source source=lockSource(id); validateSource(source,id,exclude); sources.put(id,source.number()); }
        return sources;
    }
    private void lockLinkedSources(Long id) {
        var sorted=items.findByDestructionSummaryIdOrderByIdAsc(id).stream().map(DestructionSummaryItemEntity::getDestructionHeaderId).collect(Collectors.toCollection(TreeSet::new));
        for (Integer source: sorted) lockSource(source);
    }
    private Set<Integer> validatedIds(Request request) {
        List<Integer> ids=request.destructionHeaderIds();
        if (ids==null || ids.isEmpty() || ids.size()>200 || ids.stream().anyMatch(i->i==null || i<=0))
            throw error(HttpStatus.BAD_REQUEST,"Se requieren entre 1 y 200 actas individuales válidas");
        Set<Integer> unique=new TreeSet<>(ids);
        if (unique.size()!=ids.size()) throw error(HttpStatus.BAD_REQUEST,"La solicitud contiene actas repetidas");
        return unique;
    }
    private void validateMethod(Integer id) {
        if (id!=null && methods.findById(id).isEmpty()) throw error(HttpStatus.NOT_FOUND,"Método de destrucción inexistente o eliminado");
    }
    private void add(Long summary, Integer source, String number) {
        var i=new DestructionSummaryItemEntity(); i.setDestructionSummaryId(summary); i.setDestructionHeaderId(source); i.setSourceActNumber(number); items.save(i);
    }
    private void apply(DestructionSummaryEntity s, Request r) {
        s.setActNumber(r.actNumber().trim()); s.setDateDestruction(r.dateDestruction()); s.setObservation(r.observation()); s.setMethodDestructionId(r.methodDestructionId());
    }
    private DestructionSummaryEntity active(Long id) { return summaries.findByIdAndDeletedAtIsNull(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Acta resumen no encontrada")); }
    private DestructionSummaryEntity locked(Long id) { return summaries.lockActive(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Acta resumen no encontrada")); }
    private void requireDraft(DestructionSummaryEntity s) { if (!BORRADOR.equals(s.getState())) throw conflict("Solo se puede modificar o eliminar un borrador"); }
    private Header header(DestructionSummaryEntity s) { return new Header(s.getId(),s.getActNumber(),s.getDateDestruction(),s.getObservation(),s.getState(),s.getMethodDestructionId(),s.getUserId(),s.getCreatedAt(),s.getUpdatedAt(),s.getDeletedAt()); }
    private Detail detail(DestructionSummaryEntity s) { return new Detail(header(s),items.findByDestructionSummaryIdOrderByIdAsc(s.getId()).stream().map(i->new Item(i.getId(),i.getDestructionSummaryId(),i.getDestructionHeaderId(),i.getSourceActNumber(),i.getCreatedAt())).toList()); }
    private ResponseStatusException conflict(String message) { return error(HttpStatus.CONFLICT,message); }
    private ResponseStatusException error(HttpStatus status,String message) { return new ResponseStatusException(status,message); }
}
