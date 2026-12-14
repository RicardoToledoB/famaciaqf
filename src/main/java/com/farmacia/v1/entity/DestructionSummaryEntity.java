package com.farmacia.v1.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "destruction_summaries", uniqueConstraints = @UniqueConstraint(name="uk_ds_act_number", columnNames="act_number"))
public class DestructionSummaryEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="act_number", nullable=false, length=100)
    private String actNumber;
    @Column(name="date_destruction", nullable=false)
    private LocalDate dateDestruction;
    @Column(columnDefinition="TEXT")
    private String observation;
    @Column(nullable=false, length=30)
    private String state;
    @Column(name="method_destruction_id")
    private Integer methodDestructionId;
    @Column(name="user_id")
    private Integer userId;
    @Column(name="created_at", columnDefinition="TIMESTAMP")
    private LocalDateTime createdAt;
    @Column(name="updated_at", columnDefinition="TIMESTAMP")
    private LocalDateTime updatedAt;
    @Column(name="deleted_at", columnDefinition="TIMESTAMP")
    private LocalDateTime deletedAt;
    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }
    @PreUpdate void onUpdate() { updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getActNumber() { return actNumber; }
    public void setActNumber(String actNumber) { this.actNumber = actNumber; }
    public LocalDate getDateDestruction() { return dateDestruction; }
    public void setDateDestruction(LocalDate dateDestruction) { this.dateDestruction = dateDestruction; }
    public String getObservation() { return observation; }
    public void setObservation(String observation) { this.observation = observation; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public Integer getMethodDestructionId() { return methodDestructionId; }
    public void setMethodDestructionId(Integer methodDestructionId) { this.methodDestructionId = methodDestructionId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}
