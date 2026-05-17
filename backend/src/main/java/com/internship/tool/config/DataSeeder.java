package com.internship.tool.config;

import com.internship.tool.entity.AuditIssue;
import com.internship.tool.entity.User;
import com.internship.tool.repository.AuditIssueRepository;
import com.internship.tool.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final AuditIssueRepository issueRepo;
    private final UserRepository        userRepo;
    private final PasswordEncoder       encoder;

    @Override
    public void run(String... args) {
        seedUsers();
        seedIssues();
    }

    private void seedUsers() {
        if (userRepo.count() > 0) return;
        userRepo.saveAll(List.of(
            User.builder().username("admin").email("admin@audit.com")
                .password(encoder.encode("Admin@123")).role("ROLE_ADMIN").build(),
            User.builder().username("auditor1").email("auditor1@audit.com")
                .password(encoder.encode("User@123")).role("ROLE_USER").build(),
            User.builder().username("auditor2").email("auditor2@audit.com")
                .password(encoder.encode("User@123")).role("ROLE_USER").build()
        ));
        log.info("Seeded default users");
    }

    private void seedIssues() {
        if (issueRepo.count() > 0) return;

        String[] departments = {"Finance", "IT", "HR", "Operations", "Compliance", "Legal"};
        String[] statuses    = {"Open", "In Progress", "Resolved", "Closed"};
        String[] severities  = {"Critical", "High", "Medium", "Low"};
        String[] categories  = {"Access Control", "Data Integrity", "Process Gap",
                                "Regulatory", "Financial Risk", "IT Security"};
        String[] assignees   = {"alice@audit.com", "bob@audit.com", "charlie@audit.com",
                                "diana@audit.com", "evan@audit.com"};

        List<AuditIssue> issues = List.of(
            makeIssue("Unauthorized system access detected in Finance portal",
                departments[0], assignees[0], statuses[0], severities[0], categories[0], -5, 30),
            makeIssue("Missing audit trail for vendor payment approvals",
                departments[0], assignees[1], statuses[1], severities[1], categories[1], -20, 45),
            makeIssue("Inactive user accounts not disabled within SLA",
                departments[1], assignees[2], statuses[0], severities[1], categories[0], -15, 20),
            makeIssue("Password policy non-compliance in IT systems",
                departments[1], assignees[0], statuses[2], severities[2], categories[5], -40, 60),
            makeIssue("Employee onboarding process lacks documented controls",
                departments[2], assignees[3], statuses[0], severities[2], categories[2], -8, 25),
            makeIssue("HR records contain PII without proper encryption",
                departments[2], assignees[4], statuses[1], severities[0], categories[5], -12, 15),
            makeIssue("Supply chain vendor risk assessment not completed",
                departments[3], assignees[1], statuses[0], severities[1], categories[3], -25, 35),
            makeIssue("Disaster recovery plan not tested in 18 months",
                departments[1], assignees[2], statuses[1], severities[0], categories[5], -60, 10),
            makeIssue("GDPR data retention policy not enforced",
                departments[4], assignees[3], statuses[0], severities[1], categories[3], -18, 30),
            makeIssue("Monthly financial reconciliation process gap",
                departments[0], assignees[0], statuses[2], severities[2], categories[4], -50, null),
            makeIssue("SOX control failures in revenue recognition module",
                departments[0], assignees[4], statuses[0], severities[0], categories[4], -3, 20),
            makeIssue("Change management process bypassed for critical patch",
                departments[1], assignees[1], statuses[1], severities[1], categories[2], -10, 25),
            makeIssue("Legal hold not applied to relevant custodians",
                departments[5], assignees[2], statuses[0], severities[1], categories[3], -7, 15),
            makeIssue("Privileged access review not performed quarterly",
                departments[1], assignees[3], statuses[3], severities[2], categories[0], -90, null),
            makeIssue("Backup restoration not verified for critical systems",
                departments[1], assignees[4], statuses[0], severities[1], categories[5], -35, 14),
            makeIssue("Expense report fraud indicators identified",
                departments[0], assignees[0], statuses[1], severities[0], categories[4], -2, 10),
            makeIssue("Segregation of duties violation in procurement",
                departments[3], assignees[1], statuses[0], severities[1], categories[2], -14, 28),
            makeIssue("Third-party API keys stored in plain text",
                departments[1], assignees[2], statuses[2], severities[0], categories[5], -22, null),
            makeIssue("Training records incomplete for compliance staff",
                departments[4], assignees[3], statuses[0], severities[2], categories[3], -9, 21),
            makeIssue("Customer data exported without authorization log",
                departments[4], assignees[4], statuses[1], severities[0], categories[1], -6, 12),
            makeIssue("Payroll system access logs not reviewed",
                departments[2], assignees[0], statuses[0], severities[2], categories[0], -28, 30),
            makeIssue("Internal audit findings not tracked to resolution",
                departments[4], assignees[1], statuses[1], severities[2], categories[2], -45, 60),
            makeIssue("Physical security badge access not reviewed",
                departments[3], assignees[2], statuses[3], severities[3], categories[0], -120, null),
            makeIssue("Software license compliance gap identified",
                departments[1], assignees[3], statuses[0], severities[3], categories[3], -11, 40),
            makeIssue("Accounts payable duplicate payment risk",
                departments[0], assignees[4], statuses[1], severities[1], categories[4], -33, 45),
            makeIssue("Network segmentation missing for PCI scope",
                departments[1], assignees[0], statuses[0], severities[0], categories[5], -4, 10),
            makeIssue("Board reporting on risk not timely",
                departments[4], assignees[1], statuses[2], severities[2], categories[3], -70, null),
            makeIssue("Contractor access not revoked post-project",
                departments[3], assignees[2], statuses[0], severities[1], categories[0], -16, 7),
            makeIssue("Tax compliance documentation incomplete",
                departments[5], assignees[3], statuses[1], severities[2], categories[3], -38, 50),
            makeIssue("Security incident response plan outdated",
                departments[1], assignees[4], statuses[0], severities[1], categories[5], -19, 30)
        );

        issueRepo.saveAll(issues);
        log.info("Seeded {} audit issues", issues.size());
    }

    private AuditIssue makeIssue(String title, String dept, String assignee,
                                  String status, String severity, String category,
                                  int raisedDaysAgo, Integer dueDaysFromNow) {
        LocalDate raised = LocalDate.now().plusDays(raisedDaysAgo);
        LocalDate due    = dueDaysFromNow != null
                           ? LocalDate.now().plusDays(dueDaysFromNow) : null;
        LocalDate closed = "Closed".equals(status) || "Resolved".equals(status)
                           ? raised.plusDays(Math.abs(raisedDaysAgo) / 2) : null;

        return AuditIssue.builder()
                .title(title)
                .department(dept)
                .assignedTo(assignee)
                .status(status)
                .severity(severity)
                .category(category)
                .raisedDate(raised)
                .dueDate(due)
                .closedDate(closed)
                .deleted(false)
                .build();
    }
}
