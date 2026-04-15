package com.example.bootcamp.infrastructure.adapters.reportadapter.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TechnologyReportDTO {
    private UUID id;
    private String name;
}
