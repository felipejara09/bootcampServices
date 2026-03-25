package com.example.bootcamp.infrastructure.entrypoints.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class CapabilitySummaryDTO {
    private UUID id;
    private String name;
    private List<TechnologySummaryDTO> technologies;
}
