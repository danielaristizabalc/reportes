package com.example.resilient_api.infrastructure.adapters.reportesbootcamp.mapper;

import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.infrastructure.adapters.reportesbootcamp.entity.BootcampReportDocument;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BootcampReportMapperTest {

    private static final Long BOOTCAMP_ID = 10L;
    private static final String BOOTCAMP_NAME = "Java Bootcamp";
    private static final String BOOTCAMP_DESCRIPTION = "Programacion reactiva";
    private static final LocalDate BOOTCAMP_RELEASE_DATE = LocalDate.of(2026, Month.JULY, 31);
    private static final Integer BOOTCAMP_DURATION = 12;
    private static final Instant CREATED_AT = Instant.parse("2026-07-31T10:15:30Z");

    private final BootcampReportMapper bootcampReportMapper = new BootcampReportMapper();

    @Test
    void debeRetornarNullCuandoElModeloEsNulo() {
        // Given
        BootcampReport bootcampReport = null;

        // When
        BootcampReportDocument result = bootcampReportMapper.toDocument(bootcampReport);

        // Then
        assertNull(result);
    }

    @Test
    void debeRetornarNullCuandoElDocumentoEsNulo() {
        // Given
        BootcampReportDocument bootcampReportDocument = null;

        // When
        BootcampReport result = bootcampReportMapper.toModel(bootcampReportDocument);

        // Then
        assertNull(result);
    }

    @Test
    void debeMapearElModeloCompletoAlDocumento() {
        // Given
        BootcampReport bootcampReport = buildBootcampReport();

        // When
        BootcampReportDocument result = bootcampReportMapper.toDocument(bootcampReport);

        // Then
        assertEquals("10", result.getId());
        assertEquals(BOOTCAMP_ID, result.getBootcampId());
        assertEquals(BOOTCAMP_NAME, result.getName());
        assertEquals(BOOTCAMP_DESCRIPTION, result.getDescription());
        assertEquals(BOOTCAMP_RELEASE_DATE, result.getReleaseDate());
        assertEquals(BOOTCAMP_DURATION, result.getDuration());
        assertEquals(2, result.getCapabilities().size());
        assertEquals(2, result.getPersonasInscritas().size());
        assertEquals(2, result.getCantidadCapacidades());
        assertEquals(3, result.getCantidadTecnologias());
        assertEquals(2, result.getCantidadPersonasInscritas());
        assertEquals(CREATED_AT, result.getCreatedAt());

        BootcampReportDocument.Capability firstCapability = result.getCapabilities().get(0);
        assertEquals(1L, firstCapability.getId());
        assertEquals("Java", firstCapability.getNombre());
        assertEquals("Core language", firstCapability.getDescripcion());
        assertEquals(2, firstCapability.getCantidadTecnologias());
        assertEquals(2, firstCapability.getTecnologias().size());
        assertEquals(11L, firstCapability.getTecnologias().get(0).getId());
        assertEquals("Collections", firstCapability.getTecnologias().get(0).getName());
        assertEquals(12L, firstCapability.getTecnologias().get(1).getId());
        assertEquals("Streams", firstCapability.getTecnologias().get(1).getName());

        BootcampReportDocument.PersonaInscrita firstEnrollment = result.getPersonasInscritas().get(0);
        assertEquals(BOOTCAMP_ID, firstEnrollment.getBootcampId());
        assertEquals("Juan Gomez", firstEnrollment.getNombre());
        assertEquals("juan@test.com", firstEnrollment.getCorreo());
    }

    @Test
    void debeMapearElDocumentoCompletoAlModelo() {
        // Given
        BootcampReportDocument bootcampReportDocument = buildBootcampReportDocument();

        // When
        BootcampReport result = bootcampReportMapper.toModel(bootcampReportDocument);

        // Then
        assertEquals(BOOTCAMP_ID, result.id());
        assertEquals(BOOTCAMP_NAME, result.name());
        assertEquals(BOOTCAMP_DESCRIPTION, result.description());
        assertEquals(BOOTCAMP_RELEASE_DATE, result.releaseDate());
        assertEquals(BOOTCAMP_DURATION, result.duration());
        assertEquals(2, result.capabilities().size());
        assertEquals(2, result.personasInscritas().size());
        assertEquals(2, result.cantidadCapacidades());
        assertEquals(3, result.cantidadTecnologias());
        assertEquals(2, result.cantidadPersonasInscritas());
        assertEquals(CREATED_AT, result.createdAt());

        BootcampReport.Capability firstCapability = result.capabilities().get(0);
        assertEquals(1L, firstCapability.id());
        assertEquals("Java", firstCapability.nombre());
        assertEquals("Core language", firstCapability.descripcion());
        assertEquals(2, firstCapability.cantidadTecnologias());
        assertEquals(2, firstCapability.tecnologias().size());
        assertEquals(11L, firstCapability.tecnologias().get(0).id());
        assertEquals("Collections", firstCapability.tecnologias().get(0).name());
        assertEquals(12L, firstCapability.tecnologias().get(1).id());
        assertEquals("Streams", firstCapability.tecnologias().get(1).name());

        BootcampReport.BootcampEnrollment firstEnrollment = result.personasInscritas().get(0);
        assertEquals(BOOTCAMP_ID, firstEnrollment.bootcampId());
        assertEquals("Juan Gomez", firstEnrollment.nombre());
        assertEquals("juan@test.com", firstEnrollment.correo());
    }

    @Test
    void debeMapearLasColeccionesComoVaciasCuandoElModeloNoTraeInscritos() {
        // Given
        BootcampReport bootcampReport = new BootcampReport(
                BOOTCAMP_ID,
                BOOTCAMP_NAME,
                BOOTCAMP_DESCRIPTION,
                BOOTCAMP_RELEASE_DATE,
                BOOTCAMP_DURATION,
                null,
                null,
                0,
                0,
                0,
                CREATED_AT
        );

        // When
        BootcampReportDocument result = bootcampReportMapper.toDocument(bootcampReport);

        // Then
        assertNull(result.getCapabilities());
        assertEquals(List.of(), result.getPersonasInscritas());
    }

    private BootcampReport buildBootcampReport() {
        return new BootcampReport(
                BOOTCAMP_ID,
                BOOTCAMP_NAME,
                BOOTCAMP_DESCRIPTION,
                BOOTCAMP_RELEASE_DATE,
                BOOTCAMP_DURATION,
                List.of(
                        new BootcampReport.Capability(
                                1L,
                                "Java",
                                "Core language",
                                2,
                                List.of(
                                        new BootcampReport.Technology(11L, "Collections"),
                                        new BootcampReport.Technology(12L, "Streams")
                                )
                        ),
                        new BootcampReport.Capability(
                                2L,
                                "Spring",
                                "Framework",
                                1,
                                List.of(
                                        new BootcampReport.Technology(21L, "WebFlux")
                                )
                        )
                ),
                List.of(
                        new BootcampReport.BootcampEnrollment(BOOTCAMP_ID, "Juan Gomez", "juan@test.com"),
                        new BootcampReport.BootcampEnrollment(BOOTCAMP_ID, "Ana Perez", "ana@test.com")
                ),
                2,
                3,
                2,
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
                                .build(),
                        BootcampReportDocument.Capability.builder()
                                .id(2L)
                                .nombre("Spring")
                                .descripcion("Framework")
                                .cantidadTecnologias(1)
                                .tecnologias(List.of(
                                        BootcampReportDocument.Technology.builder().id(21L).name("WebFlux").build()
                                ))
                                .build()
                ))
                .personasInscritas(List.of(
                        BootcampReportDocument.PersonaInscrita.builder()
                                .bootcampId(BOOTCAMP_ID)
                                .nombre("Juan Gomez")
                                .correo("juan@test.com")
                                .build(),
                        BootcampReportDocument.PersonaInscrita.builder()
                                .bootcampId(BOOTCAMP_ID)
                                .nombre("Ana Perez")
                                .correo("ana@test.com")
                                .build()
                ))
                .cantidadCapacidades(2)
                .cantidadTecnologias(3)
                .cantidadPersonasInscritas(2)
                .createdAt(CREATED_AT)
                .build();
    }
}