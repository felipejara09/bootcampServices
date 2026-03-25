package com.example.bootcamp.domain.model;

import java.time.LocalDate;
import java.util.UUID;

public record BootcampListItemFlat(
        UUID id,
        String name,
        String description,
        LocalDate launchDate,
        Integer duration,
        int capabilityCount
) {
}
