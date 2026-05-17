package com.internship.tool.controller;

import com.internship.tool.entity.AuditIssue;
import com.internship.tool.repository.AuditLogRepository;
import com.internship.tool.service.*;
import com.opencsv.CSVWriter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/issues")
@RequiredArgsConstructor
@Tag(name = "Audit Issues", description = "CRUD and AI operations for audit issues")
@SecurityRequirement(name = "bearerAuth")
public class AuditIssueController {

    private final AuditIssueService   issueService;
    private final AiServiceClient     aiClient;
    private final AuditLogRepository  logRepo;

    // ── GET /api/issues ───────────────────────────────────────────
    @GetMapping
    @Operation(summary = "List all audit issues (paginated)")
    public ResponseEntity<Page<AuditIssue>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "DESC") String dir,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String department) {

        Sort.Direction direction = Sort.Direction.fromString(dir);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort));

        Page<AuditIssue> result = (status != null || severity != null || department != null)
                ? issueService.filter(status, severity, department, pageable)
                : issueService.findAll(pageable);
        return ResponseEntity.ok(result);
    }

    // ── GET /api/issues/search ────────────────────────────────────
    @GetMapping("/search")
    @Operation(summary = "Search issues by keyword")
    public ResponseEntity<Page<AuditIssue>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(issueService.search(q, pageable));
    }

    // ── GET /api/issues/{id} ──────────────────────────────────────
    @GetMapping("/{id}")
    @Operation(summary = "Get single audit issue by ID")
    public ResponseEntity<AuditIssue> getById(@PathVariable Long id) {
        return ResponseEntity.ok(issueService.findById(id));
    }

    // ── POST /api/issues ──────────────────────────────────────────
    @PostMapping
    @Operation(summary = "Create a new audit issue")
    public ResponseEntity<AuditIssue> create(@Valid @RequestBody AuditIssue issue) {
        return ResponseEntity.status(HttpStatus.CREATED).body(issueService.create(issue));
    }

    // ── PUT /api/issues/{id} ──────────────────────────────────────
    @PutMapping("/{id}")
    @Operation(summary = "Update an existing audit issue")
    public ResponseEntity<AuditIssue> update(@PathVariable Long id,
                                              @RequestBody AuditIssue patch) {
        return ResponseEntity.ok(issueService.update(id, patch));
    }

    // ── DELETE /api/issues/{id} ───────────────────────────────────
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Soft-delete an audit issue (Admin only)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        issueService.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    // ── GET /api/issues/export ────────────────────────────────────
    @GetMapping("/export")
    @Operation(summary = "Export all issues as CSV")
    public void exportCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"audit_issues.csv\"");

        List<AuditIssue> issues = issueService.exportAll();
        try (CSVWriter writer = new CSVWriter(response.getWriter())) {
            writer.writeNext(new String[]{
                "ID","Title","Department","Assigned To","Status","Severity",
                "Category","Raised Date","Due Date","Aging Days"
            });
            issues.forEach(i -> writer.writeNext(new String[]{
                String.valueOf(i.getId()), i.getTitle(), i.getDepartment(),
                i.getAssignedTo(), i.getStatus(), i.getSeverity(),
                i.getCategory(),
                i.getRaisedDate() != null ? i.getRaisedDate().toString() : "",
                i.getDueDate()    != null ? i.getDueDate().toString()    : "",
                String.valueOf(i.getAgingDays())
            }));
        }
    }

    // ── POST /api/issues/upload ───────────────────────────────────
    @PostMapping("/upload")
    @Operation(summary = "Upload a file attachment")
    public ResponseEntity<Map<String, String>> upload(@RequestParam("file") MultipartFile file)
            throws IOException {
        String url = issueService.uploadFile(file);
        return ResponseEntity.ok(Map.of("fileUrl", url));
    }

    // ── POST /api/issues/{id}/recommend ──────────────────────────
    @PostMapping("/{id}/recommend")
    @Operation(summary = "Get AI recommendations for an issue")
    public ResponseEntity<?> recommend(@PathVariable Long id) {
        AuditIssue issue = issueService.findById(id);
        var recs = aiClient.recommend(issue.getTitle() + ": " + issue.getDescription());
        return ResponseEntity.ok(Map.of("issueId", id, "recommendations", recs));
    }

    // ── POST /api/issues/{id}/report ─────────────────────────────
    @PostMapping("/{id}/report")
    @Operation(summary = "Generate AI report for an issue")
    public ResponseEntity<?> report(@PathVariable Long id) {
        AuditIssue issue = issueService.findById(id);
        var report = aiClient.generateReport(issue.getTitle() + ": " + issue.getDescription());
        return ResponseEntity.ok(report);
    }

    // ── GET /api/issues/{id}/audit-log ───────────────────────────
    @GetMapping("/{id}/audit-log")
    @Operation(summary = "Get audit log entries for an issue")
    public ResponseEntity<?> auditLog(@PathVariable Long id,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(logRepo.findByEntityTypeAndEntityId("AuditIssue", id, pageable));
    }
}
