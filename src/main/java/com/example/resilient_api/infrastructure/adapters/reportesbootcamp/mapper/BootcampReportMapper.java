package com.example.resilient_api.infrastructure.adapters.reportesbootcamp.mapper;

import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.infrastructure.adapters.reportesbootcamp.entity.BootcampReportDocument;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BootcampReportMapper {

    public BootcampReportDocument toDocument(BootcampReport bootcampReport) {
        if (bootcampReport == null) {
            return null;
        }

        return BootcampReportDocument.builder()
            .id(bootcampReport.id() == null ? null : String.valueOf(bootcampReport.id()))
                .bootcampId(bootcampReport.id())
                .name(bootcampReport.name())
                .description(bootcampReport.description())
                .releaseDate(bootcampReport.releaseDate())
                .duration(bootcampReport.duration())
                .capabilities(toEntityCapabilities(bootcampReport.capabilities()))
                .personasInscritas(toEntityEnrollments(bootcampReport.personasInscritas()))
                .cantidadCapacidades(bootcampReport.cantidadCapacidades())
                .cantidadTecnologias(bootcampReport.cantidadTecnologias())
                .cantidadPersonasInscritas(bootcampReport.cantidadPersonasInscritas())
                .createdAt(bootcampReport.createdAt())
                .build();
    }

    public BootcampReport toModel(BootcampReportDocument bootcampReportDocument) {
        if (bootcampReportDocument == null) {
            return null;
        }

        return new BootcampReport(
                bootcampReportDocument.getBootcampId(),
                bootcampReportDocument.getName(),
                bootcampReportDocument.getDescription(),
                bootcampReportDocument.getReleaseDate(),
                bootcampReportDocument.getDuration(),
                toDomainCapabilities(bootcampReportDocument.getCapabilities()),
                toDomainEnrollments(bootcampReportDocument.getPersonasInscritas()),
                bootcampReportDocument.getCantidadCapacidades(),
                bootcampReportDocument.getCantidadTecnologias(),
                bootcampReportDocument.getCantidadPersonasInscritas(),
                bootcampReportDocument.getCreatedAt()
        );
    }

    private List<BootcampReportDocument.Capability> toEntityCapabilities(List<BootcampReport.Capability> capabilities) {
        if (capabilities == null) {
            return null;
        }

        return capabilities.stream()
                .map(capability -> BootcampReportDocument.Capability.builder()
                        .id(capability.id())
                        .nombre(capability.nombre())
                .descripcion(capability.descripcion())
                .cantidadTecnologias(capability.cantidadTecnologias())
                        .tecnologias(toEntityTechnologies(capability.tecnologias()))
                        .build())
                .toList();
    }

    private List<BootcampReportDocument.Technology> toEntityTechnologies(List<BootcampReport.Technology> technologies) {
        if (technologies == null) {
            return null;
        }

        return technologies.stream()
                .map(technology -> BootcampReportDocument.Technology.builder()
                        .id(technology.id())
                        .name(technology.name())
                        .build())
                .toList();
    }

    private List<BootcampReport.Capability> toDomainCapabilities(List<BootcampReportDocument.Capability> capabilities) {
        if (capabilities == null) {
            return null;
        }

        return capabilities.stream()
                .map(capability -> new BootcampReport.Capability(
                        capability.getId(),
                        capability.getNombre(),
                capability.getDescripcion(),
                capability.getCantidadTecnologias(),
                        toDomainTechnologies(capability.getTecnologias())))
                .toList();
    }

    private List<BootcampReportDocument.PersonaInscrita> toEntityEnrollments(List<BootcampReport.BootcampEnrollment> enrollments) {
        if (enrollments == null) {
            return List.of();
        }

        return enrollments.stream()
                .map(enrollment -> BootcampReportDocument.PersonaInscrita.builder()
                        .bootcampId(enrollment.bootcampId())
                        .nombre(enrollment.nombre())
                        .correo(enrollment.correo())
                        .build())
                .toList();
    }

    private List<BootcampReport.BootcampEnrollment> toDomainEnrollments(List<BootcampReportDocument.PersonaInscrita> enrollments) {
        if (enrollments == null) {
            return List.of();
        }

        return enrollments.stream()
                .map(enrollment -> new BootcampReport.BootcampEnrollment(
                        enrollment.getBootcampId(),
                        enrollment.getNombre(),
                        enrollment.getCorreo()))
                .toList();
    }

    private List<BootcampReport.Technology> toDomainTechnologies(List<BootcampReportDocument.Technology> technologies) {
        if (technologies == null) {
            return null;
        }

        return technologies.stream()
                .map(technology -> new BootcampReport.Technology(technology.getId(), technology.getName()))
                .toList();
    }
}