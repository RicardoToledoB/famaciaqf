package com.farmacia.v1.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="destruction_summary_items", uniqueConstraints=@UniqueConstraint(name="uk_dsi_summary_header", columnNames={"destruction_summary_id","destruction_header_id"}))
public class DestructionSummaryItemEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="destruction_summary_id", nullable=false)
    private Long destructionSummaryId;
    @Column(name="destruction_header_id", nullable=false)
    private Integer destructionHeaderId;
    @Column(name="source_act_number", nullable=false, length=100)
    private String sourceActNumber;
    @Column(name="created_at", columnDefinition="TIMESTAMP")
    private LocalDateTime createdAt;
    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getDestructionSummaryId() { return destructionSummaryId; }
    public void setDestructionSummaryId(Long destructionSummaryId) { this.destructionSummaryId = destructionSummaryId; }
    public Integer getDestructionHeaderId() { return destructionHeaderId; }
    public void setDestructionHeaderId(Integer destructionHeaderId) { this.destructionHeaderId = destructionHeaderId; }
    public String getSourceActNumber() { return sourceActNumber; }
    public void setSourceActNumber(String sourceActNumber) { this.sourceActNumber = sourceActNumber; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
