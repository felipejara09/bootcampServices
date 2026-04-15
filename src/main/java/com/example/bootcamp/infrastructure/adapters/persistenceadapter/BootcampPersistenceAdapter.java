package com.example.bootcamp.infrastructure.adapters.persistenceadapter;

import com.example.bootcamp.domain.model.Bootcamp;
import com.example.bootcamp.domain.spi.BootcampPersistencePort;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.entity.BootcampCapabilityEntity;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.mapper.BootcampEntityMapper;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.repository.BootcampCapabilityRepository;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.repository.BootcampRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class BootcampPersistenceAdapter implements BootcampPersistencePort {

    private final BootcampRepository bootcampRepository;
    private final BootcampCapabilityRepository bootcampCapabilityRepository;
    private final BootcampEntityMapper bootcampEntityMapper;
    private final TransactionalOperator transactionalOperator;


    @Override
    public Mono<Boolean> existsByName(String name) {
        return bootcampRepository.existsByName(name);
    }

    @Override
    public Mono<Bootcamp> save(Bootcamp bootcamp) {
        return bootcampRepository.save(bootcampEntityMapper.toEntity(bootcamp))
                .flatMap(savedEntity ->
                        bootcampCapabilityRepository.saveAll(
                                        toRelations(savedEntity.getId(), bootcamp.capabilityIds())
                                )
                                .then(Mono.just(savedEntity))
                )
                .map(entity -> bootcampEntityMapper.toDomainWithCapabilities(
                        entity,
                        bootcamp.capabilityIds()
                ));
    }

    @Override
    public Mono<Void> deleteBootcamp(UUID bootcampId) {

        return bootcampCapabilityRepository.deleteAllByBootcampId(bootcampId)
                .then(bootcampRepository.deleteById(bootcampId))
                .as(transactionalOperator::transactional);
    }

    @Override
    public Mono<Bootcamp> findById(UUID bootcampId) {
        return bootcampRepository.findById(bootcampId)
                .flatMap(entity ->
                        bootcampCapabilityRepository.findAllByBootcampId(entity.getId())
                                .map(relation -> relation.getCapabilityId())
                                .collectList()
                                .map(capabilityIds -> bootcampEntityMapper.toDomainWithCapabilities(entity, capabilityIds))
                );
    }

    @Override
    public Mono<Boolean> existsById(UUID bootcampId) {
        return bootcampRepository.existsById(bootcampId);
    }

    private List<BootcampCapabilityEntity> toRelations(UUID bootcampId, List<UUID> capabilityIds) {
        return capabilityIds.stream()
                .map(capabilityId -> new BootcampCapabilityEntity(bootcampId, capabilityId))
                .toList();
    }


}
