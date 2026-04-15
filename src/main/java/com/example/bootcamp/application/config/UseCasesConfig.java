package com.example.bootcamp.application.config;

import com.example.bootcamp.domain.api.BootcampServicePort;
import com.example.bootcamp.domain.spi.*;
import com.example.bootcamp.domain.usecase.BootcampUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCasesConfig {

        @Bean
        public BootcampServicePort bootcampServicePort(
                BootcampPersistencePort bootcampPersistencePort,
                BootcampQueryPort bootcampQueryPort,
                BootcampCapabilityRelationPort bootcampCapabilityRelationPort,
                CapabilityGatewayPort capabilityGatewayPort,
                BootcampReportPublisherPort bootcampReportPublisherPort
        ) {
                return new BootcampUseCase(
                        bootcampPersistencePort,
                        bootcampQueryPort,
                        bootcampCapabilityRelationPort,
                        capabilityGatewayPort,
                        bootcampReportPublisherPort
                );
        }
}
