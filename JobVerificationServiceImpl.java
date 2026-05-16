package com.hexagon.jobportal.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hexagon.jobportal.dto.AdminOverrideRequest;
import com.hexagon.jobportal.dto.ClaudeVerificationResult;
import com.hexagon.jobportal.dto.FlagDto;
import com.hexagon.jobportal.dto.JobVerificationResponse;
import com.hexagon.jobportal.dto.VerificationStatsResponse;
import com.hexagon.jobportal.entity.AiRecommendation;
import com.hexagon.jobportal.entity.JobListing;
import com.hexagon.jobportal.entity.JobStatus;
import com.hexagon.jobportal.entity.JobVerification;
import com.hexagon.jobportal.entity.RiskLevel;
import com.hexagon.jobportal.entity.VerificationStatus;
import com.hexagon.jobportal.exception.ResourceNotFoundException;
import com.hexagon.jobportal.repository.JobListingRepository;
import com.hexagon.jobportal.repository.JobVerificationRepository;
import com.hexagon.jobportal.service.ClaudeApiService;
import com.hexagon.jobportal.service.JobVerificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobVerificationServiceImpl implements JobVerificationService {

    private final ClaudeApiService claudeApiService;
    private final JobVerificationRepository verificationRepo;
    private final JobListingRepository jobRepo;
    private final ObjectMapper objectMapper;

    @Async
    @Override
    public void verifyJobAsync(Long jobId) {
        try {
            JobListing job = jobRepo.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));

            log.info("Starting AI verification for job {}", jobId);
            ClaudeVerificationResult result = claudeApiService.analyzeJobListing(job);

            JobVerification verification = JobVerification.builder()
                .jobListing(job)
                .riskScore(result.getRiskScore())
                .riskLevel(RiskLevel.valueOf(result.getRiskLevel()))
                .recommendation(AiRecommendation.valueOf(result.getRecommendation()))
                .flagsJson(objectMapper.writeValueAsString(result.getFlags()))
                .positiveSignalsJson(objectMapper.writeValueAsString(result.getPositiveSignals()))
                .reasoning(result.getReasoning())
                .analyzedAt(LocalDateTime.now())
                .reviewedByAdmin(false)
                .build();

            verificationRepo.save(verification);

            VerificationStatus newStatus = switch (result.getRecommendation()) {
                case "APPROVE" -> VerificationStatus.VERIFIED;
                case "REVIEW"  -> VerificationStatus.UNDER_REVIEW;
                case "REJECT", "BLOCK" -> VerificationStatus.BLOCKED;
                default -> VerificationStatus.UNDER_REVIEW;
            };

            job.setVerificationStatus(newStatus);
            job.setVerificationScore(result.getRiskScore());

            if (List.of("REJECT","BLOCK").contains(result.getRecommendation())) {
                job.setStatus(JobStatus.CLOSED);
                log.warn("Job {} auto-blocked. Risk score: {} Reason: {}",
                    jobId, result.getRiskScore(), result.getReasoning());
            }

            jobRepo.save(job);
            log.info("Verification complete for job {}. Result: {} (score: {})",
                jobId, result.getRecommendation(), result.getRiskScore());

        } catch (Exception e) {
            log.error("Verification failed for job {}: {}", jobId, e.getMessage());
        }
    }

    @Override
    public List<JobVerificationResponse> getFlaggedJobs() {
        return verificationRepo.findByRiskLevelIn(List.of(RiskLevel.HIGH, RiskLevel.CRITICAL))
            .stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    public JobVerificationResponse adminOverride(Long jobId, AdminOverrideRequest request) {
        JobVerification v = verificationRepo.findByJobListingId(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Verification not found"));

        v.setAdminOverride(request.getDecision());
        v.setReviewedByAdmin(true);

        JobListing job = v.getJobListing();
        if (request.getDecision() == AiRecommendation.APPROVE) {
            job.setVerificationStatus(VerificationStatus.VERIFIED);
            job.setStatus(JobStatus.OPEN);
        } else {
            job.setVerificationStatus(VerificationStatus.BLOCKED);
            job.setStatus(JobStatus.CLOSED);
        }

        jobRepo.save(job);
        verificationRepo.save(v);
        return toResponse(v);
    }

    @Override
    public VerificationStatsResponse getVerificationStats() {
        long approved = verificationRepo.countByRecommendation(AiRecommendation.APPROVE);
        long rejected = verificationRepo.countByRecommendation(AiRecommendation.REJECT) +
                        verificationRepo.countByRecommendation(AiRecommendation.BLOCK);
        long pending = verificationRepo.countByRecommendation(AiRecommendation.REVIEW) -
                       verificationRepo.countByReviewedByAdmin(true);
                       
        return new VerificationStatsResponse(approved, rejected, Math.max(0, pending));
    }

    private JobVerificationResponse toResponse(JobVerification v) {
        JobVerificationResponse dto = new JobVerificationResponse();
        dto.setJobId(v.getJobListing().getId());
        dto.setJobTitle(v.getJobListing().getTitle());
        dto.setRiskScore(v.getRiskScore());
        dto.setRiskLevel(v.getRiskLevel() != null ? v.getRiskLevel().name() : null);
        dto.setRecommendation(v.getRecommendation() != null ? v.getRecommendation().name() : null);
        dto.setVerificationStatus(v.getJobListing().getVerificationStatus().name());
        
        try {
            if (v.getFlagsJson() != null) {
                dto.setFlags(objectMapper.readValue(v.getFlagsJson(), new TypeReference<List<FlagDto>>() {}));
            }
            if (v.getPositiveSignalsJson() != null) {
                dto.setPositiveSignals(objectMapper.readValue(v.getPositiveSignalsJson(), new TypeReference<List<String>>() {}));
            }
        } catch (Exception e) {
            log.error("Failed to parse JSON arrays in verification result for job {}", v.getJobListing().getId());
        }

        dto.setReasoning(v.getReasoning());
        dto.setReviewedByAdmin(v.getReviewedByAdmin());
        dto.setAdminOverride(v.getAdminOverride() != null ? v.getAdminOverride().name() : null);
        dto.setAnalyzedAt(v.getAnalyzedAt());
        return dto;
    }
}
