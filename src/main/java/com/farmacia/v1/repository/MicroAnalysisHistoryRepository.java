package com.farmacia.v1.repository;

import com.farmacia.v1.entity.MicroAnalysisHistoryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MicroAnalysisHistoryRepository extends JpaRepository<MicroAnalysisHistoryEntity, Integer> {
    List<MicroAnalysisHistoryEntity> findByAnalysis_IdOrderByChangedAtDesc(Integer analysisId);
    List<MicroAnalysisHistoryEntity> findByMicroanalysis_IdOrderByChangedAtDesc(Integer microanalysisId);
    Page<MicroAnalysisHistoryEntity> findByAnalysis_Id(Integer analysisId, Pageable pageable);
    Page<MicroAnalysisHistoryEntity> findByMicroanalysis_Id(Integer microanalysisId, Pageable pageable);
    Page<MicroAnalysisHistoryEntity> findByChangedByUser_Id(Integer userId, Pageable pageable);
}
