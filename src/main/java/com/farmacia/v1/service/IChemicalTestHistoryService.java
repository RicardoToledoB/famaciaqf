package com.farmacia.v1.service;

import com.farmacia.v1.dto.ChemicalTestHistoryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IChemicalTestHistoryService {
    ChemicalTestHistoryDTO create(ChemicalTestHistoryDTO dto);
    ChemicalTestHistoryDTO getById(Integer id);
    List<ChemicalTestHistoryDTO> getAll();
    List<ChemicalTestHistoryDTO> getByAnalysis(Integer analysisId);
    List<ChemicalTestHistoryDTO> getByChemicalTest(Integer chemicalTestId);
    Page<ChemicalTestHistoryDTO> getAllPaginated(Pageable pageable);
    Page<ChemicalTestHistoryDTO> getByAnalysisPaginated(Integer analysisId, Pageable pageable);
    Page<ChemicalTestHistoryDTO> getByChemicalTestPaginated(Integer chemicalTestId, Pageable pageable);
    Page<ChemicalTestHistoryDTO> getByUserPaginated(Integer userId, Pageable pageable);
}
