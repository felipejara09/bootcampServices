package com.example.bootcamp.domain.usecase;

import com.example.bootcamp.domain.api.BootcampServicePort;
import com.example.bootcamp.domain.enums.TechnicalMessage;
import com.example.bootcamp.domain.exceptions.BusinessException;
import com.example.bootcamp.domain.model.*;
import com.example.bootcamp.domain.spi.BootcampCapabilityRelationPort;
import com.example.bootcamp.domain.spi.BootcampPersistencePort;
import com.example.bootcamp.domain.spi.BootcampQueryPort;
import com.example.bootcamp.domain.spi.CapabilityGatewayPort;
import com.example.bootcamp.domain.validation.BootcampPageQueryValidator;
import com.example.bootcamp.domain.validation.BootcampValidator;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.*;

@RequiredArgsConstructor
public class BootcampUseCase implements BootcampServicePort {

    private final BootcampPersistencePort bootcampPersistencePort;
    private final BootcampQueryPort bootcampQueryPort;
    private final BootcampCapabilityRelationPort bootcampCapabilityRelationPort;
    private final CapabilityGatewayPort capabilityGatewayPort;

    @Override
    public Mono<Bootcamp> registerBootcamp(
            String name,
            String description,
            LocalDate launchDate,
            Integer duration,
            List<UUID> capabilityIds
    ) {
        Bootcamp bootcamp = buildBootcamp(name, description, launchDate, duration, capabilityIds);

        return BootcampValidator.validate(bootcamp)
                .flatMap(this::validateBootcampDoesNotExist)
                .flatMap(this::validateCapabilitiesExist)
                .flatMap(bootcampPersistencePort::save);
    }

    @Override
    public Mono<PageModel<BootcampListItem>> listBootcamps(BootcampPageQuery query) {
        return BootcampPageQueryValidator.validate(query)
                .flatMap(bootcampQueryPort::findPage)
                .flatMap(this::buildBootcampPage);
    }

    private Mono<PageModel<BootcampListItem>> buildBootcampPage(PageModel<BootcampListItemFlat> page) {
        if (page.getContent().isEmpty()) {
            return Mono.just(PageModel.empty(page.getPageNumber(), page.getPageSize()));
        }

        return Flux.fromIterable(page.getContent())
                .flatMap(this::enrichBootcamp)
                .collectList()
                .map(enrichedContent -> new PageModel<>(
                        enrichedContent,
                        page.getPageNumber(),
                        page.getPageSize(),
                        page.getTotalElements(),
                        page.getTotalPages(),
                        page.isFirst(),
                        page.isLast()
                ));
    }

    private Mono<BootcampListItem> enrichBootcamp(BootcampListItemFlat flatItem) {
        return bootcampCapabilityRelationPort.findCapabilityIdsByBootcampId(flatItem.id())
                .collectList()
                .flatMap(capabilityIds -> capabilityGatewayPort.findCapabilitiesByIds(capabilityIds)
                        .collectList()
                        .map(capabilities -> new BootcampListItem(
                                flatItem.id(),
                                flatItem.name(),
                                flatItem.description(),
                                flatItem.launchDate(),
                                flatItem.duration(),
                                flatItem.capabilityCount(),
                                capabilities
                        )));
    }





    private Mono<Bootcamp> validateBootcampDoesNotExist(Bootcamp bootcamp) {
        return bootcampPersistencePort.existsByName(bootcamp.name())
                .flatMap(exists ->
                        Boolean.TRUE.equals(exists)
                                ? Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_ALREADY_EXISTS))
                                : Mono.just(bootcamp)
                );
    }

    private Mono<Bootcamp> validateCapabilitiesExist(Bootcamp bootcamp) {
        Set<UUID> requestedIds = new HashSet<>(bootcamp.capabilityIds());

        return capabilityGatewayPort.findExistingCapabilityIds(bootcamp.capabilityIds())
                .collectList()
                .map(HashSet::new)
                .flatMap(existingIds -> {
                    if (existingIds.size() != requestedIds.size()) {
                        return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_CAPABILITY_NOT_FOUND));
                    }
                    return Mono.just(bootcamp);
                });
    }

    private Bootcamp buildBootcamp(
            String name,
            String description,
            LocalDate launchDate,
            Integer duration,
            List<UUID> capabilityIds
    ) {
        return new Bootcamp(
                null,
                normalize(name),
                normalize(description),
                launchDate,
                duration,
                capabilityIds
        );
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }
}
