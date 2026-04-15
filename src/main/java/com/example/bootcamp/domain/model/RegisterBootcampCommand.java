package com.example.bootcamp.domain.model;


import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RegisterBootcampCommand(
        String name,
        String description,
        LocalDate launchDate,
        Integer duration,
        List<UUID> capabilityIds
) {}
