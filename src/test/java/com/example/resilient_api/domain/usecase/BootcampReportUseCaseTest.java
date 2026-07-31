package com.example.resilient_api.domain.usecase;

import com.example.resilient_api.domain.enums.TechnicalMessage;
import com.example.resilient_api.domain.exceptions.BusinessException;
import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.domain.spi.AbilityServiceGateway;
import com.example.resilient_api.domain.spi.BootcampReportPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BootcampReportUseCaseTest {

        private static final String BOOTCAMP_NAME = "Java Bootcamp";
        private static final String BOOTCAMP_DESCRIPTION = "Programacion reactiva";
        private static final String CAPABILITY_JAVA = "Java";
        private static final String CAPABILITY_SPRING = "Spring";
        private static final LocalDate FIRST_BOOTCAMP_DATE = LocalDate.of(2026, Month.JULY, 31);
        private static final LocalDate TOP_BOOTCAMP_DATE = LocalDate.of(2026, Month.JANUARY, 10);

    @Mock
    private BootcampReportPersistencePort bootcampReportPersistencePort;

    @Mock
    private AbilityServiceGateway abilityServiceGateway;

    private BootcampReportUseCase bootcampReportUseCase;

    @BeforeEach
    void setUp() {
        bootcampReportUseCase = new BootcampReportUseCase(bootcampReportPersistencePort, abilityServiceGateway);
    }

    @Test
    void debeRegistrarBootcampEnriquecidoCuandoLasCapacidadesExisten() {
        // Given
        BootcampReport input = new BootcampReport(
                10L,
                BOOTCAMP_NAME,
                BOOTCAMP_DESCRIPTION,
                FIRST_BOOTCAMP_DATE,
                12,
                List.of(
                        new BootcampReport.Capability(1L, CAPABILITY_JAVA, null, null, null),
                        new BootcampReport.Capability(2L, CAPABILITY_SPRING, null, null, null)
                ),
                null,
                null,
                null,
                null,
                null
        );

        List<BootcampReport.Capability> capabilitiesFromGateway = List.of(
                new BootcampReport.Capability(1L, "Java", "Core language", 2, List.of(
                        new BootcampReport.Technology(11L, "Collections"),
                        new BootcampReport.Technology(12L, "Streams")
                )),
                new BootcampReport.Capability(2L, CAPABILITY_SPRING, "Framework", 1, List.of(
                        new BootcampReport.Technology(21L, "WebFlux")
                ))
        );

        when(abilityServiceGateway.findCapabilitiesByIds(List.of(1L, 2L))).thenReturn(Mono.just(capabilitiesFromGateway));
        when(bootcampReportPersistencePort.save(org.mockito.ArgumentMatchers.any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        // When
        Mono<BootcampReport> result = bootcampReportUseCase.registerBootcampReport(input);

        // Then
        StepVerifier.create(result)
                .assertNext(savedReport -> {
                    assertEquals(10L, savedReport.id());
                                        assertEquals(BOOTCAMP_NAME, savedReport.name());
                                        assertEquals(BOOTCAMP_DESCRIPTION, savedReport.description());
                                        assertEquals(FIRST_BOOTCAMP_DATE, savedReport.releaseDate());
                    assertEquals(12, savedReport.duration());
                    assertEquals(capabilitiesFromGateway, savedReport.capabilities());
                    assertEquals(List.of(), savedReport.personasInscritas());
                    assertEquals(2, savedReport.cantidadCapacidades());
                    assertEquals(3, savedReport.cantidadTecnologias());
                    assertEquals(0, savedReport.cantidadPersonasInscritas());
                    assertNotNull(savedReport.createdAt());
                })
                .verifyComplete();

        ArgumentCaptor<BootcampReport> reportCaptor = ArgumentCaptor.forClass(BootcampReport.class);
        verify(bootcampReportPersistencePort).save(reportCaptor.capture());
        assertEquals(capabilitiesFromGateway, reportCaptor.getValue().capabilities());
        assertEquals(List.of(), reportCaptor.getValue().personasInscritas());
        assertEquals(2, reportCaptor.getValue().cantidadCapacidades());
        assertEquals(3, reportCaptor.getValue().cantidadTecnologias());
        assertEquals(0, reportCaptor.getValue().cantidadPersonasInscritas());
        assertNotNull(reportCaptor.getValue().createdAt());
    }

    @Test
    void debeLanzarExcepcionCuandoElBootcampNoTieneCapacidades() {
        // Given
        BootcampReport input = new BootcampReport(
                10L,
                BOOTCAMP_NAME,
                BOOTCAMP_DESCRIPTION,
                FIRST_BOOTCAMP_DATE,
                12,
                List.of(),
                null,
                null,
                null,
                null,
                null
        );

        // When
        BusinessException exception = assertThrows(BusinessException.class, () -> bootcampReportUseCase.registerBootcampReport(input));

        // Then
        assertEquals(TechnicalMessage.INVALID_REQUEST, exception.getTechnicalMessage());
        verifyNoInteractions(abilityServiceGateway, bootcampReportPersistencePort);
    }

    @Test
    void debeRetornarErrorCuandoLaCapacidadDevueltaNoCoincideConLaSolicitada() {
        // Given
        BootcampReport input = new BootcampReport(
                10L,
                BOOTCAMP_NAME,
                BOOTCAMP_DESCRIPTION,
                FIRST_BOOTCAMP_DATE,
                12,
                List.of(
                        new BootcampReport.Capability(1L, CAPABILITY_JAVA, null, null, null),
                        new BootcampReport.Capability(2L, CAPABILITY_SPRING, null, null, null)
                ),
                null,
                null,
                null,
                null,
                null
        );

        when(abilityServiceGateway.findCapabilitiesByIds(List.of(1L, 2L))).thenReturn(Mono.just(List.of(
                new BootcampReport.Capability(1L, "Java", "Core language", 2, List.of())
        )));

        // When
        Mono<BootcampReport> result = bootcampReportUseCase.registerBootcampReport(input);

        // Then
        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertEquals(BusinessException.class, error.getClass());
                    assertEquals(TechnicalMessage.INVALID_REQUEST, ((BusinessException) error).getTechnicalMessage());
                })
                .verify();

        verify(abilityServiceGateway).findCapabilitiesByIds(anyList());
        verifyNoInteractions(bootcampReportPersistencePort);
    }

    @Test
    void debeDelegarLaConsultaDelBootcampConMasInscritosAlPuerto() {
        // Given
        BootcampReport expectedReport = new BootcampReport(
                99L,
                "Top Bootcamp",
                "Mas inscrito",
                TOP_BOOTCAMP_DATE,
                8,
                List.of(),
                List.of(),
                0,
                0,
                42,
                null
        );
        when(bootcampReportPersistencePort.findBootcampWithMostPeople()).thenReturn(Mono.just(expectedReport));

        // When
        Mono<BootcampReport> result = bootcampReportUseCase.findBootcampWithMostPeople();

        // Then
        StepVerifier.create(result)
                .expectNext(expectedReport)
                .verifyComplete();

        verify(bootcampReportPersistencePort).findBootcampWithMostPeople();
    }
}