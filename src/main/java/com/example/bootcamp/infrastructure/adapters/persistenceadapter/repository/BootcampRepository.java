package com.example.bootcamp.infrastructure.adapters.persistenceadapter.repository;

import com.example.bootcamp.infrastructure.adapters.persistenceadapter.entity.BootcampEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface BootcampRepository extends ReactiveCrudRepository<BootcampEntity, UUID> {
    Mono<Boolean> existsByName(String name);

    Mono<Boolean> existsById(UUID id);
}
