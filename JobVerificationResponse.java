package com.hexagon.jobportal.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class JobVerificationResponse {
    private Long jobId;
    private String jobTitle;
    private Integer riskScore;
    private String riskLevel;
    private String recommendation;
    private String verificationStatus;
    private List<FlagDto> flags;
    private List<String> positiveSignals;
    private String reasoning;
    private Boolean reviewedByAdmin;
    private String adminOverride;
    private LocalDateTime analyzedAt;
}
