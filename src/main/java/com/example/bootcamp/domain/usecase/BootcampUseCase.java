package com.example.bootcamp.domain.usecase;

import com.example.bootcamp.domain.api.BootcampServicePort;
import com.example.bootcamp.domain.enums.TechnicalMessage;
import com.example.bootcamp.domain.exceptions.BusinessException;
import com.example.bootcamp.domain.model.*;
import com.example.bootcamp.domain.spi.*;
import com.example.bootcamp.domain.validation.BootcampPageQueryValidator;
import com.example.bootcamp.domain.validation.BootcampValidator;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;

import static com.example.bootcamp.domain.constants.DomainConstants.CAPABILITY_NONE;

@RequiredArgsConstructor
public class BootcampUseCase implements BootcampServicePort {

    private final BootcampPersistencePort bootcampPersistencePort;
    private final BootcampQueryPort bootcampQueryPort;
    private final BootcampCapabilityRelationPort bootcampCapabilityRelationPort;
    private final CapabilityGatewayPort capabilityGatewayPort;
    private final BootcampReportPublisherPort bootcampReportPublisherPort;

    @Override
    public Mono<Bootcamp> registerBootcamp(RegisterBootcampCommand command) {
        return Mono.just(command)
                .map(this::toBootcamp)
                .flatMap(BootcampValidator::validate)
                .flatMap(this::validateBootcampDoesNotExist)
                .flatMap(this::validateCapabilitiesExist)
                .flatMap(bootcampPersistencePort::save)
                .doOnSuccess(bootcampReportPublisherPort::publishBootcampRegistered);
    }

    @Override
    public Mono<PageModel<BootcampListItem>> listBootcamps(BootcampPageQuery query) {
        return BootcampPageQueryValidator.validate(query)
                .flatMap(bootcampQueryPort::findPage)
                .flatMap(this::buildBootcampPage);
    }

    @Override
    public Mono<Void> deleteBootcamp(UUID bootcampId) {

        return bootcampCapabilityRelationPort.findCapabilityIdsByBootcampId(bootcampId)
                .collectList()
                .flatMap(capabilityIds ->

                        bootcampPersistencePort.deleteBootcamp(bootcampId)
                                .then(handleCapabilitiesAfterDelete(capabilityIds))
                );
    }

    @Override
    public Mono<Bootcamp> getBootcampById(UUID bootcampId) {
        if (bootcampId == null) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_ID_REQUIRED));
        }

        return bootcampPersistencePort.findById(bootcampId)
                .switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_NOT_FOUND)));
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

    private Bootcamp toBootcamp(RegisterBootcampCommand command) {
        return new Bootcamp(
                null,
                normalize(command.name()),
                normalize(command.description()),
                command.launchDate(),
                command.duration(),
                command.capabilityIds()
        );
    }


    private String normalize(String value) {
        return value == null ? null : value.trim();
    }


    private Mono<Void> handleCapabilitiesAfterDelete(List<UUID> capabilityIds) {

        return Flux.fromIterable(capabilityIds)
                .flatMap(capabilityId ->
                        bootcampCapabilityRelationPort.countBootcampsByCapabilityId(capabilityId)
                                .filter(count -> count == CAPABILITY_NONE)
                                .flatMap(count -> capabilityGatewayPort.deleteCapability(capabilityId))
                )
                .then();
    }
}
