package com.example.resilient_api.domain.usecase;

import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.domain.spi.BootcampReportPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BootcampEnrollmentUseCaseTest {

    private static final Long BOOTCAMP_ID = 10L;
    private static final String ENROLLED_NAME = "Ana Perez";
    private static final String ENROLLED_EMAIL = "ana@test.com";

    @Mock
    private BootcampReportPersistencePort bootcampReportPersistencePort;

    private BootcampEnrollmentUseCase bootcampEnrollmentUseCase;

    @BeforeEach
    void setUp() {
        bootcampEnrollmentUseCase = new BootcampEnrollmentUseCase(bootcampReportPersistencePort);
    }

    @Test
    void debeDelegarElRegistroDeInscripcionAlPuertoDePersistencia() {
        // Given
        BootcampReport.BootcampEnrollment enrollment = new BootcampReport.BootcampEnrollment(
                BOOTCAMP_ID,
                ENROLLED_NAME,
                ENROLLED_EMAIL
        );
        BootcampReport expectedReport = new BootcampReport(
                BOOTCAMP_ID,
                "Java Bootcamp",
                "Programacion reactiva",
                null,
                null,
                null,
                null,
                null,
                null,
                1,
                null
        );

        when(bootcampReportPersistencePort.updateEnrollment(enrollment)).thenReturn(Mono.just(expectedReport));

        // When
        Mono<BootcampReport> result = bootcampEnrollmentUseCase.registerEnrollment(enrollment);

        // Then
        StepVerifier.create(result)
                .assertNext(report -> assertEquals(expectedReport, report))
                .verifyComplete();

        verify(bootcampReportPersistencePort).updateEnrollment(enrollment);
    }

    @Test
    void debePropagarElErrorCuandoElPuertoDePersistenciaFalla() {
        // Given
        BootcampReport.BootcampEnrollment enrollment = new BootcampReport.BootcampEnrollment(
                BOOTCAMP_ID,
                ENROLLED_NAME,
                ENROLLED_EMAIL
        );
        RuntimeException expectedError = new RuntimeException("boom");

        when(bootcampReportPersistencePort.updateEnrollment(enrollment)).thenReturn(Mono.error(expectedError));

        // When
        Mono<BootcampReport> result = bootcampEnrollmentUseCase.registerEnrollment(enrollment);

        // Then
        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertEquals(RuntimeException.class, error.getClass());
                    assertEquals("boom", error.getMessage());
                })
                .verify();

        verify(bootcampReportPersistencePort).updateEnrollment(enrollment);
    }
}