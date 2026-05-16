package com.hexagon.jobportal.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hexagon.jobportal.config.AnthropicConfig;
import com.hexagon.jobportal.dto.ClaudeVerificationResult;
import com.hexagon.jobportal.entity.JobListing;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClaudeApiService {

    private final AnthropicConfig config;
    private final ObjectMapper objectMapper;
    private final WebClient.Builder webClientBuilder;

    private static final String SYSTEM_PROMPT = """
        You are a job fraud detection AI for an Indian job portal. 
        Analyze job listings for signs of being fake, fraudulent, or suspicious.
        
        Common fake job red flags in India:
        - Salary too high for role/experience level (e.g. ₹1L/month for a fresher internship)
        - Vague company name that doesn't sound real or is misspelled
        - No clear company domain email (personal Gmail, Yahoo used for corporate hiring)
        - Description full of buzzwords but no real responsibilities
        - Requires upfront payment, registration fee, or training fee
        - Promises unrealistic benefits (laptop, phone, foreign trips for interns)
        - "No experience needed" + extremely high pay
        - Urgency pressure ("apply in 24 hours or miss out")
        - Multi-level marketing or pyramid scheme language
        - Requests personal/bank details in the job description
        - Location mismatch (international company hiring locally but contact is personal number)
        
        Legitimate calibration for India:
        - Internship stipends ₹10,000-₹35,000/month are normal
        - "Work from home" roles are now common and not automatically suspicious
        - Small companies may use shared email domains
        - Brief descriptions are okay if the company is well-known
        
        Respond ONLY with valid JSON — no preamble, no markdown fences. Exactly:
        {
          "riskScore": <0-100 integer>,
          "riskLevel": <"LOW"|"MEDIUM"|"HIGH"|"CRITICAL">,
          "recommendation": <"APPROVE"|"REVIEW"|"REJECT"|"BLOCK">,
          "flags": [{"type": <string>, "description": <string>, "severity": <"LOW"|"MEDIUM"|"HIGH">}],
          "positiveSignals": [<string array>],
          "reasoning": "<2-3 sentence assessment>"
        }
        """;

    @CircuitBreaker(name = "claudeApi", fallbackMethod = "buildFallbackResult")
    public ClaudeVerificationResult analyzeJobListing(JobListing job) {
        String jobContent = buildJobContent(job);

        Map<String, Object> requestBody = Map.of(
            "model", config.getModel(),
            "max_tokens", config.getMaxTokens(),
            "system", SYSTEM_PROMPT,
            "messages", List.of(Map.of(
                "role", "user",
                "content", "Analyze this job listing for fraud:\n\n" + jobContent
            ))
        );

        try {
            WebClient client = webClientBuilder
                .baseUrl(config.getUrl())
                .defaultHeader("x-api-key", config.getKey())
                .defaultHeader("anthropic-version", "2023-06-01")
                .defaultHeader("Content-Type", "application/json")
                .build();

            String response = client.post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(30))
                .block();

            return parseClaudeResponse(response);

        } catch (Exception e) {
            log.error("Claude API call failed for job {}: {}", job.getId(), e.getMessage());
            throw e; // Rethrow so circuit breaker can track failures
        }
    }

    // Fallback method for Circuit Breaker
    public ClaudeVerificationResult buildFallbackResult(JobListing job, Throwable t) {
        log.error("Circuit breaker triggered or API failed for job {}: {}", job.getId(), t.getMessage());
        ClaudeVerificationResult fallback = new ClaudeVerificationResult();
        fallback.setRiskScore(0);
        fallback.setRiskLevel("LOW");
        fallback.setRecommendation("REVIEW");
        fallback.setFlags(List.of());
        fallback.setPositiveSignals(List.of("Verification service temporarily unavailable (Cloud Resilience Active)"));
        fallback.setReasoning("System is under heavy load or AI API is down. Manual review recommended.");
        return fallback;
    }

    private String buildJobContent(JobListing job) {
        return String.format("""
            Job Title: %s
            Company: %s
            Salary Range: ₹%s - ₹%s per month
            Location: %s
            Job Type: %s
            Description: %s
            Requirements: %s
            Contact: %s
            """,
            job.getTitle(),
            job.getCompany() != null ? job.getCompany().getName() : "not specified",
            job.getSalaryMin() != null ? job.getSalaryMin().toPlainString() : "not specified",
            job.getSalaryMax() != null ? job.getSalaryMax().toPlainString() : "not specified",
            job.getLocation(),
            job.getJobType(),
            job.getDescription(),
            job.getRequirements() != null ? job.getRequirements() : "not specified",
            (job.getCompany() != null && job.getCompany().getWebsite() != null) ? job.getCompany().getWebsite() : "not specified"
        );
    }

    private ClaudeVerificationResult parseClaudeResponse(String rawResponse) throws Exception {
        JsonNode root = objectMapper.readTree(rawResponse);
        String text = root.path("content").get(0).path("text").asText();
        text = text.replaceAll("```json|```", "").trim();
        return objectMapper.readValue(text, ClaudeVerificationResult.class);
    }

    private ClaudeVerificationResult buildFallbackResult() {
        return buildFallbackResult(null, new RuntimeException("Direct fallback called"));
    }
}
