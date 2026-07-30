package com.example.resilient_api.domain.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record BootcampReport(
        Long id,
        String name,
        String description,
        LocalDate releaseDate,
        Integer duration,
        List<Capability> capabilities,
        List<BootcampEnrollment> personasInscritas,
        Integer cantidadCapacidades,
        Integer cantidadTecnologias,
        Integer cantidadPersonasInscritas,
        Instant createdAt
) {
    public record Capability(Long id, String nombre, String descripcion, Integer cantidadTecnologias, List<Technology> tecnologias) { }

    public record BootcampEnrollment(Long bootcampId, String nombre, String correo) { }

    public record Technology(Long id, String name) { }
}