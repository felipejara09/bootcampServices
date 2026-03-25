package com.example.bootcamp.domain.usecase;

import com.example.bootcamp.domain.enums.TechnicalMessage;
import com.example.bootcamp.domain.exceptions.BusinessException;
import com.example.bootcamp.domain.model.Bootcamp;
import com.example.bootcamp.domain.spi.BootcampPersistencePort;
import com.example.bootcamp.domain.spi.CapabilityGatewayPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BootcampUseCaseTest {

    @Mock
    private BootcampPersistencePort bootcampPersistencePort;

    @Mock
    private CapabilityGatewayPort capabilityGatewayPort;

    private BootcampUseCase bootcampUseCase;

    @BeforeEach
    void setUp() {
        bootcampUseCase = new BootcampUseCase(
                bootcampPersistencePort,
                capabilityGatewayPort
        );
    }

    @Test
    void shouldRegisterBootcampSuccessfully() {
        UUID capabilityId1 = UUID.randomUUID();
        UUID capabilityId2 = UUID.randomUUID();
        UUID bootcampId = UUID.randomUUID();

        List<UUID> capabilityIds = List.of(capabilityId1, capabilityId2);

        Bootcamp savedBootcamp = new Bootcamp(
                bootcampId,
                "Bootcamp Java",
                "Bootcamp de arquitectura hexagonal",
                LocalDate.of(2025, 9, 1),
                12,
                capabilityIds
        );

        when(bootcampPersistencePort.existsByName("Bootcamp Java"))
                .thenReturn(Mono.just(false));
        when(capabilityGatewayPort.findExistingCapabilityIds(capabilityIds))
                .thenReturn(Flux.fromIterable(capabilityIds));
        when(bootcampPersistencePort.save(any(Bootcamp.class)))
                .thenReturn(Mono.just(savedBootcamp));

        Mono<Bootcamp> result = bootcampUseCase.registerBootcamp(
                "Bootcamp Java",
                "Bootcamp de arquitectura hexagonal",
                LocalDate.of(2025, 9, 1),
                12,
                capabilityIds
        );

        StepVerifier.create(result)
                .assertNext(bootcamp -> {
                    assertEquals(bootcampId, bootcamp.id());
                    assertEquals("Bootcamp Java", bootcamp.name());
                    assertEquals("Bootcamp de arquitectura hexagonal", bootcamp.description());
                    assertEquals(LocalDate.of(2025, 9, 1), bootcamp.launchDate());
                    assertEquals(12, bootcamp.duration());
                    assertEquals(capabilityIds, bootcamp.capabilityIds());
                })
                .verifyComplete();

        verify(bootcampPersistencePort).existsByName("Bootcamp Java");
        verify(capabilityGatewayPort).findExistingCapabilityIds(capabilityIds);
        verify(bootcampPersistencePort).save(any(Bootcamp.class));
    }

    @Test
    void shouldTrimNameAndDescriptionBeforeSaving() {
        UUID capabilityId = UUID.randomUUID();
        List<UUID> capabilityIds = List.of(capabilityId);

        when(bootcampPersistencePort.existsByName("Bootcamp Java"))
                .thenReturn(Mono.just(false));
        when(capabilityGatewayPort.findExistingCapabilityIds(capabilityIds))
                .thenReturn(Flux.fromIterable(capabilityIds));
        when(bootcampPersistencePort.save(any(Bootcamp.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        Mono<Bootcamp> result = bootcampUseCase.registerBootcamp(
                "   Bootcamp Java   ",
                "   Descripción del bootcamp   ",
                LocalDate.of(2025, 9, 1),
                10,
                capabilityIds
        );

        StepVerifier.create(result)
                .assertNext(bootcamp -> {
                    assertEquals("Bootcamp Java", bootcamp.name());
                    assertEquals("Descripción del bootcamp", bootcamp.description());
                })
                .verifyComplete();

        ArgumentCaptor<Bootcamp> captor = ArgumentCaptor.forClass(Bootcamp.class);
        verify(bootcampPersistencePort).save(captor.capture());

        Bootcamp captured = captor.getValue();
        assertEquals("Bootcamp Java", captured.name());
        assertEquals("Descripción del bootcamp", captured.description());
    }

    @Test
    void shouldReturnErrorWhenBootcampAlreadyExists() {
        UUID capabilityId = UUID.randomUUID();
        List<UUID> capabilityIds = List.of(capabilityId);

        when(bootcampPersistencePort.existsByName("Bootcamp Java"))
                .thenReturn(Mono.just(true));

        Mono<Bootcamp> result = bootcampUseCase.registerBootcamp(
                "Bootcamp Java",
                "Descripción válida",
                LocalDate.of(2025, 9, 1),
                8,
                capabilityIds
        );

        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertInstanceOf(BusinessException.class, error);
                    BusinessException ex = (BusinessException) error;
                    assertEquals(TechnicalMessage.BOOTCAMP_ALREADY_EXISTS, ex.getTechnicalMessage());
                })
                .verify();

        verify(bootcampPersistencePort).existsByName("Bootcamp Java");
        verify(capabilityGatewayPort, never()).findExistingCapabilityIds(any());
        verify(bootcampPersistencePort, never()).save(any());
    }

    @Test
    void shouldReturnErrorWhenAnyCapabilityDoesNotExist() {
        UUID capabilityId1 = UUID.randomUUID();
        UUID capabilityId2 = UUID.randomUUID();
        List<UUID> capabilityIds = List.of(capabilityId1, capabilityId2);

        when(bootcampPersistencePort.existsByName("Bootcamp Java"))
                .thenReturn(Mono.just(false));
        when(capabilityGatewayPort.findExistingCapabilityIds(capabilityIds))
                .thenReturn(Flux.just(capabilityId1));

        Mono<Bootcamp> result = bootcampUseCase.registerBootcamp(
                "Bootcamp Java",
                "Descripción válida",
                LocalDate.of(2025, 9, 1),
                8,
                capabilityIds
        );

        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertInstanceOf(BusinessException.class, error);
                    BusinessException ex = (BusinessException) error;
                    assertEquals(TechnicalMessage.BOOTCAMP_CAPABILITY_NOT_FOUND, ex.getTechnicalMessage());
                })
                .verify();

        verify(bootcampPersistencePort).existsByName("Bootcamp Java");
        verify(capabilityGatewayPort).findExistingCapabilityIds(capabilityIds);
        verify(bootcampPersistencePort, never()).save(any());
    }

    @Test
    void shouldReturnErrorWhenNameIsNull() {
        Mono<Bootcamp> result = bootcampUseCase.registerBootcamp(
                null,
                "Descripción válida",
                LocalDate.of(2025, 9, 1),
                8,
                List.of(UUID.randomUUID())
        );

        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertInstanceOf(BusinessException.class, error);
                    BusinessException ex = (BusinessException) error;
                    assertEquals(TechnicalMessage.BOOTCAMP_NAME_REQUIRED, ex.getTechnicalMessage());
                })
                .verify();

        verifyNoInteractions(bootcampPersistencePort, capabilityGatewayPort);
    }

    @Test
    void shouldReturnErrorWhenNameIsBlank() {
        Mono<Bootcamp> result = bootcampUseCase.registerBootcamp(
                "   ",
                "Descripción válida",
                LocalDate.of(2025, 9, 1),
                8,
                List.of(UUID.randomUUID())
        );

        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertInstanceOf(BusinessException.class, error);
                    BusinessException ex = (BusinessException) error;
                    assertEquals(TechnicalMessage.BOOTCAMP_NAME_REQUIRED, ex.getTechnicalMessage());
                })
                .verify();

        verifyNoInteractions(bootcampPersistencePort, capabilityGatewayPort);
    }

    @Test
    void shouldReturnErrorWhenDescriptionIsNull() {
        Mono<Bootcamp> result = bootcampUseCase.registerBootcamp(
                "Bootcamp Java",
                null,
                LocalDate.of(2025, 9, 1),
                8,
                List.of(UUID.randomUUID())
        );

        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertInstanceOf(BusinessException.class, error);
                    BusinessException ex = (BusinessException) error;
                    assertEquals(TechnicalMessage.BOOTCAMP_DESCRIPTION_REQUIRED, ex.getTechnicalMessage());
                })
                .verify();

        verifyNoInteractions(bootcampPersistencePort, capabilityGatewayPort);
    }

    @Test
    void shouldReturnErrorWhenLaunchDateIsNull() {
        Mono<Bootcamp> result = bootcampUseCase.registerBootcamp(
                "Bootcamp Java",
                "Descripción válida",
                null,
                8,
                List.of(UUID.randomUUID())
        );

        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertInstanceOf(BusinessException.class, error);
                    BusinessException ex = (BusinessException) error;
                    assertEquals(TechnicalMessage.BOOTCAMP_LAUNCH_DATE_REQUIRED, ex.getTechnicalMessage());
                })
                .verify();

        verifyNoInteractions(bootcampPersistencePort, capabilityGatewayPort);
    }

    @Test
    void shouldReturnErrorWhenDurationIsNull() {
        Mono<Bootcamp> result = bootcampUseCase.registerBootcamp(
                "Bootcamp Java",
                "Descripción válida",
                LocalDate.of(2025, 9, 1),
                null,
                List.of(UUID.randomUUID())
        );

        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertInstanceOf(BusinessException.class, error);
                    BusinessException ex = (BusinessException) error;
                    assertEquals(TechnicalMessage.BOOTCAMP_DURATION_REQUIRED, ex.getTechnicalMessage());
                })
                .verify();

        verifyNoInteractions(bootcampPersistencePort, capabilityGatewayPort);
    }

    @Test
    void shouldReturnErrorWhenDurationIsLessThanOne() {
        Mono<Bootcamp> result = bootcampUseCase.registerBootcamp(
                "Bootcamp Java",
                "Descripción válida",
                LocalDate.of(2025, 9, 1),
                0,
                List.of(UUID.randomUUID())
        );

        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertInstanceOf(BusinessException.class, error);
                    BusinessException ex = (BusinessException) error;
                    assertEquals(TechnicalMessage.BOOTCAMP_DURATION_REQUIRED, ex.getTechnicalMessage());
                })
                .verify();

        verifyNoInteractions(bootcampPersistencePort, capabilityGatewayPort);
    }

    @Test
    void shouldReturnErrorWhenCapabilityIdsIsNull() {
        Mono<Bootcamp> result = bootcampUseCase.registerBootcamp(
                "Bootcamp Java",
                "Descripción válida",
                LocalDate.of(2025, 9, 1),
                8,
                null
        );

        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertInstanceOf(BusinessException.class, error);
                    BusinessException ex = (BusinessException) error;
                    assertEquals(TechnicalMessage.BOOTCAMP_MIN_CAPABILITIES, ex.getTechnicalMessage());
                })
                .verify();

        verifyNoInteractions(bootcampPersistencePort, capabilityGatewayPort);
    }

    @Test
    void shouldReturnErrorWhenCapabilityIdsIsEmpty() {
        Mono<Bootcamp> result = bootcampUseCase.registerBootcamp(
                "Bootcamp Java",
                "Descripción válida",
                LocalDate.of(2025, 9, 1),
                8,
                List.of()
        );

        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertInstanceOf(BusinessException.class, error);
                    BusinessException ex = (BusinessException) error;
                    assertEquals(TechnicalMessage.BOOTCAMP_MIN_CAPABILITIES, ex.getTechnicalMessage());
                })
                .verify();

        verifyNoInteractions(bootcampPersistencePort, capabilityGatewayPort);
    }

    @Test
    void shouldReturnErrorWhenThereAreMoreThanFourCapabilities() {
        List<UUID> capabilityIds = List.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID()
        );

        Mono<Bootcamp> result = bootcampUseCase.registerBootcamp(
                "Bootcamp Java",
                "Descripción válida",
                LocalDate.of(2025, 9, 1),
                8,
                capabilityIds
        );

        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertInstanceOf(BusinessException.class, error);
                    BusinessException ex = (BusinessException) error;
                    assertEquals(TechnicalMessage.BOOTCAMP_MAX_CAPABILITIES, ex.getTechnicalMessage());
                })
                .verify();

        verifyNoInteractions(bootcampPersistencePort, capabilityGatewayPort);
    }

    @Test
    void shouldReturnErrorWhenThereAreDuplicatedCapabilities() {
        UUID capabilityId = UUID.randomUUID();
        List<UUID> capabilityIds = List.of(capabilityId, capabilityId);

        Mono<Bootcamp> result = bootcampUseCase.registerBootcamp(
                "Bootcamp Java",
                "Descripción válida",
                LocalDate.of(2025, 9, 1),
                8,
                capabilityIds
        );

        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertInstanceOf(BusinessException.class, error);
                    BusinessException ex = (BusinessException) error;
                    assertEquals(TechnicalMessage.BOOTCAMP_DUPLICATED_CAPABILITIES, ex.getTechnicalMessage());
                })
                .verify();

        verifyNoInteractions(bootcampPersistencePort, capabilityGatewayPort);
    }
}
