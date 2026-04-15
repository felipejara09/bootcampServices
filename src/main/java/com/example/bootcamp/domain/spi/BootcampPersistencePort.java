package com.example.bootcamp.domain.spi;

import com.example.bootcamp.domain.model.Bootcamp;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface BootcampPersistencePort {
    Mono<Boolean> existsByName(String name);
    Mono<Bootcamp> save(Bootcamp bootcamp);
    Mono<Void> deleteBootcamp(UUID bootcampId);
    Mono<Bootcamp> findById(UUID bootcampId);
    Mono<Boolean> existsById(UUID bootcampId);
}
