package com.example.resilient_api.infrastructure.entrypoints.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Solicitud para registrar un reporte de bootcamp")
public class BootcampReportDTO {
    @Schema(description = "Identificador del bootcamp", example = "1")
    private Long id;
    @Schema(description = "Nombre del bootcamp", example = "Full Stack Java")
    private String name;
    @Schema(description = "Descripción del bootcamp", example = "Bootcamp intensivo de desarrollo backend y frontend")
    private String description;
    @Schema(description = "Fecha de lanzamiento", example = "2026-01-15")
    private LocalDate releaseDate;
    @Schema(description = "Duración en horas", example = "120")
    private Integer duration;
    @Schema(description = "Listado de capacidades asociadas al bootcamp")
    private List<CapabilityDTO> capabilities;
    @Schema(description = "Cantidad de personas inscritas")
    private Integer personasInscritas;

    @Data
    @Builder(toBuilder = true)
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Capacidad asociada a un bootcamp")
    public static class CapabilityDTO {
        @Schema(description = "Identificador de la capacidad", example = "10")
        private Long id;
        @Schema(description = "Nombre de la capacidad", example = "Backend")
        private String nombre;
        @Schema(description = "Tecnologías vinculadas a la capacidad")
        private List<TechnologyDTO> tecnologias;
    }

    @Data
    @Builder(toBuilder = true)
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Tecnología asociada a una capacidad")
    public static class TechnologyDTO {
        @Schema(description = "Identificador de la tecnología", example = "100")
        private Long id;
        @Schema(description = "Nombre de la tecnología", example = "Java")
        private String name;
    }
}