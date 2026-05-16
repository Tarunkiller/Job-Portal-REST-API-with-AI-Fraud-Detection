package com.hexagon.jobportal.dto;

import com.hexagon.jobportal.entity.AiRecommendation;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdminOverrideRequest {
    @NotNull
    private AiRecommendation decision; // APPROVE or REJECT
    private String adminNote;
}
