package com.example.resilient_api.infrastructure.entrypoints;

import com.example.resilient_api.infrastructure.entrypoints.handler.BootcampEnrollmentHandler;
import com.example.resilient_api.infrastructure.entrypoints.router.RouterEnrollmentReport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@ExtendWith(MockitoExtension.class)
class RouterEnrollmentReportTest {

    private static final String ENROLLMENT_ROUTE = "/report/registration";

    @Mock
    private BootcampEnrollmentHandler bootcampEnrollmentHandler;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        RouterEnrollmentReport routerEnrollmentReport = new RouterEnrollmentReport();
        RouterFunction<ServerResponse> routerFunction = routerEnrollmentReport.bootcampEnrollmentRouter(bootcampEnrollmentHandler);
        webTestClient = WebTestClient.bindToRouterFunction(routerFunction).build();
    }

    @Test
    void debeDelegarAlHandlerDeInscripcionCuandoLaPeticionEsPOST() {
        // Given
        when(bootcampEnrollmentHandler.registerEnrollment(any())).thenReturn(ServerResponse.ok().build());

        // When
        webTestClient.post()
                .uri(ENROLLMENT_ROUTE)
                .bodyValue("{}")
                .exchange()
                .expectStatus().isOk();

        // Then
        verify(bootcampEnrollmentHandler).registerEnrollment(any());
    }
}