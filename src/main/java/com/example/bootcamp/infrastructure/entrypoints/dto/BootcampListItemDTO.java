package com.example.bootcamp.infrastructure.entrypoints.dto;

import com.example.bootcamp.domain.model.CapabilitySummary;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class BootcampListItemDTO {
    private UUID id;
    private String name;
    private String description;
    private LocalDate lauchDate;
    private Integer duration;
    private int capabilityCount;
    private List<CapabilitySummaryDTO> capabilities;
}
