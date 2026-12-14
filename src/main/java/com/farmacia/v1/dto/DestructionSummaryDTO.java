package com.farmacia.v1.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class DestructionSummaryDTO {
    private DestructionSummaryDTO() {}
    public record Request(
        @NotBlank @Size(max=100) @JsonAlias("act_number") String actNumber,
        @NotNull @JsonAlias("date_destruction") LocalDate dateDestruction,
        @Size(max=16000) String observation,
        @Positive @JsonAlias("method_destruction_id") Integer methodDestructionId,
        @NotEmpty @Size(max=200) @JsonAlias("destruction_header_ids") List<@NotNull @Positive Integer> destructionHeaderIds
    ) {}
    public record Item(Long id, Long destructionSummaryId, Integer destructionHeaderId,
                       String sourceActNumber, LocalDateTime createdAt) {}
    public record Header(Long id, String actNumber, LocalDate dateDestruction, String observation,
                         String state, Integer methodDestructionId, Integer userId,
                         LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime deletedAt) {}
    public record Detail(Header summary, List<Item> items) {}
    public record Trace(Long itemId, Integer destructionHeaderId, String sourceActNumber,
                        String currentActNumber, String headerState, String originalDateDestruction,
                        boolean headerDeleted, Integer destructionDetailId, boolean detailDeleted,
                        Integer substanceId, String nue, String nsubstance, boolean substanceDeleted,
                        Integer storageId, String detailState, String weight, String measurementType,
                        String unitQuantity) {}
    public record Candidate(Integer id, String actNumber, String dateDestruction, String state,
                            Integer methodDestructionId) {}
}
