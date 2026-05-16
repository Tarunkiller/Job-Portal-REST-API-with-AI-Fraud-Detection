package com.hexagon.jobportal.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "job_verifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobVerification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "job_id", unique = true)
    private JobListing jobListing;

    private Integer riskScore;

    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel;

    @Enumerated(EnumType.STRING)
    private AiRecommendation recommendation;

    @Column(columnDefinition = "TEXT")
    private String flagsJson;

    @Column(columnDefinition = "TEXT")
    private String positiveSignalsJson;

    @Column(columnDefinition = "TEXT")
    private String reasoning;

    private LocalDateTime analyzedAt;

    @Builder.Default
    private Boolean reviewedByAdmin = false;

    @Enumerated(EnumType.STRING)
    private AiRecommendation adminOverride;
}
