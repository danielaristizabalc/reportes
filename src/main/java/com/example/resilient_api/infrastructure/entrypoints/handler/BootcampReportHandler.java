package com.example.resilient_api.infrastructure.entrypoints.handler;

import com.example.resilient_api.domain.api.BootcampReportServicePort;
import com.example.resilient_api.domain.exceptions.BusinessException;
import com.example.resilient_api.domain.exceptions.TechnicalException;
import com.example.resilient_api.domain.enums.TechnicalMessage;
import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.infrastructure.entrypoints.dto.BootcampReportDTO;
import com.example.resilient_api.infrastructure.entrypoints.mapper.BootcampReportEntryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.codec.DecodingException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class BootcampReportHandler {

    private final BootcampReportServicePort bootcampReportServicePort;
    private final BootcampReportEntryMapper bootcampReportEntryMapper;

    public Mono<ServerResponse> registerBootcampReport(ServerRequest request) {
        return request.bodyToMono(BootcampReportDTO.class)
                .map(bootcampReportEntryMapper::toModel)
                .flatMap(bootcampReportServicePort::registerBootcampReport)
                .doOnSuccess(savedReport -> log.info("Bootcamp report saved with id: {}", savedReport.id()))
                .flatMap(this::buildCreatedResponse)
                .onErrorResume(DecodingException.class, ex -> buildBadRequestResponse(ex))
                .onErrorResume(ServerWebInputException.class, ex -> buildBadRequestResponse(ex))
                .onErrorResume(BusinessException.class, ex -> buildBadRequestResponse(ex))
                .onErrorResume(TechnicalException.class, ex -> buildInternalErrorResponse(ex))
                .onErrorResume(ex -> {
                    log.error("Error saving bootcamp report", ex);
                    return buildInternalErrorResponse(ex);
                });
    }

    public Mono<ServerResponse> getBootcampWithMostPeople(ServerRequest request) {
        log.info("Finding bootcamp with the highest enrollment from path: {}", request.path());
        return bootcampReportServicePort.findBootcampWithMostPeople()
                .flatMap(this::buildOkResponse)
                .onErrorResume(BusinessException.class, this::buildBusinessErrorResponse)
                .onErrorResume(TechnicalException.class, ex -> buildInternalErrorResponse(ex))
                .onErrorResume(ex -> {
                    log.error("Error finding bootcamp with most people", ex);
                    return buildInternalErrorResponse(ex);
                });
    }

    private Mono<ServerResponse> buildCreatedResponse(BootcampReport bootcampReport) {
        return ServerResponse.status(HttpStatus.CREATED).bodyValue(bootcampReport);
    }

    private Mono<ServerResponse> buildOkResponse(BootcampReport bootcampReport) {
        return ServerResponse.ok().bodyValue(bootcampReport);
    }

    private Mono<ServerResponse> buildBusinessErrorResponse(BusinessException ex) {
        if (TechnicalMessage.BOOTCAMP_REPORT_NOT_FOUND.equals(ex.getTechnicalMessage())) {
            return ServerResponse.status(HttpStatus.NOT_FOUND).bodyValue(ex.getMessage());
        }

        return buildBadRequestResponse(ex);
    }

    private Mono<ServerResponse> buildBadRequestResponse(Throwable ex) {
        log.warn("Invalid bootcamp report payload", ex);
        return ServerResponse.status(HttpStatus.BAD_REQUEST)
                .bodyValue("Invalid bootcamp report payload");
    }

    private Mono<ServerResponse> buildInternalErrorResponse(Throwable ex) {
        log.error("Bootcamp report processing failed", ex);
        return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .bodyValue("Unable to register bootcamp report");
    }
}