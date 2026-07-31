package com.example.resilient_api.application.config;

import com.example.resilient_api.domain.api.BootcampEnrollmentServicePort;
import com.example.resilient_api.domain.api.BootcampReportServicePort;
import com.example.resilient_api.domain.spi.AbilityServiceGateway;
import com.example.resilient_api.domain.spi.BootcampReportPersistencePort;
import com.example.resilient_api.domain.usecase.BootcampEnrollmentUseCase;
import com.example.resilient_api.domain.usecase.BootcampReportUseCase;
import com.example.resilient_api.infrastructure.adapters.reportesbootcamp.BootcampReportPersistenceAdapter;
import com.example.resilient_api.infrastructure.adapters.reportesbootcamp.mapper.BootcampReportMapper;
import com.example.resilient_api.infrastructure.adapters.reportesbootcamp.repository.BootcampReportRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@ExtendWith(MockitoExtension.class)
class UseCasesConfigTest {

    @Mock
    private BootcampReportRepository bootcampReportRepository;

    @Mock
    private BootcampReportMapper bootcampReportMapper;

    @Mock
    private AbilityServiceGateway abilityServiceGateway;

    @Mock
    private BootcampReportPersistencePort bootcampReportPersistencePort;

    @Test
    void debeCrearBootcampReportPersistencePortComoAdaptadorConLasDependenciasInyectadas() {
        // Given
        UseCasesConfig useCasesConfig = new UseCasesConfig();

        // When
        BootcampReportPersistencePort result = useCasesConfig.bootcampReportPersistencePort(bootcampReportRepository, bootcampReportMapper);

        // Then
        assertInstanceOf(BootcampReportPersistenceAdapter.class, result);
    }

    @Test
    void debeCrearBootcampReportServicePortComoUseCase() {
        // Given
        UseCasesConfig useCasesConfig = new UseCasesConfig();

        // When
        BootcampReportServicePort result = useCasesConfig.bootcampReportServicePort(bootcampReportPersistencePort, abilityServiceGateway);

        // Then
        assertInstanceOf(BootcampReportUseCase.class, result);
    }

    @Test
    void debeCrearBootcampEnrollmentServicePortComoUseCase() {
        // Given
        UseCasesConfig useCasesConfig = new UseCasesConfig();

        // When
        BootcampEnrollmentServicePort result = useCasesConfig.bootcampEnrollmentServicePort(bootcampReportPersistencePort);

        // Then
        assertInstanceOf(BootcampEnrollmentUseCase.class, result);
    }
}