package com.farmacia.v1.repository;

import com.farmacia.v1.entity.AnalysisDocumentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AnalysisDocumentRepository extends JpaRepository<AnalysisDocumentEntity, Integer> {

    @Query(value = "SELECT * FROM analysis_documents c WHERE c.deleted_at IS NOT NULL", nativeQuery = true)
    List<AnalysisDocumentEntity> findAllDeleted();

    @Query("SELECT c FROM AnalysisDocumentEntity c WHERE c.deletedAt IS NULL")
    List<AnalysisDocumentEntity> findAllActive();

    @Query(value = "SELECT * FROM analysis_documents c WHERE c.id = :id", nativeQuery = true)
    Optional<AnalysisDocumentEntity> findAnyById(@Param("id") Integer id);

    @Query(value = "SELECT * FROM analysis_documents", nativeQuery = true)
    List<AnalysisDocumentEntity> findAllIncludingDeleted();

    @Query("SELECT c FROM AnalysisDocumentEntity c")
    Page<AnalysisDocumentEntity> findAllPaginated(Pageable pageable);

    @Query("""
       SELECT d FROM AnalysisDocumentEntity d
       WHERE (:name IS NULL OR TRIM(:name) = ''
              OR LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')))
    """)
    Page<AnalysisDocumentEntity> search(@Param("name") String name, Pageable pageable);

    @Query("""
       SELECT d FROM AnalysisDocumentEntity d
       WHERE (:analysisId IS NULL OR d.analysis.id = :analysisId)
    """)
    Page<AnalysisDocumentEntity> searchByAnalysis(@Param("analysisId") Integer analysisId, Pageable pageable);

    List<AnalysisDocumentEntity> findByAnalysis_Id(Integer analysisId);
}
