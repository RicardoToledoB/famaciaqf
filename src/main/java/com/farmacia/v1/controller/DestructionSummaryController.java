package com.farmacia.v1.controller;

import com.farmacia.v1.dto.DestructionSummaryDTO.*;
import com.farmacia.v1.service.impl.DestructionSummaryServiceImpl;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/destruction_summaries")
@PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRATIVO')")
public class DestructionSummaryController {
    private final DestructionSummaryServiceImpl service;
    public DestructionSummaryController(DestructionSummaryServiceImpl service) { this.service=service; }
    @PostMapping
    public ResponseEntity<Detail> create(@Valid @RequestBody Request body, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(body, principal.getName()));
    }
    @GetMapping({"", "/getAllPaginated"})
    public Page<Header> list(@RequestParam(required=false) String actNumber, @RequestParam(required=false) String state,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return service.list(actNumber,state,paging(page,size).withSort(Sort.by(Sort.Direction.DESC,"id")));
    }
    @GetMapping("/eligible-headers")
    public Page<Candidate> candidates(@RequestParam(required=false) Long summaryId,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) {
        return service.candidates(summaryId,paging(page,size));
    }
    @GetMapping("/{id}") public Detail get(@PathVariable Long id) { return service.get(id); }
    @PutMapping("/{id}") public Detail update(@PathVariable Long id,@Valid @RequestBody Request body) { return service.update(id,body); }
    @PostMapping("/{id}/emit") public Detail emit(@PathVariable Long id) { return service.emit(id); }
    @PostMapping("/{id}/annul") @PreAuthorize("hasRole('ADMIN')") public Detail annul(@PathVariable Long id) { return service.annul(id); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { service.deleteDraft(id); }
    @GetMapping("/{id}/traceability")
    public Page<Trace> trace(@PathVariable Long id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size) {
        return service.trace(id,paging(page,size));
    }
    private PageRequest paging(int page,int size) {
        if(page<0 || size<1 || size>200) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"page >= 0 y size entre 1 y 200");
        return PageRequest.of(page,size);
    }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String,Object>> status(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("status",e.getStatusCode().value(),"message",e.getReason()==null?"Solicitud no válida":e.getReason()));
    }
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<Map<String,Object>> constraint() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("status",409,"message","Conflicto de integridad: revise el número y las relaciones del acta"));
    }
}
