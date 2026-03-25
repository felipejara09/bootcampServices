package com.example.bootcamp.domain.model;

import java.util.List;
import java.util.UUID;

public record CapabilitySummary(
        UUID id,
        String name,
        List<TechnologySummary> technologies
) {
}
