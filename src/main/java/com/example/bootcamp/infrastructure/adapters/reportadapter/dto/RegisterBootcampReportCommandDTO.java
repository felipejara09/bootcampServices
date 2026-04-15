package com.example.bootcamp.infrastructure.adapters.reportadapter.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterBootcampReportCommandDTO {
    private UUID bootcampId;
    private String name;
    private String description;
    private LocalDate launchDate;
    private Integer duration;
    private Integer capabilityCount;
    private Integer technologyCount;
    private Integer enrolledCount;
    private List<CapabilityReportDTO> capabilities;
}
