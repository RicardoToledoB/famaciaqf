package com.farmacia.v1.controller;

import com.farmacia.v1.dto.MacroAnalysisHistoryDTO;
import com.farmacia.v1.service.impl.MacroAnalysisHistoryServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/macroanalysis_history")
@PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRATIVO')")
public class MacroAnalysisHistoryController {

    private final MacroAnalysisHistoryServiceImpl service;

    public MacroAnalysisHistoryController(MacroAnalysisHistoryServiceImpl service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<MacroAnalysisHistoryDTO> create(@RequestBody MacroAnalysisHistoryDTO dto) {
        return ResponseEntity.ok(service.create(dto));
    }

    @GetMapping
    public ResponseEntity<List<MacroAnalysisHistoryDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MacroAnalysisHistoryDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/by-analysis/{analysisId}")
    public ResponseEntity<List<MacroAnalysisHistoryDTO>> getByAnalysis(@PathVariable Integer analysisId) {
        return ResponseEntity.ok(service.getByAnalysis(analysisId));
    }

    @GetMapping("/getAllPaginated")
    public ResponseEntity<Page<MacroAnalysisHistoryDTO>> getAllPaginated(
            @RequestParam(required = false) Integer analysisId,
            @RequestParam(required = false) Integer userId,
            @PageableDefault(size = 20, sort = "changedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        if (analysisId != null) {
            return ResponseEntity.ok(service.getByAnalysisPaginated(analysisId, pageable));
        }
        if (userId != null) {
            return ResponseEntity.ok(service.getByUserPaginated(userId, pageable));
        }
        return ResponseEntity.ok(service.getAllPaginated(pageable));
    }
}
