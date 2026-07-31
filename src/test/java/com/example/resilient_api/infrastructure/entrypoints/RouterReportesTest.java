package com.example.resilient_api.infrastructure.entrypoints;

import com.example.resilient_api.infrastructure.entrypoints.handler.BootcampReportHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouterReportesTest {

    @Mock
    private BootcampReportHandler bootcampReportHandler;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        RouterReportes routerReportes = new RouterReportes();
        RouterFunction<ServerResponse> routerFunction = routerReportes.bootcampReportRouter(bootcampReportHandler);
        webTestClient = WebTestClient.bindToRouterFunction(routerFunction).build();
    }

    @Test
    void debeDelegarAlHandlerDeRegistroCuandoLaPeticionEsPOST() {
        // Given
        when(bootcampReportHandler.registerBootcampReport(any())).thenReturn(ServerResponse.ok().build());

        // When
        webTestClient.post()
                .uri("/reports/bootcamp")
                .bodyValue("{}")
                .exchange()
                .expectStatus().isOk();

        // Then
        verify(bootcampReportHandler).registerBootcampReport(any());
    }

    @Test
    void debeDelegarAlHandlerDeConsultaCuandoLaPeticionEsGET() {
        // Given
        when(bootcampReportHandler.getBootcampWithMostPeople(any())).thenReturn(ServerResponse.ok().build());

        // When
        webTestClient.get()
                .uri("/reports/bootcamp/most-enrolled")
                .exchange()
                .expectStatus().isOk();

        // Then
        verify(bootcampReportHandler).getBootcampWithMostPeople(any());
    }
}