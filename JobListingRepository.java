package com.hexagon.jobportal.repository;

import com.hexagon.jobportal.entity.JobListing;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobListingRepository extends JpaRepository<JobListing, Long> {
}
