package com.hexagon.jobportal.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class JobRequest {
    private String title;
    private String companyName;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String location;
    private String jobType;
    private String description;
    private String requirements;
}
