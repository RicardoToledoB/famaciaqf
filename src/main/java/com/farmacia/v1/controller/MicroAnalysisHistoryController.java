package com.farmacia.v1.controller;

import com.farmacia.v1.dto.MicroAnalysisHistoryDTO;
import com.farmacia.v1.service.impl.MicroAnalysisHistoryServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/microanalysis_history")
@PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRATIVO')")
public class MicroAnalysisHistoryController {

    private final MicroAnalysisHistoryServiceImpl service;

    public MicroAnalysisHistoryController(MicroAnalysisHistoryServiceImpl service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<MicroAnalysisHistoryDTO> create(@RequestBody MicroAnalysisHistoryDTO dto) {
        return ResponseEntity.ok(service.create(dto));
    }

    @GetMapping
    public ResponseEntity<List<MicroAnalysisHistoryDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MicroAnalysisHistoryDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/by-analysis/{analysisId}")
    public ResponseEntity<List<MicroAnalysisHistoryDTO>> getByAnalysis(@PathVariable Integer analysisId) {
        return ResponseEntity.ok(service.getByAnalysis(analysisId));
    }

    @GetMapping("/by-microanalysis/{microanalysisId}")
    public ResponseEntity<List<MicroAnalysisHistoryDTO>> getByMicroanalysis(@PathVariable Integer microanalysisId) {
        return ResponseEntity.ok(service.getByMicroanalysis(microanalysisId));
    }

    @GetMapping("/getAllPaginated")
    public ResponseEntity<Page<MicroAnalysisHistoryDTO>> getAllPaginated(
            @RequestParam(required = false) Integer analysisId,
            @RequestParam(required = false) Integer microanalysisId,
            @RequestParam(required = false) Integer userId,
            @PageableDefault(size = 20, sort = "changedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        if (microanalysisId != null) {
            return ResponseEntity.ok(service.getByMicroanalysisPaginated(microanalysisId, pageable));
        }
        if (analysisId != null) {
            return ResponseEntity.ok(service.getByAnalysisPaginated(analysisId, pageable));
        }
        if (userId != null) {
            return ResponseEntity.ok(service.getByUserPaginated(userId, pageable));
        }
        return ResponseEntity.ok(service.getAllPaginated(pageable));
    }
}
