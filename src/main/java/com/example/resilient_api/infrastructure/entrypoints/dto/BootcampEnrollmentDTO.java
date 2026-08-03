package com.example.resilient_api.infrastructure.entrypoints.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Solicitud para registrar una inscripción a un bootcamp")
public class BootcampEnrollmentDTO {
    @Schema(description = "Identificador del bootcamp", example = "1")
    private Long bootcampId;
    @Schema(description = "Nombre de la persona inscrita", example = "Juan Pérez")
    private String nombre;
    @Schema(description = "Correo electrónico de la persona inscrita", example = "juan.perez@correo.com")
    private String correo;
}