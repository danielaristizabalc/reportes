package com.example.resilient_api.infrastructure.entrypoints.mapper;

import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.infrastructure.entrypoints.dto.BootcampEnrollmentDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BootcampEnrollmentEntryMapperTest {

    private static final Long BOOTCAMP_ID = 10L;
    private static final String ENROLLED_NAME = "Juan Gomez";
    private static final String ENROLLED_EMAIL = "juan@test.com";

    private final BootcampEnrollmentEntryMapper bootcampEnrollmentEntryMapper = new BootcampEnrollmentEntryMapper();

    @Test
    void debeRetornarNullCuandoElDtoEsNulo() {
        // Given
        BootcampEnrollmentDTO dto = null;

        // When
        BootcampReport.BootcampEnrollment result = bootcampEnrollmentEntryMapper.toModel(dto);

        // Then
        assertNull(result);
    }

    @Test
    void debeMapearElDtoCompletoAlModelo() {
        // Given
        BootcampEnrollmentDTO dto = new BootcampEnrollmentDTO(BOOTCAMP_ID, ENROLLED_NAME, ENROLLED_EMAIL);

        // When
        BootcampReport.BootcampEnrollment result = bootcampEnrollmentEntryMapper.toModel(dto);

        // Then
        assertEquals(BOOTCAMP_ID, result.bootcampId());
        assertEquals(ENROLLED_NAME, result.nombre());
        assertEquals(ENROLLED_EMAIL, result.correo());
    }
}