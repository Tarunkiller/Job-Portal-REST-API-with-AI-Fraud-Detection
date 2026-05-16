package com.hexagon.jobportal.dto;

import lombok.Data;

@Data
public class FlagDto {
    private String type;
    private String description;
    private String severity; // LOW, MEDIUM, HIGH
}
