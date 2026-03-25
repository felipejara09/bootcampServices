package com.example.bootcamp.application.config;

import com.example.bootcamp.domain.spi.BootcampCapabilityRelationPort;
import com.example.bootcamp.domain.spi.BootcampPersistencePort;
import com.example.bootcamp.domain.spi.BootcampQueryPort;
import com.example.bootcamp.domain.spi.CapabilityGatewayPort;
import com.example.bootcamp.infrastructure.adapters.capabilityadapter.CapabilityRestAdapter;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.BootcampCapabilityRelationAdapter;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.BootcampPersistenceAdapter;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.BootcampQueryAdapter;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.mapper.BootcampEntityMapper;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.repository.BootcampCapabilityRepository;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.repository.BootcampRepository;
import com.example.bootcamp.infrastructure.adapters.persistenceadapter.repository.BootcampSummaryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class AdaptersConfig {

    @Bean
    public BootcampPersistencePort bootcampPersistencePort(
            BootcampRepository bootcampRepository,
            BootcampCapabilityRepository bootcampCapabilityRepository,
            BootcampEntityMapper bootcampEntityMapper
    ) {
        return new BootcampPersistenceAdapter(
                bootcampRepository,
                bootcampCapabilityRepository,
                bootcampEntityMapper
        );
    }

    @Bean
    public BootcampQueryPort bootcampQueryPort(BootcampSummaryRepository bootcampSummaryRepository) {
        return new BootcampQueryAdapter(bootcampSummaryRepository);
    }

    @Bean
    public BootcampCapabilityRelationPort bootcampCapabilityRelationPort(
            BootcampCapabilityRepository bootcampCapabilityRepository
    ) {
        return new BootcampCapabilityRelationAdapter(bootcampCapabilityRepository);
    }

    @Bean
    public CapabilityGatewayPort capabilityGatewayPort(WebClient capabilityWebClient) {
        return new CapabilityRestAdapter(capabilityWebClient);
    }

    @Bean
    public WebClient capabilityWebClient(
            WebClient.Builder builder,
            @Value("${adapters.capability.base-url}") String baseUrl
    ) {
        return builder.baseUrl(baseUrl).build();
    }
}
