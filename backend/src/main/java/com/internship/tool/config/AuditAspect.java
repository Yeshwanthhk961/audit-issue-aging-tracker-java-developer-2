package com.internship.tool.config;

import com.internship.tool.entity.AuditLog;
import com.internship.tool.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {

    private final AuditLogRepository logRepo;

    @Pointcut("execution(* com.internship.tool.service.AuditIssueService.create(..))")
    public void createMethod() {}

    @Pointcut("execution(* com.internship.tool.service.AuditIssueService.update(..))")
    public void updateMethod() {}

    @Pointcut("execution(* com.internship.tool.service.AuditIssueService.softDelete(..))")
    public void deleteMethod() {}

    @AfterReturning(pointcut = "createMethod()", returning = "result")
    public void afterCreate(JoinPoint jp, Object result) {
        logAction("CREATE", result, "AuditIssue");
    }

    @AfterReturning(pointcut = "updateMethod()", returning = "result")
    public void afterUpdate(JoinPoint jp, Object result) {
        logAction("UPDATE", result, "AuditIssue");
    }

    @After("deleteMethod()")
    public void afterDelete(JoinPoint jp) {
        Object[] args = jp.getArgs();
        Long id = args.length > 0 ? (Long) args[0] : null;
        saveLog("DELETE", "AuditIssue", id, "Soft deleted");
    }

    private void logAction(String action, Object result, String entityType) {
        try {
            Long id = null;
            if (result instanceof com.internship.tool.entity.AuditIssue issue) {
                id = issue.getId();
            }
            saveLog(action, entityType, id, action + " performed");
        } catch (Exception e) {
            log.warn("Audit logging failed: {}", e.getMessage());
        }
    }

    private void saveLog(String action, String entityType, Long entityId, String details) {
        try {
            String user = "system";
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) user = auth.getName();

            String ip = null;
            try {
                HttpServletRequest req = ((ServletRequestAttributes)
                        RequestContextHolder.currentRequestAttributes()).getRequest();
                ip = req.getRemoteAddr();
            } catch (Exception ignored) {}

            logRepo.save(AuditLog.builder()
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(action)
                    .performedBy(user)
                    .details(details)
                    .ipAddress(ip)
                    .build());
        } catch (Exception e) {
            log.warn("Could not save audit log: {}", e.getMessage());
        }
    }
}
