package com.internship.tool.repository;

import com.internship.tool.entity.AuditIssue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AuditIssueRepository extends JpaRepository<AuditIssue, Long> {

    // --- Core queries (soft-delete aware) ---
    Page<AuditIssue> findByDeletedFalse(Pageable pageable);

    Optional<AuditIssue> findByIdAndDeletedFalse(Long id);

    // --- Search ---
    @Query("""
        SELECT a FROM AuditIssue a
        WHERE a.deleted = false
          AND (
            LOWER(a.title)       LIKE LOWER(CONCAT('%', :q, '%')) OR
            LOWER(a.department)  LIKE LOWER(CONCAT('%', :q, '%')) OR
            LOWER(a.assignedTo)  LIKE LOWER(CONCAT('%', :q, '%')) OR
            LOWER(a.category)    LIKE LOWER(CONCAT('%', :q, '%'))
          )
        """)
    Page<AuditIssue> search(@Param("q") String q, Pageable pageable);

    // --- Filters ---
    Page<AuditIssue> findByStatusAndDeletedFalse(String status, Pageable pageable);

    Page<AuditIssue> findBySeverityAndDeletedFalse(String severity, Pageable pageable);

    Page<AuditIssue> findByDepartmentAndDeletedFalse(String department, Pageable pageable);

    Page<AuditIssue> findByRaisedDateBetweenAndDeletedFalse(
            LocalDate from, LocalDate to, Pageable pageable);

    // --- Stats ---
    long countByStatusAndDeletedFalse(String status);

    long countByDeletedFalse();

    @Query("""
        SELECT AVG(FUNCTION('DATEDIFF', a.closedDate, a.raisedDate))
        FROM AuditIssue a
        WHERE a.deleted = false AND a.closedDate IS NOT NULL
        """)
    Double avgResolutionDays();

    @Query("""
        SELECT a FROM AuditIssue a
        WHERE a.deleted = false
          AND a.status <> 'Closed'
          AND a.dueDate < :today
        """)
    List<AuditIssue> findOverdueIssues(@Param("today") LocalDate today);

    // --- Export ---
    List<AuditIssue> findByDeletedFalse();

    // --- Count by severity ---
    long countBySeverityAndDeletedFalse(String severity);
}
