package com.example.resilient_api.infrastructure.entrypoints.mapper;

import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.infrastructure.entrypoints.dto.BootcampReportDTO;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BootcampReportEntryMapper {

    public BootcampReport toModel(BootcampReportDTO dto) {
        if (dto == null) {
            return null;
        }

        return new BootcampReport(
                dto.getId(),
                dto.getName(),
                dto.getDescription(),
                dto.getReleaseDate(),
                dto.getDuration(),
                toCapabilityModels(dto.getCapabilities()),
            List.of(),
                null,
                null,
                null,
                null
        );
    }

    private List<BootcampReport.Capability> toCapabilityModels(List<BootcampReportDTO.CapabilityDTO> capabilities) {
        if (capabilities == null) {
            return null;
        }

        return capabilities.stream()
                .map(capability -> new BootcampReport.Capability(
                        capability.getId(),
                        capability.getNombre(),
                null,
                null,
                        toTechnologyModels(capability.getTecnologias())))
                .toList();
    }

    private List<BootcampReport.Technology> toTechnologyModels(List<BootcampReportDTO.TechnologyDTO> technologies) {
        if (technologies == null) {
            return null;
        }

        return technologies.stream()
                .map(technology -> new BootcampReport.Technology(technology.getId(), technology.getName()))
                .toList();
    }
}