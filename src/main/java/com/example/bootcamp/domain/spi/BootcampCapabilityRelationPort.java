package com.example.bootcamp.domain.spi;

import reactor.core.publisher.Flux;

import java.util.UUID;

public interface BootcampCapabilityRelationPort {
    Flux<UUID> findCapabilityIdsByBootcampId(UUID bootcampId);
}
