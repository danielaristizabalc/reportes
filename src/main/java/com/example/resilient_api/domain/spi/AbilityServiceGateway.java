package com.example.resilient_api.domain.spi;

import com.example.resilient_api.domain.model.BootcampReport;
import reactor.core.publisher.Mono;

import java.util.List;

public interface AbilityServiceGateway {
    Mono<List<BootcampReport.Capability>> findCapabilitiesByIds(List<Long> capabilityIds);
}