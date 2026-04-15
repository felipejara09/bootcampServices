package com.example.bootcamp.infrastructure.entrypoints.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class RegisterBootcampCommandDTO {

    private String name;
    private String description;
    private LocalDate launchDate;
    private Integer duration;
    private List<UUID> capabilityIds;


}
