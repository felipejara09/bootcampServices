package com.example.bootcamp.infrastructure.adapters.capabilityadapter.dto;

import com.example.bootcamp.infrastructure.adapters.persistenceadapter.entity.BootcampCapabilityEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class CapabilityResponseDTO {
    private UUID id;
    private String name;
    private List<TechnologyResponseDTO> technologies;
}
