package com.farmacia.v1.repository;

import com.farmacia.v1.entity.DestructionSummaryItemEntity;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DestructionSummaryItemRepository extends JpaRepository<DestructionSummaryItemEntity, Long> {
    List<DestructionSummaryItemEntity> findByDestructionSummaryIdOrderByIdAsc(Long summaryId);
    @Query("""
        select count(i) from DestructionSummaryItemEntity i, DestructionSummaryEntity s
        where i.destructionSummaryId = s.id and i.destructionHeaderId = :headerId
        and s.deletedAt is null and s.state <> 'ANULADA' and s.id <> :excludeId
        """)
    long countOtherActive(@Param("headerId") Integer headerId, @Param("excludeId") Long excludeId);
    long countByDestructionSummaryId(Long summaryId);
}
