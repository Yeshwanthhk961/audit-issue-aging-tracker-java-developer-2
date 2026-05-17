package com.internship.tool.service;

import com.internship.tool.entity.AuditIssue;
import com.internship.tool.exception.ResourceNotFoundException;
import com.internship.tool.repository.AuditIssueRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuditIssueService {

    private final AuditIssueRepository issueRepository;
    private final AiServiceClient      aiServiceClient;

    // ──────────────────────────────────────────────────────────────
    //  READ
    // ──────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<AuditIssue> findAll(Pageable pageable) {
        return issueRepository.findByDeletedFalse(pageable);
    }

    @Transactional(readOnly = true)
    public AuditIssue findById(Long id) {
        return issueRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("AuditIssue", id));
    }

    @Transactional(readOnly = true)
    public Page<AuditIssue> search(String q, Pageable pageable) {
        return issueRepository.search(q, pageable);
    }

    @Transactional(readOnly = true)
    public Page<AuditIssue> filter(String status, String severity,
                                    String department, Pageable pageable) {
        if (status != null && !status.isBlank()) {
            return issueRepository.findByStatusAndDeletedFalse(status, pageable);
        }
        if (severity != null && !severity.isBlank()) {
            return issueRepository.findBySeverityAndDeletedFalse(severity, pageable);
        }
        if (department != null && !department.isBlank()) {
            return issueRepository.findByDepartmentAndDeletedFalse(department, pageable);
        }
        return issueRepository.findByDeletedFalse(pageable);
    }

    @Transactional(readOnly = true)
    public List<AuditIssue> exportAll() {
        return issueRepository.findByDeletedFalse();
    }

    // ──────────────────────────────────────────────────────────────
    //  WRITE
    // ──────────────────────────────────────────────────────────────

    @CacheEvict(value = "issues", allEntries = true)
    public AuditIssue create(AuditIssue issue) {
        validateIssue(issue);
        AuditIssue saved = issueRepository.save(issue);
        // Async AI call — attach description after save
        fetchAndAttachAiDescription(saved);
        return saved;
    }

    @CacheEvict(value = {"issues", "issue"}, allEntries = true)
    public AuditIssue update(Long id, AuditIssue patch) {
        AuditIssue existing = findById(id);
        if (patch.getTitle()      != null) existing.setTitle(patch.getTitle());
        if (patch.getDescription()!= null) existing.setDescription(patch.getDescription());
        if (patch.getDepartment() != null) existing.setDepartment(patch.getDepartment());
        if (patch.getAssignedTo() != null) existing.setAssignedTo(patch.getAssignedTo());
        if (patch.getStatus()     != null) {
            existing.setStatus(patch.getStatus());
            if ("Closed".equals(patch.getStatus()) && existing.getClosedDate() == null) {
                existing.setClosedDate(LocalDate.now());
            }
        }
        if (patch.getSeverity()   != null) existing.setSeverity(patch.getSeverity());
        if (patch.getCategory()   != null) existing.setCategory(patch.getCategory());
        if (patch.getDueDate()    != null) existing.setDueDate(patch.getDueDate());
        return issueRepository.save(existing);
    }

    @CacheEvict(value = {"issues", "issue"}, allEntries = true)
    public void softDelete(Long id) {
        AuditIssue issue = findById(id);
        issue.setDeleted(true);
        issueRepository.save(issue);
    }

    // ──────────────────────────────────────────────────────────────
    //  FILE UPLOAD
    // ──────────────────────────────────────────────────────────────

    public String uploadFile(MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new IllegalArgumentException("File must not be empty");
        String ext = Objects.requireNonNull(file.getOriginalFilename())
                .replaceAll(".*\\.", "").toLowerCase();
        Set<String> allowed = Set.of("pdf","png","jpg","jpeg","xlsx","docx");
        if (!allowed.contains(ext)) {
            throw new IllegalArgumentException("File type not allowed: " + ext);
        }
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException("File exceeds 10MB limit");
        }
        Path uploadDir = Paths.get("uploads");
        Files.createDirectories(uploadDir);
        String filename = UUID.randomUUID() + "." + ext;
        Files.copy(file.getInputStream(), uploadDir.resolve(filename),
                   StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/" + filename;
    }

    // ──────────────────────────────────────────────────────────────
    //  STATS
    // ──────────────────────────────────────────────────────────────

    @Cacheable(value = "stats")
    @Transactional(readOnly = true)
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total",      issueRepository.countByDeletedFalse());
        stats.put("open",       issueRepository.countByStatusAndDeletedFalse("Open"));
        stats.put("inProgress", issueRepository.countByStatusAndDeletedFalse("In Progress"));
        stats.put("resolved",   issueRepository.countByStatusAndDeletedFalse("Resolved"));
        stats.put("closed",     issueRepository.countByStatusAndDeletedFalse("Closed"));
        stats.put("critical",   issueRepository.countBySeverityAndDeletedFalse("Critical"));
        stats.put("high",       issueRepository.countBySeverityAndDeletedFalse("High"));
        stats.put("overdue",    issueRepository.findOverdueIssues(LocalDate.now()).size());
        Double avg = issueRepository.avgResolutionDays();
        stats.put("avgResolutionDays", avg != null ? Math.round(avg) : 0);
        return stats;
    }

    // ──────────────────────────────────────────────────────────────
    //  PRIVATE HELPERS
    // ──────────────────────────────────────────────────────────────

    private void validateIssue(AuditIssue issue) {
        if (issue.getTitle() == null || issue.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (issue.getDepartment() == null || issue.getDepartment().isBlank()) {
            throw new IllegalArgumentException("Department is required");
        }
    }

    @Async
    public void fetchAndAttachAiDescription(AuditIssue issue) {
        try {
            String desc = aiServiceClient.describe(issue.getTitle() + ": " + issue.getDescription());
            issue.setAiDescription(desc);
            issue.setIsFallback(false);
            issueRepository.save(issue);
        } catch (Exception e) {
            log.warn("AI description fetch failed for issue {}: {}", issue.getId(), e.getMessage());
            issue.setIsFallback(true);
            issueRepository.save(issue);
        }
    }
}
