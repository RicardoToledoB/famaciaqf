package com.farmacia.v1.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MicroAnalysisHistoryDTO {
    private Integer id;
    private MicroAnalysisDTO microanalysis;
    private AnalysisDTO analysis;
    private Map<String, Object> oldData;
    private Map<String, Object> newData;
    private UserDTO changedByUser;
    private String changeReason;
    private LocalDateTime changedAt;
}
