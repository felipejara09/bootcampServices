package com.example.bootcamp.infrastructure.adapters.persistenceadapter.repository;

import com.example.bootcamp.infrastructure.adapters.persistenceadapter.entity.BootcampSummaryEntity;
import org.springframework.data.repository.reactive.ReactiveSortingRepository;
import reactor.core.publisher.Flux;

import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface BootcampSummaryRepository extends ReactiveSortingRepository<BootcampSummaryEntity, UUID> {

    Flux<BootcampSummaryEntity> findAllBy(Pageable pageable);
    Mono<Long> count();
}
