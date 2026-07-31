package com.example.resilient_api.infrastructure.entrypoints.handler;

import com.example.resilient_api.domain.api.BootcampReportServicePort;
import com.example.resilient_api.domain.enums.TechnicalMessage;
import com.example.resilient_api.domain.exceptions.BusinessException;
import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.infrastructure.entrypoints.dto.BootcampReportDTO;
import com.example.resilient_api.infrastructure.entrypoints.mapper.BootcampReportEntryMapper;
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

import java.time.LocalDate;
import java.time.Month;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;

@ExtendWith(MockitoExtension.class)
class BootcampReportHandlerTest {

    private static final String BOOTCAMP_NAME = "Java Bootcamp";
    private static final String BOOTCAMP_DESCRIPTION = "Programacion reactiva";
    private static final LocalDate BOOTCAMP_DATE = LocalDate.of(2026, Month.JULY, 31);

    @Mock
    private BootcampReportServicePort bootcampReportServicePort;

    @Mock
    private BootcampReportEntryMapper bootcampReportEntryMapper;

    private BootcampReportHandler bootcampReportHandler;

    @BeforeEach
    void setUp() {
        bootcampReportHandler = new BootcampReportHandler(bootcampReportServicePort, bootcampReportEntryMapper);
    }

        @ParameterizedTest
        @ValueSource(strings = "/reports/bootcamp")
        void debeResponderCreatedCuandoElBootcampSeRegistraCorrectamente(String routePath) {
        // Given
        BootcampReportDTO requestDto = new BootcampReportDTO();
        requestDto.setId(10L);
        requestDto.setName(BOOTCAMP_NAME);
        requestDto.setDescription(BOOTCAMP_DESCRIPTION);
        requestDto.setReleaseDate(BOOTCAMP_DATE);
        requestDto.setDuration(12);

        BootcampReport inputModel = new BootcampReport(
                10L,
                BOOTCAMP_NAME,
                BOOTCAMP_DESCRIPTION,
                BOOTCAMP_DATE,
                12,
                List.of(),
                List.of(),
                0,
                0,
                0,
                null
        );

        BootcampReport savedReport = new BootcampReport(
                10L,
                BOOTCAMP_NAME,
                BOOTCAMP_DESCRIPTION,
                BOOTCAMP_DATE,
                12,
                List.of(),
                List.of(),
                0,
                0,
                0,
                null
        );

        RouterFunction<ServerResponse> routerFunction = route(POST(routePath), bootcampReportHandler::registerBootcampReport);
        WebTestClient webTestClient = WebTestClient.bindToRouterFunction(routerFunction).build();

        when(bootcampReportEntryMapper.toModel(requestDto)).thenReturn(inputModel);
        when(bootcampReportServicePort.registerBootcampReport(inputModel)).thenReturn(Mono.just(savedReport));

        // When / Then
        webTestClient.post()
                .uri(routePath)
                .bodyValue(requestDto)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(BootcampReport.class)
                .isEqualTo(savedReport);

        verify(bootcampReportEntryMapper).toModel(requestDto);
        verify(bootcampReportServicePort).registerBootcampReport(inputModel);
    }

        @ParameterizedTest
        @ValueSource(strings = "/reports/bootcamp/most-enrolled")
        void debeResponderOkCuandoSeConsultaElBootcampConMasInscritos(String routePath) {
        // Given
        BootcampReport expectedReport = new BootcampReport(
                99L,
                "Top Bootcamp",
                "Mas inscrito",
                LocalDate.of(2026, Month.JANUARY, 10),
                8,
                List.of(),
                List.of(
                        new BootcampReport.BootcampEnrollment(99L, "Ana Perez", "ana@test.com")
                ),
                0,
                0,
                1,
                null
        );

        RouterFunction<ServerResponse> routerFunction = route(GET(routePath), bootcampReportHandler::getBootcampWithMostPeople);
        WebTestClient webTestClient = WebTestClient.bindToRouterFunction(routerFunction).build();

        when(bootcampReportServicePort.findBootcampWithMostPeople()).thenReturn(Mono.just(expectedReport));

        // When / Then
        webTestClient.get()
                .uri(routePath)
                .exchange()
                .expectStatus().isOk()
                .expectBody(BootcampReport.class)
                .isEqualTo(expectedReport);

        verify(bootcampReportServicePort).findBootcampWithMostPeople();
    }

        @ParameterizedTest
        @ValueSource(strings = "/reports/bootcamp/most-enrolled")
        void debeResponderNotFoundCuandoNoExisteBootcampConInscritos(String routePath) {
        // Given
                RouterFunction<ServerResponse> routerFunction = route(GET(routePath), bootcampReportHandler::getBootcampWithMostPeople);
                WebTestClient webTestClient = WebTestClient.bindToRouterFunction(routerFunction).build();

        when(bootcampReportServicePort.findBootcampWithMostPeople())
                .thenReturn(Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_REPORT_NOT_FOUND)));

        // When / Then
        webTestClient.get()
                .uri(routePath)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody(String.class)
                .isEqualTo("Bootcamp report not found");

        verify(bootcampReportServicePort).findBootcampWithMostPeople();
    }
}