package com.hexagon.jobportal.repository;

import com.hexagon.jobportal.entity.AiRecommendation;
import com.hexagon.jobportal.entity.JobVerification;
import com.hexagon.jobportal.entity.RiskLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface JobVerificationRepository extends JpaRepository<JobVerification, Long> {
    Optional<JobVerification> findByJobListingId(Long jobId);
    List<JobVerification> findByRiskLevelIn(List<RiskLevel> levels);
    long countByRecommendation(AiRecommendation recommendation);
    long countByReviewedByAdmin(boolean reviewed);
}
