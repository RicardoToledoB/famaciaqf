package com.farmacia.v1.repository;

import com.farmacia.v1.entity.ChemicalTestHistoryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChemicalTestHistoryRepository extends JpaRepository<ChemicalTestHistoryEntity, Integer> {
    List<ChemicalTestHistoryEntity> findByAnalysis_IdOrderByChangedAtDesc(Integer analysisId);
    List<ChemicalTestHistoryEntity> findByChemicalTest_IdOrderByChangedAtDesc(Integer chemicalTestId);
    Page<ChemicalTestHistoryEntity> findByAnalysis_Id(Integer analysisId, Pageable pageable);
    Page<ChemicalTestHistoryEntity> findByChemicalTest_Id(Integer chemicalTestId, Pageable pageable);
    Page<ChemicalTestHistoryEntity> findByChangedByUser_Id(Integer userId, Pageable pageable);
}
