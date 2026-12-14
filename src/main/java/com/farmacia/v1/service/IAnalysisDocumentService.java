package com.farmacia.v1.service;

import com.farmacia.v1.dto.AnalysisDocumentDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IAnalysisDocumentService {
    AnalysisDocumentDTO create(AnalysisDocumentDTO dto);
    AnalysisDocumentDTO update(Integer id, AnalysisDocumentDTO dto);
    AnalysisDocumentDTO getById(Integer id);
    List<AnalysisDocumentDTO> getAll();
    void delete(Integer id);

    List<AnalysisDocumentDTO> listAll();
    List<AnalysisDocumentDTO> listActive();
    List<AnalysisDocumentDTO> listDeleted();
    void restore(Integer id);

    Page<AnalysisDocumentDTO> getAllPaginated(String name, Pageable pageable);
    Page<AnalysisDocumentDTO> getAllPaginated(Pageable pageable);
    Page<AnalysisDocumentDTO> getAllPaginatedByAnalysis(Integer analysisId, Pageable pageable);
    List<AnalysisDocumentDTO> findByAnalysis(Integer analysisId);
}
