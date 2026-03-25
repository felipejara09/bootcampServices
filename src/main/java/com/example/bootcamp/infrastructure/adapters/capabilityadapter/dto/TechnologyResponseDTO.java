package com.example.bootcamp.infrastructure.adapters.capabilityadapter.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class TechnologyResponseDTO {
    private UUID id;
    private String name;
}
