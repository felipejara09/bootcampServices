package com.example.bootcamp.infrastructure.adapters.persistenceadapter;

import com.example.bootcamp.domain.spi.BootcampCapabilityRelationPort;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.repository.BootcampCapabilityRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RequiredArgsConstructor
public class BootcampCapabilityRelationAdapter implements BootcampCapabilityRelationPort {

    private final BootcampCapabilityRepository repository;

    @Override
    public Flux<UUID> findCapabilityIdsByBootcampId(UUID bootcampId) {
        return repository.findAllByBootcampId(bootcampId)
                .map(relation -> relation.getCapabilityId());
    }

    @Override
    public Mono<Long> countBootcampsByCapabilityId(UUID capabilityId) {
        return repository.findAllByCapabilityId(capabilityId).count();
    }

    @Override
    public Mono<Void> deleteByBootcampId(UUID bootcampId) {
        return repository.deleteAllByBootcampId(bootcampId);
    }
}
