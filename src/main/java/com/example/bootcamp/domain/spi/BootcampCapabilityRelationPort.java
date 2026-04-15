package com.example.bootcamp.domain.spi;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface BootcampCapabilityRelationPort {
    Flux<UUID> findCapabilityIdsByBootcampId(UUID bootcampId);
    Mono<Long> countBootcampsByCapabilityId(UUID capabilityId);
    Mono<Void> deleteByBootcampId(UUID bootcampId);
}
