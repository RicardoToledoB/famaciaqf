package com.farmacia.v1.service;

import com.farmacia.v1.dto.MacroAnalysisHistoryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IMacroAnalysisHistoryService {
    MacroAnalysisHistoryDTO create(MacroAnalysisHistoryDTO dto);
    MacroAnalysisHistoryDTO getById(Integer id);
    List<MacroAnalysisHistoryDTO> getAll();
    List<MacroAnalysisHistoryDTO> getByAnalysis(Integer analysisId);
    Page<MacroAnalysisHistoryDTO> getAllPaginated(Pageable pageable);
    Page<MacroAnalysisHistoryDTO> getByAnalysisPaginated(Integer analysisId, Pageable pageable);
    Page<MacroAnalysisHistoryDTO> getByUserPaginated(Integer userId, Pageable pageable);
}
