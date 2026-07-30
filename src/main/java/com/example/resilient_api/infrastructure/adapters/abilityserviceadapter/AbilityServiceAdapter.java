package com.example.resilient_api.infrastructure.adapters.abilityserviceadapter;

import com.example.resilient_api.domain.enums.TechnicalMessage;
import com.example.resilient_api.domain.exceptions.BusinessException;
import com.example.resilient_api.domain.exceptions.TechnicalException;
import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.domain.spi.AbilityServiceGateway;
import com.example.resilient_api.infrastructure.adapters.abilityserviceadapter.dto.AbilityListByIdsRequest;
import com.example.resilient_api.infrastructure.adapters.abilityserviceadapter.dto.CapabilityResponseDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class AbilityServiceAdapter implements AbilityServiceGateway {

    private final WebClient abilityWebClient;

    @Override
    @CircuitBreaker(name = "abilityService", fallbackMethod = "fallback")
    public Mono<List<BootcampReport.Capability>> findCapabilitiesByIds(List<Long> capabilityIds) {
        log.info("Starting ability lookup for capabilityIds: {}", capabilityIds);
        return abilityWebClient.post()
                .uri("/ability/list-by-ids")
                .bodyValue(new AbilityListByIdsRequest(capabilityIds))
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> buildErrorResponse(response, TechnicalMessage.INVALID_REQUEST))
                .onStatus(HttpStatusCode::is5xxServerError, response -> buildErrorResponse(response, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS))
                .bodyToFlux(CapabilityResponseDTO.class)
                .collectList()
                .map(responses -> validateAndMapResponses(capabilityIds, responses))
                .doOnTerminate(() -> log.info("Completed ability lookup for capabilityIds: {}", capabilityIds))
                .doOnError(e -> log.error("Error occurred in ability lookup for capabilityIds: {}", capabilityIds, e));
    }

    public Mono<List<BootcampReport.Capability>> fallback(Throwable throwable) {
        return Mono.error(throwable);
    }

    private Mono<Throwable> buildErrorResponse(ClientResponse response, TechnicalMessage technicalMessage) {
        return response.bodyToMono(String.class)
                .defaultIfEmpty("No additional error details")
                .flatMap(errorBody -> {
                    log.error("Error body: {}", errorBody);
                    return Mono.error(
                            response.statusCode().is5xxServerError()
                                    ? new TechnicalException(technicalMessage)
                                    : new BusinessException(technicalMessage));
                });
    }

    private List<BootcampReport.Capability> validateAndMapResponses(List<Long> requestedCapabilityIds,
                                                                    List<CapabilityResponseDTO> responses) {
        if (responses == null || responses.isEmpty()) {
            throw new BusinessException(TechnicalMessage.INVALID_REQUEST);
        }

        List<Long> foundIds = responses.stream()
                .map(CapabilityResponseDTO::id)
                .filter(java.util.Objects::nonNull)
                .toList();

        boolean allRequestedIdsFound = requestedCapabilityIds.stream().allMatch(foundIds::contains);
        boolean sameSize = requestedCapabilityIds.size() == foundIds.size();

        if (!allRequestedIdsFound || !sameSize) {
            throw new BusinessException(TechnicalMessage.INVALID_REQUEST);
        }

        return responses.stream()
                .map(response -> new BootcampReport.Capability(
                        response.id(),
                        response.nombre(),
                        response.descripcion(),
                        response.cantidadTecnologias(),
                        response.tecnologias() == null ? null : response.tecnologias().stream()
                                .map(technology -> new BootcampReport.Technology(technology.id(), technology.name()))
                                .toList()))
                .toList();
    }
}