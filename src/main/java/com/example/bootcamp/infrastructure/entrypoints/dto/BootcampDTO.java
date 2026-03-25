package com.example.bootcamp.infrastructure.entrypoints.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;


@Getter
@Setter
public class BootcampDTO {

    private UUID id;

    @NotBlank
    private String name;

    @NotBlank
    private String description;

    private LocalDate launchDate;
    private Integer duration;
    private List<UUID> capabilityIds;
}
