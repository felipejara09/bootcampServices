package com.example.bootcamp.domain.spi;

import com.example.bootcamp.domain.model.CapabilitySummary;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

public interface CapabilityGatewayPort {
    Flux<UUID> findExistingCapabilityIds(List<UUID> capabilityIds);
    Flux<CapabilitySummary> findCapabilitiesByIds(List<UUID> capabilityIds);
    Mono<Void> deleteCapability(UUID capabilityId);
}
