package com.example.resilient_api.domain.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "Reporte completo de un bootcamp")
public record BootcampReport(
    @Schema(description = "Identificador del bootcamp", example = "1")
        Long id,
    @Schema(description = "Nombre del bootcamp", example = "Full Stack Java")
        String name,
    @Schema(description = "Descripción del bootcamp", example = "Bootcamp intensivo de desarrollo backend y frontend")
        String description,
    @Schema(description = "Fecha de lanzamiento", example = "2026-01-15")
        LocalDate releaseDate,
    @Schema(description = "Duración en horas", example = "120")
        Integer duration,
    @Schema(description = "Capacidades asociadas al bootcamp")
        List<Capability> capabilities,
    @Schema(description = "Personas inscritas al bootcamp")
        List<BootcampEnrollment> personasInscritas,
    @Schema(description = "Cantidad total de capacidades", example = "4")
        Integer cantidadCapacidades,
    @Schema(description = "Cantidad total de tecnologías", example = "12")
        Integer cantidadTecnologias,
    @Schema(description = "Cantidad total de personas inscritas", example = "30")
        Integer cantidadPersonasInscritas,
    @Schema(description = "Fecha y hora de creación", example = "2026-08-03T10:15:30Z")
        Instant createdAt
) {
    @Schema(description = "Capacidad del bootcamp")
    public record Capability(
        @Schema(description = "Identificador de la capacidad", example = "10") Long id,
        @Schema(description = "Nombre de la capacidad", example = "Backend") String nombre,
        @Schema(description = "Descripción de la capacidad", example = "Servicios y APIs") String descripcion,
        @Schema(description = "Cantidad de tecnologías", example = "3") Integer cantidadTecnologias,
        @Schema(description = "Tecnologías de la capacidad") List<Technology> tecnologias) { }

    @Schema(description = "Persona inscrita a un bootcamp")
    public record BootcampEnrollment(
        @Schema(description = "Identificador del bootcamp", example = "1") Long bootcampId,
        @Schema(description = "Nombre de la persona", example = "Juan Pérez") String nombre,
        @Schema(description = "Correo electrónico", example = "juan.perez@correo.com") String correo) { }

    @Schema(description = "Tecnología asociada a una capacidad")
    public record Technology(
        @Schema(description = "Identificador de la tecnología", example = "100") Long id,
        @Schema(description = "Nombre de la tecnología", example = "Java") String name) { }
}