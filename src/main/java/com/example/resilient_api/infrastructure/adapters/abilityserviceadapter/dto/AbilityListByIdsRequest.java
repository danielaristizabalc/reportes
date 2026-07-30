package com.example.resilient_api.infrastructure.adapters.abilityserviceadapter.dto;

import java.util.List;

public record AbilityListByIdsRequest(List<Long> capacidadIds) {
}