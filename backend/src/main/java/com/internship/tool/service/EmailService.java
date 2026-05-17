package com.internship.tool.service;

import com.internship.tool.entity.AuditIssue;
import com.internship.tool.repository.AuditIssueRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.internet.MimeMessage;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender     mailSender;
    private final TemplateEngine     templateEngine;
    private final AuditIssueRepository issueRepository;

    @Value("${app.notification.from-email:noreply@audit-tracker.com}")
    private String fromEmail;

    @Value("${app.notification.enabled:true}")
    private boolean notificationEnabled;

    // ── Scheduled: daily reminder at 9 AM ─────────────────────────
    @Scheduled(cron = "0 0 9 * * MON-FRI")
    public void sendDailyReminders() {
        if (!notificationEnabled) return;
        List<AuditIssue> overdue = issueRepository.findOverdueIssues(LocalDate.now());
        if (overdue.isEmpty()) return;
        log.info("Sending overdue reminders for {} issues", overdue.size());
        overdue.forEach(issue -> {
            if (issue.getAssignedTo() != null) {
                sendOverdueAlert(issue);
            }
        });
    }

    public void sendOverdueAlert(AuditIssue issue) {
        try {
            Context ctx = new Context();
            ctx.setVariable("issue", issue);
            ctx.setVariable("agingDays", issue.getAgingDays());

            String html = templateEngine.process("overdue-alert", ctx);

            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(issue.getAssignedTo());
            helper.setSubject("[ALERT] Overdue Audit Issue: " + issue.getTitle());
            helper.setText(html, true);
            mailSender.send(msg);
            log.info("Sent overdue alert for issue {}", issue.getId());
        } catch (Exception e) {
            log.error("Failed to send email for issue {}: {}", issue.getId(), e.getMessage());
        }
    }
}
