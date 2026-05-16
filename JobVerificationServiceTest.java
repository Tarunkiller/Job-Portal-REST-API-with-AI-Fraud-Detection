package com.hexagon.jobportal.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hexagon.jobportal.dto.AdminOverrideRequest;
import com.hexagon.jobportal.dto.ClaudeVerificationResult;
import com.hexagon.jobportal.dto.JobVerificationResponse;
import com.hexagon.jobportal.entity.AiRecommendation;
import com.hexagon.jobportal.entity.JobListing;
import com.hexagon.jobportal.entity.JobStatus;
import com.hexagon.jobportal.entity.JobVerification;
import com.hexagon.jobportal.entity.RiskLevel;
import com.hexagon.jobportal.entity.VerificationStatus;
import com.hexagon.jobportal.repository.JobListingRepository;
import com.hexagon.jobportal.repository.JobVerificationRepository;
import com.hexagon.jobportal.service.impl.JobVerificationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JobVerificationServiceTest {

    @Mock
    private ClaudeApiService claudeApiService;

    @Mock
    private JobVerificationRepository verificationRepo;

    @Mock
    private JobListingRepository jobRepo;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private JobVerificationServiceImpl jobVerificationService;

    @Test
    void verifyJobAsync_highRiskJob_setsStatusBlocked() throws Exception {
        JobListing job = new JobListing();
        job.setId(1L);
        job.setStatus(JobStatus.OPEN);

        ClaudeVerificationResult result = new ClaudeVerificationResult();
        result.setRiskScore(90);
        result.setRiskLevel("CRITICAL");
        result.setRecommendation("BLOCK");

        when(jobRepo.findById(1L)).thenReturn(Optional.of(job));
        when(claudeApiService.analyzeJobListing(job)).thenReturn(result);

        jobVerificationService.verifyJobAsync(1L);

        assertEquals(JobStatus.CLOSED, job.getStatus());
        assertEquals(VerificationStatus.BLOCKED, job.getVerificationStatus());
        verify(verificationRepo, times(1)).save(any(JobVerification.class));
        verify(jobRepo, times(1)).save(job);
    }

    @Test
    void adminOverride_approveDecision_setsJobOpen() {
        JobListing job = new JobListing();
        job.setId(1L);
        job.setStatus(JobStatus.CLOSED);

        JobVerification v = new JobVerification();
        v.setJobListing(job);

        AdminOverrideRequest request = new AdminOverrideRequest();
        request.setDecision(AiRecommendation.APPROVE);

        when(verificationRepo.findByJobListingId(1L)).thenReturn(Optional.of(v));

        JobVerificationResponse response = jobVerificationService.adminOverride(1L, request);

        assertNotNull(response);
        assertEquals(JobStatus.OPEN, job.getStatus());
        assertEquals(VerificationStatus.VERIFIED, job.getVerificationStatus());
        verify(jobRepo, times(1)).save(job);
        verify(verificationRepo, times(1)).save(v);
    }
    
    @Test
    void adminOverride_rejectDecision_setsJobClosed() {
        JobListing job = new JobListing();
        job.setId(1L);
        job.setStatus(JobStatus.OPEN);

        JobVerification v = new JobVerification();
        v.setJobListing(job);

        AdminOverrideRequest request = new AdminOverrideRequest();
        request.setDecision(AiRecommendation.REJECT);

        when(verificationRepo.findByJobListingId(1L)).thenReturn(Optional.of(v));

        JobVerificationResponse response = jobVerificationService.adminOverride(1L, request);

        assertNotNull(response);
        assertEquals(JobStatus.CLOSED, job.getStatus());
        assertEquals(VerificationStatus.BLOCKED, job.getVerificationStatus());
        verify(jobRepo, times(1)).save(job);
        verify(verificationRepo, times(1)).save(v);
    }
}
