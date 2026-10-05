package com.farmacia.v1.service.impl;

import com.farmacia.v1.dto.AnalysisDTO;
import com.farmacia.v1.dto.ChemicalTestDTO;
import com.farmacia.v1.dto.ChemicalTestHistoryDTO;
import com.farmacia.v1.dto.UserDTO;
import com.farmacia.v1.entity.ChemicalTestHistoryEntity;
import com.farmacia.v1.repository.AnalysisRepository;
import com.farmacia.v1.repository.ChemicalTestHistoryRepository;
import com.farmacia.v1.repository.ChemicalTestRepository;
import com.farmacia.v1.repository.UserRepository;
import com.farmacia.v1.service.IChemicalTestHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChemicalTestHistoryServiceImpl implements IChemicalTestHistoryService {

    private final ChemicalTestHistoryRepository repository;
    private final ChemicalTestRepository chemicalTestRepository;
    private final AnalysisRepository analysisRepository;
    private final UserRepository userRepository;

    public ChemicalTestHistoryServiceImpl(ChemicalTestHistoryRepository repository,
                                          ChemicalTestRepository chemicalTestRepository,
                                          AnalysisRepository analysisRepository,
                                          UserRepository userRepository) {
        this.repository = repository;
        this.chemicalTestRepository = chemicalTestRepository;
        this.analysisRepository = analysisRepository;
        this.userRepository = userRepository;
    }

    private ChemicalTestHistoryDTO mapToDTO(ChemicalTestHistoryEntity e) {
        return ChemicalTestHistoryDTO.builder()
                .id(e.getId())
                .chemicalTest(e.getChemicalTest() != null ? ChemicalTestDTO.builder().id(e.getChemicalTest().getId()).build() : null)
                .analysis(e.getAnalysis() != null ? AnalysisDTO.builder().id(e.getAnalysis().getId()).build() : null)
                .oldData(e.getOldData())
                .newData(e.getNewData())
                .changedByUser(e.getChangedByUser() != null ? UserDTO.builder().id(e.getChangedByUser().getId()).build() : null)
                .changeReason(e.getChangeReason())
                .changedAt(e.getChangedAt())
                .build();
    }

    private ChemicalTestHistoryEntity mapToEntity(ChemicalTestHistoryDTO d) {
        return ChemicalTestHistoryEntity.builder()
                .id(d.getId())
                .chemicalTest(d.getChemicalTest() != null && d.getChemicalTest().getId() != null
                        ? chemicalTestRepository.findById(d.getChemicalTest().getId()).orElse(null) : null)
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
    public ChemicalTestHistoryDTO create(ChemicalTestHistoryDTO dto) {
        return mapToDTO(repository.save(mapToEntity(dto)));
    }

    @Override
    public ChemicalTestHistoryDTO getById(Integer id) {
        return repository.findById(id).map(this::mapToDTO)
                .orElseThrow(() -> new RuntimeException("Historial de ensayo químico no encontrado"));
    }

    @Override
    public List<ChemicalTestHistoryDTO> getAll() {
        return repository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public List<ChemicalTestHistoryDTO> getByAnalysis(Integer analysisId) {
        return repository.findByAnalysis_IdOrderByChangedAtDesc(analysisId)
                .stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public List<ChemicalTestHistoryDTO> getByChemicalTest(Integer chemicalTestId) {
        return repository.findByChemicalTest_IdOrderByChangedAtDesc(chemicalTestId)
                .stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public Page<ChemicalTestHistoryDTO> getAllPaginated(Pageable pageable) {
        return repository.findAll(pageable).map(this::mapToDTO);
    }

    @Override
    public Page<ChemicalTestHistoryDTO> getByAnalysisPaginated(Integer analysisId, Pageable pageable) {
        return repository.findByAnalysis_Id(analysisId, pageable).map(this::mapToDTO);
    }

    @Override
    public Page<ChemicalTestHistoryDTO> getByChemicalTestPaginated(Integer chemicalTestId, Pageable pageable) {
        return repository.findByChemicalTest_Id(chemicalTestId, pageable).map(this::mapToDTO);
    }

    @Override
    public Page<ChemicalTestHistoryDTO> getByUserPaginated(Integer userId, Pageable pageable) {
        return repository.findByChangedByUser_Id(userId, pageable).map(this::mapToDTO);
    }
}
