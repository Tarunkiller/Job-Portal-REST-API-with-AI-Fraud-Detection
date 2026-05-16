package com.hexagon.jobportal.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class JobResponse {
    private Long id;
    private String title;
    private String companyName;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String location;
    private String status;
    private String verificationStatus;
}
