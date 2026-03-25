package com.example.bootcamp.infrastructure.adapters.persistenceadapter;

import com.example.bootcamp.domain.model.Bootcamp;
import com.example.bootcamp.domain.spi.BootcampPersistencePort;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.entity.BootcampCapabilityEntity;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.mapper.BootcampEntityMapper;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.repository.BootcampCapabilityRepository;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.repository.BootcampRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.List;

@RequiredArgsConstructor
public class BootcampPersistenceAdapter implements BootcampPersistencePort {

    private final BootcampRepository bootcampRepository;
    private final BootcampCapabilityRepository bootcampCapabilityRepository;
    private final BootcampEntityMapper bootcampEntityMapper;

    @Override
    public Mono<Boolean> existsByName(String name) {
        return bootcampRepository.existsByName(name);
    }

    @Override
    public Mono<Bootcamp> save(Bootcamp bootcamp) {
        return bootcampRepository.save(bootcampEntityMapper.toEntity(bootcamp))
                .flatMap(savedBootcamp -> {
                    List<BootcampCapabilityEntity> relations = bootcamp.capabilityIds().stream()
                            .map(capabilityId -> new BootcampCapabilityEntity(savedBootcamp.getId(), capabilityId))
                            .toList();

                    return bootcampCapabilityRepository.saveAll(relations)
                            .then(Mono.just(new Bootcamp(
                                    savedBootcamp.getId(),
                                    savedBootcamp.getName(),
                                    savedBootcamp.getDescription(),
                                    savedBootcamp.getLaunchDate(),
                                    savedBootcamp.getDuration(),
                                    bootcamp.capabilityIds()
                            )));
                });
    }
}
