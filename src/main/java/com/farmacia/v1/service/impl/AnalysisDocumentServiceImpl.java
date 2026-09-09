package com.farmacia.v1.service.impl;

import com.farmacia.v1.dto.AnalysisDTO;
import com.farmacia.v1.dto.AnalysisDocumentDTO;
import com.farmacia.v1.dto.UserDTO;
import com.farmacia.v1.entity.AnalysisDocumentEntity;
import com.farmacia.v1.repository.AnalysisDocumentRepository;
import com.farmacia.v1.repository.AnalysisRepository;
import com.farmacia.v1.repository.UserRepository;
import com.farmacia.v1.service.IAnalysisDocumentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnalysisDocumentServiceImpl implements IAnalysisDocumentService {

    private final AnalysisDocumentRepository repository;
    private final AnalysisRepository analysisRepository;
    private final UserRepository userRepository;

    public AnalysisDocumentServiceImpl(AnalysisDocumentRepository repository,
                                       AnalysisRepository analysisRepository,
                                       UserRepository userRepository) {
        this.repository = repository;
        this.analysisRepository = analysisRepository;
        this.userRepository = userRepository;
    }

    private AnalysisDocumentDTO mapToDTO(AnalysisDocumentEntity e) {
        return AnalysisDocumentDTO.builder()
                .id(e.getId())
                .name(e.getName())
                .type(e.getType())
                .path(e.getPath())
                .size(e.getSize())
                .description(e.getDescription())
                .analysis(e.getAnalysis() != null ?
                        AnalysisDTO.builder().id(e.getAnalysis().getId()).build() : null)
                .user(e.getUser() != null ?
                        UserDTO.builder().id(e.getUser().getId()).build() : null)
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .deletedAt(e.getDeletedAt())
                .build();
    }

    private AnalysisDocumentEntity mapToEntity(AnalysisDocumentDTO d) {
        return AnalysisDocumentEntity.builder()
                .id(d.getId())
                .name(d.getName())
                .type(d.getType())
                .path(d.getPath())
                .size(d.getSize())
                .description(d.getDescription())
                .analysis(d.getAnalysis() != null && d.getAnalysis().getId() != null
                        ? analysisRepository.findById(d.getAnalysis().getId()).orElse(null) : null)
                .user(d.getUser() != null && d.getUser().getId() != null
                        ? userRepository.findById(d.getUser().getId()).orElse(null) : null)
                .createdAt(d.getCreatedAt())
                .updatedAt(d.getUpdatedAt())
                .deletedAt(d.getDeletedAt())
                .build();
    }

    @Override
    public AnalysisDocumentDTO create(AnalysisDocumentDTO dto) {
        var saved = repository.save(mapToEntity(dto));
        return mapToDTO(saved);
    }

    @Override
    public AnalysisDocumentDTO update(Integer id, AnalysisDocumentDTO dto) {
        var entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Documento de análisis no encontrado"));

        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setType(dto.getType());
        entity.setPath(dto.getPath());
        entity.setSize(dto.getSize());

        if (dto.getAnalysis() != null && dto.getAnalysis().getId() != null) {
            entity.setAnalysis(analysisRepository.findById(dto.getAnalysis().getId()).orElse(null));
        }
        if (dto.getUser() != null && dto.getUser().getId() != null) {
            entity.setUser(userRepository.findById(dto.getUser().getId()).orElse(null));
        }

        return mapToDTO(repository.save(entity));
    }

    @Override
    public AnalysisDocumentDTO getById(Integer id) {
        return repository.findById(id).map(this::mapToDTO)
                .orElseThrow(() -> new RuntimeException("Documento de análisis no encontrado"));
    }

    @Override
    public List<AnalysisDocumentDTO> getAll() {
        return repository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public void delete(Integer id) {
        repository.deleteById(id);
    }

    @Override
    public List<AnalysisDocumentDTO> listAll() {
        return repository.findAllIncludingDeleted().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public List<AnalysisDocumentDTO> listActive() {
        return repository.findAllActive().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public List<AnalysisDocumentDTO> listDeleted() {
        return repository.findAllDeleted().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public void restore(Integer id) {
        var entity = repository.findAnyById(id)
                .orElseThrow(() -> new RuntimeException("Documento de análisis no encontrado"));
        entity.setDeletedAt(null);
        repository.save(entity);
    }

    @Override
    public Page<AnalysisDocumentDTO> getAllPaginated(String name, Pageable pageable) {
        return repository.search(name, pageable).map(this::mapToDTO);
    }

    @Override
    public Page<AnalysisDocumentDTO> getAllPaginated(Pageable pageable) {
        return repository.findAllPaginated(pageable).map(this::mapToDTO);
    }

    @Override
    public Page<AnalysisDocumentDTO> getAllPaginatedByAnalysis(Integer analysisId, Pageable pageable) {
        return repository.searchByAnalysis(analysisId, pageable).map(this::mapToDTO);
    }

    @Override
    public List<AnalysisDocumentDTO> findByAnalysis(Integer analysisId) {
        return repository.findByAnalysis_Id(analysisId)
                .stream().map(this::mapToDTO).collect(Collectors.toList());
    }
}
