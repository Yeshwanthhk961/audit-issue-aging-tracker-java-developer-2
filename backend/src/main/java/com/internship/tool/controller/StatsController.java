package com.internship.tool.controller;

import com.internship.tool.service.AuditIssueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Stats", description = "Dashboard KPI statistics")
@SecurityRequirement(name = "bearerAuth")
public class StatsController {

    private final AuditIssueService issueService;

    @GetMapping("/stats")
    @Operation(summary = "Get dashboard KPIs: total, open, in-progress, resolved, overdue, avg resolution days")
    public ResponseEntity<Map<String, Object>> stats() {
        return ResponseEntity.ok(issueService.getStats());
    }
}
