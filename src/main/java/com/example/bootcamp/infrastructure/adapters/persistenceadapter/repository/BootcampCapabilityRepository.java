package com.example.bootcamp.infrastructure.adapters.persistenceadapter.repository;

import com.example.bootcamp.infrastructure.adapters.persistenceadapter.entity.BootcampCapabilityEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface BootcampCapabilityRepository extends ReactiveCrudRepository<BootcampCapabilityEntity, Void> {
    Flux<BootcampCapabilityEntity> findAllByBootcampId(UUID bootcampId);
    Flux<BootcampCapabilityEntity> findAllByCapabilityId(UUID capabilityId);
    Mono<Void> deleteAllByBootcampId(UUID bootcampId);
}
