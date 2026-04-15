package com.example.bootcamp.infrastructure.adapters.capabilityadapter;

import com.example.bootcamp.domain.enums.TechnicalMessage;
import com.example.bootcamp.domain.exceptions.TechnicalException;
import com.example.bootcamp.domain.model.CapabilitySummary;
import com.example.bootcamp.domain.model.TechnologySummary;
import com.example.bootcamp.domain.spi.CapabilityGatewayPort;
import com.example.bootcamp.infrastructure.adapters.capabilityadapter.dto.CapabilityResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@RequiredArgsConstructor
public class CapabilityRestAdapter implements CapabilityGatewayPort {

    private final WebClient capabilityWebClient;

    @Override
    public Flux<UUID> findExistingCapabilityIds(List<UUID> capabilityIds) {
        if (capabilityIds == null || capabilityIds.isEmpty()) {
            return Flux.empty();
        }

        String idsParam = capabilityIds.stream()
                .map(UUID::toString)
                .collect(Collectors.joining(","));

        return capabilityWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/v1/capabilities/by-ids")
                        .queryParam("ids", idsParam)
                        .build())
                .retrieve()
                .bodyToFlux(CapabilityResponseDTO.class)
                .map(CapabilityResponseDTO::getId)
                .onErrorMap(error -> new TechnicalException(error, TechnicalMessage.CAPABILITY_SERVICE_ERROR));
    }

    @Override
    public Flux<CapabilitySummary> findCapabilitiesByIds(List<UUID> capabilityIds) {
        if (capabilityIds == null || capabilityIds.isEmpty()) {
            return Flux.empty();
        }

        String idsParam = capabilityIds.stream()
                .map(UUID::toString)
                .collect(Collectors.joining(","));

        return capabilityWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/v1/capabilities/by-ids/details")
                        .queryParam("ids", idsParam)
                        .build())
                .retrieve()
                .bodyToFlux(CapabilityResponseDTO.class)
                .map(dto -> new CapabilitySummary(
                        dto.getId(),
                        dto.getName(),
                        dto.getTechnologies() == null
                                ? List.of()
                                : dto.getTechnologies().stream()
                                .map(tech -> new TechnologySummary(tech.getId(), tech.getName()))
                                .toList()
                ))
                .onErrorMap(error -> new TechnicalException(error, TechnicalMessage.CAPABILITY_SERVICE_ERROR));
    }

    @Override
    public Mono<Void> deleteCapability(UUID capabilityId) {
        return capabilityWebClient.delete()
                .uri("/api/v1/capabilities/{id}", capabilityId)
                .retrieve()
                .bodyToMono(Void.class)
                .onErrorMap(error ->
                        new TechnicalException(error, TechnicalMessage.CAPABILITY_SERVICE_ERROR));
    }
}
