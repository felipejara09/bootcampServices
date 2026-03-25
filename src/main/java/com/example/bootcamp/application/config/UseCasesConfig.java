package com.example.bootcamp.application.config;

import com.example.bootcamp.domain.api.BootcampServicePort;
import com.example.bootcamp.domain.spi.BootcampCapabilityRelationPort;
import com.example.bootcamp.domain.spi.BootcampPersistencePort;
import com.example.bootcamp.domain.spi.BootcampQueryPort;
import com.example.bootcamp.domain.spi.CapabilityGatewayPort;
import com.example.bootcamp.domain.usecase.BootcampUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCasesConfig {

        @Bean
        public BootcampServicePort bootcampServicePort(
                BootcampPersistencePort bootcampPersistencePort,
                BootcampQueryPort bootcampQueryPort,
                BootcampCapabilityRelationPort bootcampCapabilityRelationPort,
                CapabilityGatewayPort capabilityGatewayPort
        ) {
                return new BootcampUseCase(
                        bootcampPersistencePort,
                        bootcampQueryPort,
                        bootcampCapabilityRelationPort,
                        capabilityGatewayPort
                );
        }
}
