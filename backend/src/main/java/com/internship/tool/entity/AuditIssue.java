package com.internship.tool.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_issue")
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditIssue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 100)
    private String department;

    @Column(name = "assigned_to", length = 150)
    private String assignedTo;

    @Builder.Default
    @Column(nullable = false, length = 50)
    private String status = "Open";          // Open, In Progress, Resolved, Closed

    @Builder.Default
    @Column(nullable = false, length = 50)
    private String severity = "Medium";      // Critical, High, Medium, Low

    @Column(length = 100)
    private String category;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Builder.Default
    @Column(name = "raised_date", nullable = false)
    private LocalDate raisedDate = LocalDate.now();

    @Column(name = "closed_date")
    private LocalDate closedDate;

    @Column(name = "ai_description", columnDefinition = "TEXT")
    private String aiDescription;

    @Builder.Default
    @Column(name = "is_fallback")
    private Boolean isFallback = false;

    @Column(name = "file_url", length = 500)
    private String fileUrl;

    @Builder.Default
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Builder.Default
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Builder.Default
    @Column(nullable = false)
    private Boolean deleted = false;

    // Computed aging days (not stored — calculated from DB)
    @Transient
    public long getAgingDays() {
        LocalDate end = (closedDate != null) ? closedDate : LocalDate.now();
        return java.time.temporal.ChronoUnit.DAYS.between(raisedDate, end);
    }
}
