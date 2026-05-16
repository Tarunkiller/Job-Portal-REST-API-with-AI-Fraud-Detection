package com.hexagon.jobportal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VerificationStatsResponse {
    private long totalApproved;
    private long totalRejected;
    private long pendingReview;
}
