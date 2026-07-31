package com.example.resilient_api.infrastructure.adapters.abilityserviceadapter;

import com.example.resilient_api.domain.enums.TechnicalMessage;
import com.example.resilient_api.domain.exceptions.BusinessException;
import com.example.resilient_api.domain.exceptions.TechnicalException;
import com.example.resilient_api.domain.model.BootcampReport;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AbilityServiceAdapterTest {

    private static final List<Long> REQUESTED_CAPABILITY_IDS = List.of(1L, 2L);
    private static final String SUCCESS_RESPONSE = """
            [
              {
                "id": 1,
                "nombre": "Java",
                "descripcion": "Core language",
                "cantidadTecnologias": 2,
                "tecnologias": [
                  {"id": 11, "name": "Collections"},
                  {"id": 12, "name": "Streams"}
                ]
              },
              {
                "id": 2,
                "nombre": "Spring",
                "descripcion": "Framework",
                "cantidadTecnologias": 1,
                "tecnologias": [
                  {"id": 21, "name": "WebFlux"}
                ]
              }
            ]
            """;
    private static final String PARTIAL_RESPONSE = """
            [
              {
                "id": 1,
                "nombre": "Java",
                "descripcion": "Core language",
                "cantidadTecnologias": 2,
                "tecnologias": [
                  {"id": 11, "name": "Collections"}
                ]
              }
            ]
            """;

    @Test
    void debeRetornarCapacidadesCuandoLaRespuestaEsValida() {
        // Given
        WebClient webClient = buildWebClient(HttpStatus.OK, SUCCESS_RESPONSE);
        AbilityServiceAdapter abilityServiceAdapter = new AbilityServiceAdapter(webClient);

        // When
        Mono<List<BootcampReport.Capability>> result = abilityServiceAdapter.findCapabilitiesByIds(REQUESTED_CAPABILITY_IDS);

        // Then
        StepVerifier.create(result)
                .assertNext(capabilities -> {
                    assertEquals(2, capabilities.size());

                    BootcampReport.Capability firstCapability = capabilities.get(0);
                    assertEquals(1L, firstCapability.id());
                    assertEquals("Java", firstCapability.nombre());
                    assertEquals("Core language", firstCapability.descripcion());
                    assertEquals(2, firstCapability.cantidadTecnologias());
                    assertEquals(2, firstCapability.tecnologias().size());
                    assertEquals(11L, firstCapability.tecnologias().get(0).id());
                    assertEquals("Collections", firstCapability.tecnologias().get(0).name());
                    assertEquals(12L, firstCapability.tecnologias().get(1).id());
                    assertEquals("Streams", firstCapability.tecnologias().get(1).name());

                    BootcampReport.Capability secondCapability = capabilities.get(1);
                    assertEquals(2L, secondCapability.id());
                    assertEquals("Spring", secondCapability.nombre());
                    assertEquals("Framework", secondCapability.descripcion());
                    assertEquals(1, secondCapability.cantidadTecnologias());
                    assertEquals(1, secondCapability.tecnologias().size());
                    assertEquals(21L, secondCapability.tecnologias().get(0).id());
                    assertEquals("WebFlux", secondCapability.tecnologias().get(0).name());
                })
                .verifyComplete();
    }

    @Test
    void debeLanzarBusinessExceptionCuandoElServicioRespondeCon4xx() {
        // Given
        WebClient webClient = buildWebClient(HttpStatus.BAD_REQUEST, "{\"message\":\"invalid\"}");
        AbilityServiceAdapter abilityServiceAdapter = new AbilityServiceAdapter(webClient);

        // When
        Mono<List<BootcampReport.Capability>> result = abilityServiceAdapter.findCapabilitiesByIds(REQUESTED_CAPABILITY_IDS);

        // Then
        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertEquals(BusinessException.class, error.getClass());
                    assertEquals(TechnicalMessage.INVALID_REQUEST, ((BusinessException) error).getTechnicalMessage());
                })
                .verify();
    }

    @Test
    void debeLanzarTechnicalExceptionCuandoElServicioRespondeCon5xx() {
        // Given
        WebClient webClient = buildWebClient(HttpStatus.INTERNAL_SERVER_ERROR, "{\"message\":\"failure\"}");
        AbilityServiceAdapter abilityServiceAdapter = new AbilityServiceAdapter(webClient);

        // When
        Mono<List<BootcampReport.Capability>> result = abilityServiceAdapter.findCapabilitiesByIds(REQUESTED_CAPABILITY_IDS);

        // Then
        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertEquals(TechnicalException.class, error.getClass());
                    assertEquals(TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS, ((TechnicalException) error).getTechnicalMessage());
                })
                .verify();
    }

    @Test
    void debeLanzarBusinessExceptionCuandoLaRespuestaNoContieneTodasLasCapacidadesSolicitadas() {
        // Given
        WebClient webClient = buildWebClient(HttpStatus.OK, PARTIAL_RESPONSE);
        AbilityServiceAdapter abilityServiceAdapter = new AbilityServiceAdapter(webClient);

        // When
        Mono<List<BootcampReport.Capability>> result = abilityServiceAdapter.findCapabilitiesByIds(REQUESTED_CAPABILITY_IDS);

        // Then
        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertEquals(BusinessException.class, error.getClass());
                    assertEquals(TechnicalMessage.INVALID_REQUEST, ((BusinessException) error).getTechnicalMessage());
                })
                .verify();
    }

    @Test
    void debePropagarElErrorEnFallback() {
        // Given
        AbilityServiceAdapter abilityServiceAdapter = new AbilityServiceAdapter(WebClient.builder().exchangeFunction(request -> Mono.error(new IllegalStateException("boom"))).build());

        // When
        Mono<List<BootcampReport.Capability>> result = abilityServiceAdapter.fallback(new IllegalStateException("boom"));

        // Then
        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    assertEquals(IllegalStateException.class, error.getClass());
                    assertEquals("boom", error.getMessage());
                })
                .verify();
    }

    private WebClient buildWebClient(HttpStatus status, String responseBody) {
        ExchangeFunction exchangeFunction = request -> Mono.just(
                ClientResponse.create(HttpStatusCode.valueOf(status.value()))
                        .header("Content-Type", "application/json")
                        .body(responseBody)
                        .build()
        );

        return WebClient.builder()
                .exchangeFunction(exchangeFunction)
                .build();
    }
}