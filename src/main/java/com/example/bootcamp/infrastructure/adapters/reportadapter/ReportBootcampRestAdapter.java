package com.example.bootcamp.infrastructure.adapters.reportadapter;

import com.example.bootcamp.domain.model.Bootcamp;
import com.example.bootcamp.domain.model.CapabilitySummary;
import com.example.bootcamp.domain.model.TechnologySummary;
import com.example.bootcamp.domain.spi.BootcampReportPublisherPort;
import com.example.bootcamp.domain.spi.CapabilityGatewayPort;
import com.example.bootcamp.infrastructure.adapters.reportadapter.dto.CapabilityReportDTO;
import com.example.bootcamp.infrastructure.adapters.reportadapter.dto.RegisterBootcampReportCommandDTO;
import com.example.bootcamp.infrastructure.adapters.reportadapter.dto.TechnologyReportDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
public class ReportBootcampRestAdapter implements BootcampReportPublisherPort {

    private final CapabilityGatewayPort capabilityGatewayPort;
    private final WebClient reportWebClient;

    @Override
    public void publishBootcampRegistered(Bootcamp bootcamp) {
        capabilityGatewayPort.findCapabilitiesByIds(bootcamp.capabilityIds())
                .collectList()
                .map(capabilities -> buildCommand(bootcamp, capabilities))
                .flatMap(command -> reportWebClient.post()
                        .uri("/api/v1/internal/reports/bootcamps")
                        .bodyValue(command)
                        .retrieve()
                        .bodyToMono(Void.class)
                )
                .doOnError(error -> log.error("Could not publish bootcamp report for bootcamp {}", bootcamp.id(), error))
                .onErrorResume(error -> Mono.empty())
                .subscribe();
    }

    private RegisterBootcampReportCommandDTO buildCommand(Bootcamp bootcamp, List<CapabilitySummary> capabilities) {
        int technologyCount = (int) capabilities.stream()
                .flatMap(capability -> capability.technologies().stream())
                .map(TechnologySummary::id)
                .distinct()
                .count();

        return new RegisterBootcampReportCommandDTO(
                bootcamp.id(),
                bootcamp.name(),
                bootcamp.description(),
                bootcamp.launchDate(),
                bootcamp.duration(),
                bootcamp.capabilityIds().size(),
                technologyCount,
                0,
                capabilities.stream().map(this::toDto).toList()
        );
    }

    private CapabilityReportDTO toDto(CapabilitySummary capabilitySummary) {
        return new CapabilityReportDTO(
                capabilitySummary.id(),
                capabilitySummary.name(),
                capabilitySummary.technologies().stream()
                        .map(technology -> new TechnologyReportDTO(technology.id(), technology.name()))
                        .collect(Collectors.toList())
        );
    }
}
