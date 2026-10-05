package com.farmacia.v1.service.impl;

import com.farmacia.v1.dto.AnalysisDTO;
import com.farmacia.v1.dto.MacroAnalysisHistoryDTO;
import com.farmacia.v1.dto.UserDTO;
import com.farmacia.v1.entity.MacroAnalysisHistoryEntity;
import com.farmacia.v1.repository.AnalysisRepository;
import com.farmacia.v1.repository.MacroAnalysisHistoryRepository;
import com.farmacia.v1.repository.UserRepository;
import com.farmacia.v1.service.IMacroAnalysisHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MacroAnalysisHistoryServiceImpl implements IMacroAnalysisHistoryService {

    private final MacroAnalysisHistoryRepository repository;
    private final AnalysisRepository analysisRepository;
    private final UserRepository userRepository;

    public MacroAnalysisHistoryServiceImpl(MacroAnalysisHistoryRepository repository,
                                           AnalysisRepository analysisRepository,
                                           UserRepository userRepository) {
        this.repository = repository;
        this.analysisRepository = analysisRepository;
        this.userRepository = userRepository;
    }

    private MacroAnalysisHistoryDTO mapToDTO(MacroAnalysisHistoryEntity e) {
        return MacroAnalysisHistoryDTO.builder()
                .id(e.getId())
                .analysis(e.getAnalysis() != null ? AnalysisDTO.builder().id(e.getAnalysis().getId()).build() : null)
                .oldData(e.getOldData())
                .newData(e.getNewData())
                .changedByUser(e.getChangedByUser() != null ? UserDTO.builder().id(e.getChangedByUser().getId()).build() : null)
                .changeReason(e.getChangeReason())
                .changedAt(e.getChangedAt())
                .build();
    }

    private MacroAnalysisHistoryEntity mapToEntity(MacroAnalysisHistoryDTO d) {
        return MacroAnalysisHistoryEntity.builder()
                .id(d.getId())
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
    public MacroAnalysisHistoryDTO create(MacroAnalysisHistoryDTO dto) {
        return mapToDTO(repository.save(mapToEntity(dto)));
    }

    @Override
    public MacroAnalysisHistoryDTO getById(Integer id) {
        return repository.findById(id).map(this::mapToDTO)
                .orElseThrow(() -> new RuntimeException("Historial macroscópico no encontrado"));
    }

    @Override
    public List<MacroAnalysisHistoryDTO> getAll() {
        return repository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public List<MacroAnalysisHistoryDTO> getByAnalysis(Integer analysisId) {
        return repository.findByAnalysis_IdOrderByChangedAtDesc(analysisId)
                .stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public Page<MacroAnalysisHistoryDTO> getAllPaginated(Pageable pageable) {
        return repository.findAll(pageable).map(this::mapToDTO);
    }

    @Override
    public Page<MacroAnalysisHistoryDTO> getByAnalysisPaginated(Integer analysisId, Pageable pageable) {
        return repository.findByAnalysis_Id(analysisId, pageable).map(this::mapToDTO);
    }

    @Override
    public Page<MacroAnalysisHistoryDTO> getByUserPaginated(Integer userId, Pageable pageable) {
        return repository.findByChangedByUser_Id(userId, pageable).map(this::mapToDTO);
    }
}
