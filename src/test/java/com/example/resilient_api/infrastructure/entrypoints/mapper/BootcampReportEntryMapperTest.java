package com.example.resilient_api.infrastructure.entrypoints.mapper;

import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.infrastructure.entrypoints.dto.BootcampReportDTO;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BootcampReportEntryMapperTest {

    private static final Long BOOTCAMP_ID = 10L;
    private static final String BOOTCAMP_NAME = "Java Bootcamp";
    private static final String BOOTCAMP_DESCRIPTION = "Programacion reactiva";
    private static final LocalDate BOOTCAMP_RELEASE_DATE = LocalDate.of(2026, Month.JULY, 31);
    private static final Integer BOOTCAMP_DURATION = 12;

    private final BootcampReportEntryMapper bootcampReportEntryMapper = new BootcampReportEntryMapper();

    @Test
    void debeRetornarNullCuandoElDtoEsNulo() {
        // Given
        BootcampReportDTO dto = null;

        // When
        BootcampReport result = bootcampReportEntryMapper.toModel(dto);

        // Then
        assertNull(result);
    }

    @Test
    void debeMapearElDtoCompletoAlModeloCuandoTraeCapacidadesYTecnologias() {
        // Given
        BootcampReportDTO dto = buildDtoConCapacidades();

        // When
        BootcampReport result = bootcampReportEntryMapper.toModel(dto);

        // Then
        assertEquals(BOOTCAMP_ID, result.id());
        assertEquals(BOOTCAMP_NAME, result.name());
        assertEquals(BOOTCAMP_DESCRIPTION, result.description());
        assertEquals(BOOTCAMP_RELEASE_DATE, result.releaseDate());
        assertEquals(BOOTCAMP_DURATION, result.duration());
        assertEquals(2, result.capabilities().size());
        assertEquals(0, result.personasInscritas().size());
        assertNull(result.cantidadCapacidades());
        assertNull(result.cantidadTecnologias());
        assertNull(result.cantidadPersonasInscritas());
        assertNull(result.createdAt());

        BootcampReport.Capability firstCapability = result.capabilities().get(0);
        assertEquals(1L, firstCapability.id());
        assertEquals("Java", firstCapability.nombre());
        assertNull(firstCapability.descripcion());
        assertNull(firstCapability.cantidadTecnologias());
        assertEquals(2, firstCapability.tecnologias().size());
        assertEquals(11L, firstCapability.tecnologias().get(0).id());
        assertEquals("Collections", firstCapability.tecnologias().get(0).name());
        assertEquals(12L, firstCapability.tecnologias().get(1).id());
        assertEquals("Streams", firstCapability.tecnologias().get(1).name());

        BootcampReport.Capability secondCapability = result.capabilities().get(1);
        assertEquals(2L, secondCapability.id());
        assertEquals("Spring", secondCapability.nombre());
        assertEquals(1, secondCapability.tecnologias().size());
        assertEquals(21L, secondCapability.tecnologias().get(0).id());
        assertEquals("WebFlux", secondCapability.tecnologias().get(0).name());
    }

    @Test
    void debeMapearCapacidadesComoNuloCuandoElDtoNoTraeCapacidades() {
        // Given
        BootcampReportDTO dto = new BootcampReportDTO(
                BOOTCAMP_ID,
                BOOTCAMP_NAME,
                BOOTCAMP_DESCRIPTION,
                BOOTCAMP_RELEASE_DATE,
                BOOTCAMP_DURATION,
                null,
                3
        );

        // When
        BootcampReport result = bootcampReportEntryMapper.toModel(dto);

        // Then
        assertEquals(BOOTCAMP_ID, result.id());
        assertNull(result.capabilities());
        assertEquals(0, result.personasInscritas().size());
        assertNull(result.cantidadCapacidades());
        assertNull(result.cantidadTecnologias());
        assertNull(result.cantidadPersonasInscritas());
    }

    private BootcampReportDTO buildDtoConCapacidades() {
        return new BootcampReportDTO(
                BOOTCAMP_ID,
                BOOTCAMP_NAME,
                BOOTCAMP_DESCRIPTION,
                BOOTCAMP_RELEASE_DATE,
                BOOTCAMP_DURATION,
                List.of(
                        new BootcampReportDTO.CapabilityDTO(
                                1L,
                                "Java",
                                List.of(
                                        new BootcampReportDTO.TechnologyDTO(11L, "Collections"),
                                        new BootcampReportDTO.TechnologyDTO(12L, "Streams")
                                )
                        ),
                        new BootcampReportDTO.CapabilityDTO(
                                2L,
                                "Spring",
                                List.of(
                                        new BootcampReportDTO.TechnologyDTO(21L, "WebFlux")
                                )
                        )
                ),
                3
        );
    }
}