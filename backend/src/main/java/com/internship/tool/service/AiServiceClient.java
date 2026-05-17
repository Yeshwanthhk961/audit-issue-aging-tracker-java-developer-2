package com.internship.tool.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.*;

@Service
@Slf4j
public class AiServiceClient {

    private final RestTemplate rest;
    private final String baseUrl;

    public AiServiceClient(RestTemplateBuilder builder,
                           @Value("${ai.service.url:http://localhost:5000}") String baseUrl,
                           @Value("${ai.service.timeout-seconds:10}") int timeoutSec) {
        this.rest    = builder.build();
        this.baseUrl = baseUrl;
    }

    // ── /describe ──────────────────────────────────────────────────
    public String describe(String issue) {
        try {
            Map<String, String> body = Map.of("issue", issue);
            ResponseEntity<Map<String, Object>> resp = rest.exchange(
                    baseUrl + "/describe", HttpMethod.POST,
                    new HttpEntity<>(body, jsonHeaders()),
                    new ParameterizedTypeReference<>() {});
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                return (String) resp.getBody().getOrDefault("description", "");
            }
        } catch (Exception e) {
            log.error("AI /describe failed: {}", e.getMessage());
        }
        return null;   // caller handles null gracefully
    }

    // ── /recommend ─────────────────────────────────────────────────
    public List<Map<String, String>> recommend(String issue) {
        try {
            Map<String, String> body = Map.of("issue", issue);
            ResponseEntity<Map<String, Object>> resp = rest.exchange(
                    baseUrl + "/recommend", HttpMethod.POST,
                    new HttpEntity<>(body, jsonHeaders()),
                    new ParameterizedTypeReference<>() {});
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                @SuppressWarnings("unchecked")
                List<Map<String, String>> recs =
                        (List<Map<String, String>>) resp.getBody().get("recommendations");
                return recs;
            }
        } catch (Exception e) {
            log.error("AI /recommend failed: {}", e.getMessage());
        }
        return List.of();
    }

    // ── /generate-report ───────────────────────────────────────────
    public Map<String, Object> generateReport(String issue) {
        try {
            Map<String, String> body = Map.of("issue", issue);
            ResponseEntity<Map<String, Object>> resp = rest.exchange(
                    baseUrl + "/generate-report", HttpMethod.POST,
                    new HttpEntity<>(body, jsonHeaders()),
                    new ParameterizedTypeReference<>() {});
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                return resp.getBody();
            }
        } catch (Exception e) {
            log.error("AI /generate-report failed: {}", e.getMessage());
        }
        return Map.of("is_fallback", true, "error", "AI service unavailable");
    }

    private HttpHeaders jsonHeaders() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }
}
