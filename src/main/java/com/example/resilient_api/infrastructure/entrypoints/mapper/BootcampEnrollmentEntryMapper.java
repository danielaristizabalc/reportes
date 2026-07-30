package com.example.resilient_api.infrastructure.entrypoints.mapper;

import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.infrastructure.entrypoints.dto.BootcampEnrollmentDTO;
import org.springframework.stereotype.Component;

@Component
public class BootcampEnrollmentEntryMapper {

    public BootcampReport.BootcampEnrollment toModel(BootcampEnrollmentDTO dto) {
        if (dto == null) {
            return null;
        }

        return new BootcampReport.BootcampEnrollment(
                dto.getBootcampId(),
                dto.getNombre(),
                dto.getCorreo()
        );
    }
}