package com.farmacia.v1.controller;

import com.farmacia.v1.dto.AnalysisDocumentDTO;
import com.farmacia.v1.entity.AnalysisDocumentEntity;
import com.farmacia.v1.repository.AnalysisDocumentRepository;
import com.farmacia.v1.repository.AnalysisRepository;
import com.farmacia.v1.repository.UserRepository;
import com.farmacia.v1.service.impl.AnalysisDocumentServiceImpl;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/analysis_documents")
@PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRATIVO')")
public class AnalysisDocumentController {

    private static final String UPLOAD_DIR = "uploads/analysis-documents/";

    private final AnalysisDocumentServiceImpl service;
    private final AnalysisDocumentRepository repository;
    private final AnalysisRepository analysisRepository;
    private final UserRepository userRepository;

    public AnalysisDocumentController(AnalysisDocumentServiceImpl service,
                                      AnalysisDocumentRepository repository,
                                      AnalysisRepository analysisRepository,
                                      UserRepository userRepository) {
        this.service = service;
        this.repository = repository;
        this.analysisRepository = analysisRepository;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<AnalysisDocumentDTO> create(@RequestBody AnalysisDocumentDTO dto) {
        return ResponseEntity.ok(service.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AnalysisDocumentDTO> update(@PathVariable Integer id,
                                                      @RequestBody AnalysisDocumentDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnalysisDocumentDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/all")
    public ResponseEntity<List<AnalysisDocumentDTO>> getAll() {
        return ResponseEntity.ok(service.listAll());
    }

    @GetMapping
    public ResponseEntity<List<AnalysisDocumentDTO>> listActive() {
        return ResponseEntity.ok(service.listActive());
    }

    @GetMapping("/deleted")
    public ResponseEntity<List<AnalysisDocumentDTO>> listDeleted() {
        return ResponseEntity.ok(service.listDeleted());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<Void> restore(@PathVariable Integer id) {
        service.restore(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/getAllPaginated")
    public ResponseEntity<Page<AnalysisDocumentDTO>> getAllPaginated(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer analysisId,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {

        if (analysisId != null) {
            return ResponseEntity.ok(service.getAllPaginatedByAnalysis(analysisId, pageable));
        }
        if (name != null) {
            return ResponseEntity.ok(service.getAllPaginated(name, pageable));
        }
        return ResponseEntity.ok(service.getAllPaginated(pageable));
    }

    @GetMapping("/by-analysis/{analysisId}")
    public ResponseEntity<List<AnalysisDocumentDTO>> findByAnalysis(@PathVariable Integer analysisId) {
        return ResponseEntity.ok(service.findByAnalysis(analysisId));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AnalysisDocumentDTO> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("analysis_id") Integer analysisId,
            @RequestParam("user_id") Integer userId,
            @RequestParam(value = "description", required = false) String description
    ) {
        try {
            var analysis = analysisRepository.findById(analysisId);
            if (analysis.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            var user = userRepository.findById(userId);
            if (user.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "documento";
            String safeOriginalName = Paths.get(originalName).getFileName().toString().replaceAll("[^a-zA-Z0-9._-]", "_");
            String fileName = System.currentTimeMillis() + "_" + safeOriginalName;
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            AnalysisDocumentEntity entity = AnalysisDocumentEntity.builder()
                    .name(originalName)
                    .type(file.getContentType())
                    .path(filePath.toString())
                    .size(file.getSize())
                    .description(description)
                    .analysis(analysis.get())
                    .user(user.get())
                    .build();

            var saved = repository.save(entity);

            AnalysisDocumentDTO dto = AnalysisDocumentDTO.builder()
                    .id(saved.getId())
                    .name(saved.getName())
                    .type(saved.getType())
                    .path(saved.getPath())
                    .size(saved.getSize())
                    .description(saved.getDescription())
                    .build();

            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Integer id) {
        Optional<AnalysisDocumentEntity> opt = repository.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        var document = opt.get();
        Path path = Paths.get(document.getPath());
        if (!Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(path.toFile());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.getType() != null ? document.getType() : "application/octet-stream"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + document.getName() + "\"")
                .body(resource);
    }
}
