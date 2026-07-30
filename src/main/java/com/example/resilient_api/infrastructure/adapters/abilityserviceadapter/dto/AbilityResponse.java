package com.example.resilient_api.infrastructure.adapters.abilityserviceadapter.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AbilityResponse(
        Long id,
        String nombre,
        String descripcion,
        Integer cantidadTecnologias,
        List<TechnologyResponse> tecnologias
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TechnologyResponse(Long id, String name) {
    }
}