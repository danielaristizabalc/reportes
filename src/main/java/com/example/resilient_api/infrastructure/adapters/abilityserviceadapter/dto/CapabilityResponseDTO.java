package com.example.resilient_api.infrastructure.adapters.abilityserviceadapter.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CapabilityResponseDTO(
        Long id,
        String nombre,
        String descripcion,
        Integer cantidadTecnologias,
        List<TechnologyResponseDTO> tecnologias
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TechnologyResponseDTO(Long id, String name) {
    }
}