package com.example.resilient_api.infrastructure.adapters.reportesbootcamp;

import com.example.resilient_api.domain.enums.TechnicalMessage;
import com.example.resilient_api.domain.exceptions.BusinessException;
import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.infrastructure.adapters.reportesbootcamp.entity.BootcampReportDocument;
import com.example.resilient_api.infrastructure.adapters.reportesbootcamp.mapper.BootcampReportMapper;
import com.example.resilient_api.infrastructure.adapters.reportesbootcamp.repository.BootcampReportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BootcampReportPersistenceAdapterTest {

    private static final Long BOOTCAMP_ID = 10L;
    private static final String BOOTCAMP_NAME = "Java Bootcamp";
    private static final String BOOTCAMP_DESCRIPTION = "Programacion reactiva";
    private static final LocalDate BOOTCAMP_RELEASE_DATE = LocalDate.of(2026, Month.JULY, 31);
    private static final Integer BOOTCAMP_DURATION = 12;
    private static final Instant CREATED_AT = Instant.parse("2026-07-31T10:15:30Z");
    private static final String FIRST_ENROLLED_NAME = "Juan Gomez";
    private static final String FIRST_ENROLLED_EMAIL = "juan@test.com";
    private static final String SECOND_ENROLLED_NAME = "Ana Perez";
    private static final String SECOND_ENROLLED_EMAIL = "ana@test.com";

    @Mock
    private BootcampReportRepository bootcampReportRepository;

    @Mock
    private BootcampReportMapper bootcampReportMapper;

    private BootcampReportPersistenceAdapter bootcampReportPersistenceAdapter;

    @BeforeEach
    void setUp() {
        bootcampReportPersistenceAdapter = new BootcampReportPersistenceAdapter(bootcampReportRepository, bootcampReportMapper);
    }

    @Test
    void debeGuardarBootcampCuandoSeLlamaAlMetodoSave() {
        // Given
        BootcampReport input = buildBootcampReport();
        BootcampReportDocument mappedDocument = buildBootcampReportDocument();
        BootcampReportDocument savedDocument = buildBootcampReportDocument();
        BootcampReport expectedModel = buildBootcampReport();

        when(bootcampReportMapper.toDocument(input)).thenReturn(mappedDocument);
        when(bootcampReportRepository.save(mappedDocument)).thenReturn(Mono.just(savedDocument));
        when(bootcampReportMapper.toModel(savedDocument)).thenReturn(expectedModel);

        // When
        Mono<BootcampReport> result = bootcampReportPersistenceAdapter.save(input);

        // Then
        StepVerifier.create(result)
                .expectNext(expectedModel)
                .verifyComplete();

        verify(bootcampReportMapper).toDocument(input);
        verify(bootcampReportRepository).save(mappedDocument);
        verify(bootcampReportMapper).toModel(savedDocument);
    }

    @Test
    void debeActualizarInscripcionYRecalcularCantidadCuandoExisteElBootcamp() {
        // Given
        BootcampReport.BootcampEnrollment newEnrollment = new BootcampReport.BootcampEnrollment(
                BOOTCAMP_ID,
                SECOND_ENROLLED_NAME,
                SECOND_ENROLLED_EMAIL
        );

        BootcampReportDocument existingDocument = buildBootcampReportDocument();
        existingDocument.setPersonasInscritas(List.of(
                BootcampReportDocument.PersonaInscrita.builder()
                        .bootcampId(BOOTCAMP_ID)
                        .nombre(FIRST_ENROLLED_NAME)
                        .correo(FIRST_ENROLLED_EMAIL)
                        .build()
        ));
        existingDocument.setCantidadPersonasInscritas(1);

        BootcampReportDocument savedDocument = buildBootcampReportDocument();
        savedDocument.setPersonasInscritas(List.of(
                BootcampReportDocument.PersonaInscrita.builder()
                        .bootcampId(BOOTCAMP_ID)
                        .nombre(FIRST_ENROLLED_NAME)
                        .correo(FIRST_ENROLLED_EMAIL)
                        .build(),
                BootcampReportDocument.PersonaInscrita.builder()
                        .bootcampId(BOOTCAMP_ID)
                        .nombre(SECOND_ENROLLED_NAME)
                        .correo(SECOND_ENROLLED_EMAIL)
                        .build()
        ));
        savedDocument.setCantidadPersonasInscritas(2);

        BootcampReport expectedModel = buildBootcampReport();

        when(bootcampReportRepository.findByBootcampId(BOOTCAMP_ID)).thenReturn(Mono.just(existingDocument));
        when(bootcampReportRepository.save(existingDocument)).thenReturn(Mono.just(savedDocument));
        when(bootcampReportMapper.toModel(savedDocument)).thenReturn(expectedModel);

        // When
        Mono<BootcampReport> result = bootcampReportPersistenceAdapter.updateEnrollment(newEnrollment);

        // Then
        StepVerifier.create(result)
                .expectNext(expectedModel)
                .verifyComplete();

        ArgumentCaptor<BootcampReportDocument> documentCaptor = ArgumentCaptor.forClass(BootcampReportDocument.class);
        verify(bootcampReportRepository).save(documentCaptor.capture());
        assertEquals(2, documentCaptor.getValue().getCantidadPersonasInscritas());
        assertEquals(2, documentCaptor.getValue().getPersonasInscritas().size());
        assertEquals(SECOND_ENROLLED_NAME, documentCaptor.getValue().getPersonasInscritas().get(1).getNombre());
        assertEquals(SECOND_ENROLLED_EMAIL, documentCaptor.getValue().getPersonasInscritas().get(1).getCorreo());
        verify(bootcampReportMapper).toModel(savedDocument);
    }

    @Test
    void debeLanzarExcepcionCuandoElBootcampNoExisteEnLaActualizacionDeInscripcion() {
        // Given
        BootcampReport.BootcampEnrollment enrollment = new BootcampReport.BootcampEnrollment(
                BOOTCAMP_ID,
                SECOND_ENROLLED_NAME,
                SECOND_ENROLLED_EMAIL
        );

        when(bootcampReportRepository.findByBootcampId(BOOTCAMP_ID)).thenReturn(Mono.empty());

        // When
        Mono<BootcampReport> result = bootcampReportPersistenceAdapter.updateEnrollment(enrollment);

        // Then
        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertEquals(BusinessException.class, error.getClass());
                    assertEquals(TechnicalMessage.BOOTCAMP_REPORT_NOT_FOUND, ((BusinessException) error).getTechnicalMessage());
                })
                .verify();

        verify(bootcampReportRepository).findByBootcampId(BOOTCAMP_ID);
        verifyNoInteractions(bootcampReportMapper);
    }

    @Test
    void debeRetornarElBootcampConMasPersonasCuandoExisteEnElRepositorio() {
        // Given
        BootcampReportDocument document = buildBootcampReportDocument();
        document.setCantidadPersonasInscritas(25);

        BootcampReport expectedModel = buildBootcampReport();

        when(bootcampReportRepository.findFirstByOrderByCantidadPersonasInscritasDesc()).thenReturn(Mono.just(document));
        when(bootcampReportMapper.toModel(document)).thenReturn(expectedModel);

        // When
        Mono<BootcampReport> result = bootcampReportPersistenceAdapter.findBootcampWithMostPeople();

        // Then
        StepVerifier.create(result)
                .expectNext(expectedModel)
                .verifyComplete();

        verify(bootcampReportRepository).findFirstByOrderByCantidadPersonasInscritasDesc();
        verify(bootcampReportMapper).toModel(document);
    }

    @Test
    void debeLanzarExcepcionCuandoNoExisteNingunBootcampParaLaConsultaTop() {
        // Given
        when(bootcampReportRepository.findFirstByOrderByCantidadPersonasInscritasDesc()).thenReturn(Mono.empty());

        // When
        Mono<BootcampReport> result = bootcampReportPersistenceAdapter.findBootcampWithMostPeople();

        // Then
        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertEquals(BusinessException.class, error.getClass());
                    assertEquals(TechnicalMessage.BOOTCAMP_REPORT_NOT_FOUND, ((BusinessException) error).getTechnicalMessage());
                })
                .verify();

        verify(bootcampReportRepository).findFirstByOrderByCantidadPersonasInscritasDesc();
        verifyNoInteractions(bootcampReportMapper);
    }

    private BootcampReport buildBootcampReport() {
        return new BootcampReport(
                BOOTCAMP_ID,
                BOOTCAMP_NAME,
                BOOTCAMP_DESCRIPTION,
                BOOTCAMP_RELEASE_DATE,
                BOOTCAMP_DURATION,
                List.of(
                        new BootcampReport.Capability(1L, "Java", "Core language", 2, List.of(
                                new BootcampReport.Technology(11L, "Collections"),
                                new BootcampReport.Technology(12L, "Streams")
                        ))
                ),
                List.of(
                        new BootcampReport.BootcampEnrollment(BOOTCAMP_ID, FIRST_ENROLLED_NAME, FIRST_ENROLLED_EMAIL)
                ),
                1,
                2,
                1,
                CREATED_AT
        );
    }

    private BootcampReportDocument buildBootcampReportDocument() {
        return BootcampReportDocument.builder()
                .id("10")
                .bootcampId(BOOTCAMP_ID)
                .name(BOOTCAMP_NAME)
                .description(BOOTCAMP_DESCRIPTION)
                .releaseDate(BOOTCAMP_RELEASE_DATE)
                .duration(BOOTCAMP_DURATION)
                .capabilities(List.of(
                        BootcampReportDocument.Capability.builder()
                                .id(1L)
                                .nombre("Java")
                                .descripcion("Core language")
                                .cantidadTecnologias(2)
                                .tecnologias(List.of(
                                        BootcampReportDocument.Technology.builder().id(11L).name("Collections").build(),
                                        BootcampReportDocument.Technology.builder().id(12L).name("Streams").build()
                                ))
                                .build()
                ))
                .personasInscritas(List.of(
                        BootcampReportDocument.PersonaInscrita.builder()
                                .bootcampId(BOOTCAMP_ID)
                                .nombre(FIRST_ENROLLED_NAME)
                                .correo(FIRST_ENROLLED_EMAIL)
                                .build()
                ))
                .cantidadCapacidades(1)
                .cantidadTecnologias(2)
                .cantidadPersonasInscritas(1)
                .createdAt(CREATED_AT)
                .build();
    }
}