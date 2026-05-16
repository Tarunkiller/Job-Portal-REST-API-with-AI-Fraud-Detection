package com.hexagon.jobportal.dto;

import lombok.Data;
import java.util.List;

@Data
public class ClaudeVerificationResult {
    private int riskScore;
    private String riskLevel;
    private String recommendation;
    private List<FlagDto> flags;
    private List<String> positiveSignals;
    private String reasoning;
}
