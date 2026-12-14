package com.farmacia.v1.repository;

import com.farmacia.v1.entity.DestructionSummaryEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface DestructionSummaryRepository extends JpaRepository<DestructionSummaryEntity, Long> {
    Optional<DestructionSummaryEntity> findByIdAndDeletedAtIsNull(Long id);
    boolean existsByActNumber(String actNumber);
    boolean existsByActNumberAndIdNot(String actNumber, Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from DestructionSummaryEntity s where s.id = :id and s.deletedAt is null")
    Optional<DestructionSummaryEntity> lockActive(@Param("id") Long id);
    @Query("""
        select s from DestructionSummaryEntity s where s.deletedAt is null
        and (:state is null or s.state = :state)
        and (:number is null or lower(s.actNumber) like lower(concat('%', :number, '%')))
        """)
    Page<DestructionSummaryEntity> search(@Param("number") String number, @Param("state") String state, Pageable pageable);
}
