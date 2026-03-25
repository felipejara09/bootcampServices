package com.example.bootcamp.domain.model;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record BootcampListItem(
        UUID id,
        String name,
        String description,
        LocalDate launchDate,
        Integer duration,
        int capabilityCount,
        List<CapabilitySummary> capabilities
) {
}
