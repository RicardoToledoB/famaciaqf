package com.farmacia.v1.service;

import com.farmacia.v1.dto.MicroAnalysisHistoryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IMicroAnalysisHistoryService {
    MicroAnalysisHistoryDTO create(MicroAnalysisHistoryDTO dto);
    MicroAnalysisHistoryDTO getById(Integer id);
    List<MicroAnalysisHistoryDTO> getAll();
    List<MicroAnalysisHistoryDTO> getByAnalysis(Integer analysisId);
    List<MicroAnalysisHistoryDTO> getByMicroanalysis(Integer microanalysisId);
    Page<MicroAnalysisHistoryDTO> getAllPaginated(Pageable pageable);
    Page<MicroAnalysisHistoryDTO> getByAnalysisPaginated(Integer analysisId, Pageable pageable);
    Page<MicroAnalysisHistoryDTO> getByMicroanalysisPaginated(Integer microanalysisId, Pageable pageable);
    Page<MicroAnalysisHistoryDTO> getByUserPaginated(Integer userId, Pageable pageable);
}
