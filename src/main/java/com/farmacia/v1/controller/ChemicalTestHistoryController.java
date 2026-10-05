package com.farmacia.v1.controller;

import com.farmacia.v1.dto.ChemicalTestHistoryDTO;
import com.farmacia.v1.service.impl.ChemicalTestHistoryServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/chemical_test_history")
@PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRATIVO')")
public class ChemicalTestHistoryController {

    private final ChemicalTestHistoryServiceImpl service;

    public ChemicalTestHistoryController(ChemicalTestHistoryServiceImpl service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ChemicalTestHistoryDTO> create(@RequestBody ChemicalTestHistoryDTO dto) {
        return ResponseEntity.ok(service.create(dto));
    }

    @GetMapping
    public ResponseEntity<List<ChemicalTestHistoryDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChemicalTestHistoryDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/by-analysis/{analysisId}")
    public ResponseEntity<List<ChemicalTestHistoryDTO>> getByAnalysis(@PathVariable Integer analysisId) {
        return ResponseEntity.ok(service.getByAnalysis(analysisId));
    }

    @GetMapping("/by-chemical-test/{chemicalTestId}")
    public ResponseEntity<List<ChemicalTestHistoryDTO>> getByChemicalTest(@PathVariable Integer chemicalTestId) {
        return ResponseEntity.ok(service.getByChemicalTest(chemicalTestId));
    }

    @GetMapping("/getAllPaginated")
    public ResponseEntity<Page<ChemicalTestHistoryDTO>> getAllPaginated(
            @RequestParam(required = false) Integer analysisId,
            @RequestParam(required = false) Integer chemicalTestId,
            @RequestParam(required = false) Integer userId,
            @PageableDefault(size = 20, sort = "changedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        if (chemicalTestId != null) {
            return ResponseEntity.ok(service.getByChemicalTestPaginated(chemicalTestId, pageable));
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
