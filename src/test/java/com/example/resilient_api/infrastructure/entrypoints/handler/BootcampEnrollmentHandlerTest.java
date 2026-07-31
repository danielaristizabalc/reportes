package com.example.resilient_api.infrastructure.entrypoints.handler;

import com.example.resilient_api.domain.api.BootcampEnrollmentServicePort;
import com.example.resilient_api.domain.enums.TechnicalMessage;
import com.example.resilient_api.domain.exceptions.BusinessException;
import com.example.resilient_api.domain.exceptions.TechnicalException;
import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.infrastructure.entrypoints.dto.BootcampEnrollmentDTO;
import com.example.resilient_api.infrastructure.entrypoints.mapper.BootcampEnrollmentEntryMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@ExtendWith(MockitoExtension.class)
class BootcampEnrollmentHandlerTest {

    private static final Long BOOTCAMP_ID = 10L;
    private static final String ENROLLED_NAME = "Ana Perez";
    private static final String ENROLLED_EMAIL = "ana@test.com";

    @Mock
    private BootcampEnrollmentServicePort bootcampEnrollmentServicePort;

    @Mock
    private BootcampEnrollmentEntryMapper bootcampEnrollmentEntryMapper;

    private BootcampEnrollmentHandler bootcampEnrollmentHandler;

    @BeforeEach
    void setUp() {
        bootcampEnrollmentHandler = new BootcampEnrollmentHandler(bootcampEnrollmentServicePort, bootcampEnrollmentEntryMapper);
    }

    @ParameterizedTest
    @ValueSource(strings = "/report/registration")
    void debeResponderOkCuandoLaInscripcionSeRegistraCorrectamente(String routePath) {
        // Given
        BootcampEnrollmentDTO requestDto = new BootcampEnrollmentDTO(BOOTCAMP_ID, ENROLLED_NAME, ENROLLED_EMAIL);
        BootcampReport.BootcampEnrollment inputModel = new BootcampReport.BootcampEnrollment(BOOTCAMP_ID, ENROLLED_NAME, ENROLLED_EMAIL);
        BootcampReport savedReport = new BootcampReport(
                BOOTCAMP_ID,
                "Java Bootcamp",
                "Programacion reactiva",
                null,
                null,
                null,
                null,
                null,
                null,
                1,
                null
        );

        RouterFunction<ServerResponse> routerFunction = route(POST(routePath), bootcampEnrollmentHandler::registerEnrollment);
        WebTestClient webTestClient = WebTestClient.bindToRouterFunction(routerFunction).build();

        when(bootcampEnrollmentEntryMapper.toModel(requestDto)).thenReturn(inputModel);
        when(bootcampEnrollmentServicePort.registerEnrollment(inputModel)).thenReturn(Mono.just(savedReport));

        // When / Then
        webTestClient.post()
                .uri(routePath)
                .bodyValue(requestDto)
                .exchange()
                .expectStatus().isOk()
                .expectBody(BootcampReport.class)
                .isEqualTo(savedReport);

        verify(bootcampEnrollmentEntryMapper).toModel(requestDto);
        verify(bootcampEnrollmentServicePort).registerEnrollment(inputModel);
    }

    @ParameterizedTest
    @ValueSource(strings = "/report/registration")
    void debeResponderBadRequestCuandoElCasoDeUsoLanzaBusinessException(String routePath) {
        // Given
        BootcampEnrollmentDTO requestDto = new BootcampEnrollmentDTO(BOOTCAMP_ID, ENROLLED_NAME, ENROLLED_EMAIL);
        BootcampReport.BootcampEnrollment inputModel = new BootcampReport.BootcampEnrollment(BOOTCAMP_ID, ENROLLED_NAME, ENROLLED_EMAIL);

        RouterFunction<ServerResponse> routerFunction = route(POST(routePath), bootcampEnrollmentHandler::registerEnrollment);
        WebTestClient webTestClient = WebTestClient.bindToRouterFunction(routerFunction).build();

        when(bootcampEnrollmentEntryMapper.toModel(requestDto)).thenReturn(inputModel);
        when(bootcampEnrollmentServicePort.registerEnrollment(inputModel))
                .thenReturn(Mono.error(new BusinessException(TechnicalMessage.INVALID_REQUEST)));

        // When / Then
        webTestClient.post()
                .uri(routePath)
                .bodyValue(requestDto)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(String.class)
                .isEqualTo("Invalid enrollment payload");

        verify(bootcampEnrollmentEntryMapper).toModel(requestDto);
        verify(bootcampEnrollmentServicePort).registerEnrollment(inputModel);
    }

    @ParameterizedTest
    @ValueSource(strings = "/report/registration")
    void debeResponderInternalServerErrorCuandoElCasoDeUsoLanzaTechnicalException(String routePath) {
        // Given
        BootcampEnrollmentDTO requestDto = new BootcampEnrollmentDTO(BOOTCAMP_ID, ENROLLED_NAME, ENROLLED_EMAIL);
        BootcampReport.BootcampEnrollment inputModel = new BootcampReport.BootcampEnrollment(BOOTCAMP_ID, ENROLLED_NAME, ENROLLED_EMAIL);

        RouterFunction<ServerResponse> routerFunction = route(POST(routePath), bootcampEnrollmentHandler::registerEnrollment);
        WebTestClient webTestClient = WebTestClient.bindToRouterFunction(routerFunction).build();

        when(bootcampEnrollmentEntryMapper.toModel(requestDto)).thenReturn(inputModel);
        when(bootcampEnrollmentServicePort.registerEnrollment(inputModel))
                .thenReturn(Mono.error(new TechnicalException(TechnicalMessage.INTERNAL_ERROR)));

        // When / Then
        webTestClient.post()
                .uri(routePath)
                .bodyValue(requestDto)
                .exchange()
                .expectStatus().isEqualTo(500)
                .expectBody(String.class)
                .isEqualTo("Unable to register enrollment");

        verify(bootcampEnrollmentEntryMapper).toModel(requestDto);
        verify(bootcampEnrollmentServicePort).registerEnrollment(inputModel);
    }
}