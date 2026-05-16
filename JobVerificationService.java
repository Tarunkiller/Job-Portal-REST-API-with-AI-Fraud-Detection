package com.hexagon.jobportal.service;

import com.hexagon.jobportal.dto.AdminOverrideRequest;
import com.hexagon.jobportal.dto.JobVerificationResponse;
import com.hexagon.jobportal.dto.VerificationStatsResponse;

import java.util.List;

public interface JobVerificationService {
    void verifyJobAsync(Long jobId);
    List<JobVerificationResponse> getFlaggedJobs();
    JobVerificationResponse adminOverride(Long jobId, AdminOverrideRequest request);
    VerificationStatsResponse getVerificationStats();
}
