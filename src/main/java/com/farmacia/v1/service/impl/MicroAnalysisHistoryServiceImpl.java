package com.farmacia.v1.service.impl;

import com.farmacia.v1.dto.AnalysisDTO;
import com.farmacia.v1.dto.MicroAnalysisDTO;
import com.farmacia.v1.dto.MicroAnalysisHistoryDTO;
import com.farmacia.v1.dto.UserDTO;
import com.farmacia.v1.entity.MicroAnalysisHistoryEntity;
import com.farmacia.v1.repository.AnalysisRepository;
import com.farmacia.v1.repository.MicroAnalysisHistoryRepository;
import com.farmacia.v1.repository.MicroAnalysisRepository;
import com.farmacia.v1.repository.UserRepository;
import com.farmacia.v1.service.IMicroAnalysisHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MicroAnalysisHistoryServiceImpl implements IMicroAnalysisHistoryService {

    private final MicroAnalysisHistoryRepository repository;
    private final MicroAnalysisRepository microAnalysisRepository;
    private final AnalysisRepository analysisRepository;
    private final UserRepository userRepository;

    public MicroAnalysisHistoryServiceImpl(MicroAnalysisHistoryRepository repository,
                                           MicroAnalysisRepository microAnalysisRepository,
                                           AnalysisRepository analysisRepository,
                                           UserRepository userRepository) {
        this.repository = repository;
        this.microAnalysisRepository = microAnalysisRepository;
        this.analysisRepository = analysisRepository;
        this.userRepository = userRepository;
    }

    private MicroAnalysisHistoryDTO mapToDTO(MicroAnalysisHistoryEntity e) {
        return MicroAnalysisHistoryDTO.builder()
                .id(e.getId())
                .microanalysis(e.getMicroanalysis() != null ? MicroAnalysisDTO.builder().id(e.getMicroanalysis().getId()).build() : null)
                .analysis(e.getAnalysis() != null ? AnalysisDTO.builder().id(e.getAnalysis().getId()).build() : null)
                .oldData(e.getOldData())
                .newData(e.getNewData())
                .changedByUser(e.getChangedByUser() != null ? UserDTO.builder().id(e.getChangedByUser().getId()).build() : null)
                .changeReason(e.getChangeReason())
                .changedAt(e.getChangedAt())
                .build();
    }

    private MicroAnalysisHistoryEntity mapToEntity(MicroAnalysisHistoryDTO d) {
        return MicroAnalysisHistoryEntity.builder()
                .id(d.getId())
                .microanalysis(d.getMicroanalysis() != null && d.getMicroanalysis().getId() != null
                        ? microAnalysisRepository.findById(d.getMicroanalysis().getId()).orElse(null) : null)
                .analysis(d.getAnalysis() != null && d.getAnalysis().getId() != null
                        ? analysisRepository.findById(d.getAnalysis().getId()).orElse(null) : null)
                .oldData(d.getOldData())
                .newData(d.getNewData())
                .changedByUser(d.getChangedByUser() != null && d.getChangedByUser().getId() != null
                        ? userRepository.findById(d.getChangedByUser().getId()).orElse(null) : null)
                .changeReason(d.getChangeReason())
                .changedAt(d.getChangedAt())
                .build();
    }

    @Override
    public MicroAnalysisHistoryDTO create(MicroAnalysisHistoryDTO dto) {
        return mapToDTO(repository.save(mapToEntity(dto)));
    }

    @Override
    public MicroAnalysisHistoryDTO getById(Integer id) {
        return repository.findById(id).map(this::mapToDTO)
                .orElseThrow(() -> new RuntimeException("Historial microscópico no encontrado"));
    }

    @Override
    public List<MicroAnalysisHistoryDTO> getAll() {
        return repository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public List<MicroAnalysisHistoryDTO> getByAnalysis(Integer analysisId) {
        return repository.findByAnalysis_IdOrderByChangedAtDesc(analysisId)
                .stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public List<MicroAnalysisHistoryDTO> getByMicroanalysis(Integer microanalysisId) {
        return repository.findByMicroanalysis_IdOrderByChangedAtDesc(microanalysisId)
                .stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public Page<MicroAnalysisHistoryDTO> getAllPaginated(Pageable pageable) {
        return repository.findAll(pageable).map(this::mapToDTO);
    }

    @Override
    public Page<MicroAnalysisHistoryDTO> getByAnalysisPaginated(Integer analysisId, Pageable pageable) {
        return repository.findByAnalysis_Id(analysisId, pageable).map(this::mapToDTO);
    }

    @Override
    public Page<MicroAnalysisHistoryDTO> getByMicroanalysisPaginated(Integer microanalysisId, Pageable pageable) {
        return repository.findByMicroanalysis_Id(microanalysisId, pageable).map(this::mapToDTO);
    }

    @Override
    public Page<MicroAnalysisHistoryDTO> getByUserPaginated(Integer userId, Pageable pageable) {
        return repository.findByChangedByUser_Id(userId, pageable).map(this::mapToDTO);
    }
}
