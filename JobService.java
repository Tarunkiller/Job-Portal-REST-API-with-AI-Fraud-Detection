package com.hexagon.jobportal.service;

import com.hexagon.jobportal.dto.JobRequest;
import com.hexagon.jobportal.dto.JobResponse;

public interface JobService {
    JobResponse createJob(JobRequest request);
    JobResponse getJob(Long id);
}
