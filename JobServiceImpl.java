package com.hexagon.jobportal.service.impl;

import com.hexagon.jobportal.dto.JobRequest;
import com.hexagon.jobportal.dto.JobResponse;
import com.hexagon.jobportal.entity.Company;
import com.hexagon.jobportal.entity.JobListing;
import com.hexagon.jobportal.exception.ResourceNotFoundException;
import com.hexagon.jobportal.repository.JobListingRepository;
import com.hexagon.jobportal.service.JobService;
import com.hexagon.jobportal.service.JobVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobListingRepository jobRepo;
    private final JobVerificationService jobVerificationService;

    @Override
    public JobResponse createJob(JobRequest request) {
        JobListing job = new JobListing();
        job.setTitle(request.getTitle());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setLocation(request.getLocation());
        job.setJobType(request.getJobType());
        job.setDescription(request.getDescription());
        job.setRequirements(request.getRequirements());

        if (request.getCompanyName() != null) {
            Company company = new Company();
            company.setName(request.getCompanyName());
            job.setCompany(company);
        }

        JobListing saved = jobRepo.save(job);

        jobVerificationService.verifyJobAsync(saved.getId());

        return toJobResponse(saved);
    }

    @Override
    public JobResponse getJob(Long id) {
        JobListing job = jobRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + id));
        return toJobResponse(job);
    }

    private JobResponse toJobResponse(JobListing job) {
        JobResponse resp = new JobResponse();
        resp.setId(job.getId());
        resp.setTitle(job.getTitle());
        resp.setSalaryMin(job.getSalaryMin());
        resp.setSalaryMax(job.getSalaryMax());
        resp.setLocation(job.getLocation());
        resp.setStatus(job.getStatus().name());
        resp.setVerificationStatus(job.getVerificationStatus().name());
        if (job.getCompany() != null) {
            resp.setCompanyName(job.getCompany().getName());
        }
        return resp;
    }
}
