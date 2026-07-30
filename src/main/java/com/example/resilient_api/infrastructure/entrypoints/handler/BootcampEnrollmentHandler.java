package com.example.resilient_api.infrastructure.entrypoints.handler;

import com.example.resilient_api.domain.api.BootcampEnrollmentServicePort;
import com.example.resilient_api.domain.exceptions.BusinessException;
import com.example.resilient_api.domain.exceptions.TechnicalException;
import com.example.resilient_api.infrastructure.entrypoints.dto.BootcampEnrollmentDTO;
import com.example.resilient_api.infrastructure.entrypoints.mapper.BootcampEnrollmentEntryMapper;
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
public class BootcampEnrollmentHandler {

    private final BootcampEnrollmentServicePort bootcampEnrollmentServicePort;
    private final BootcampEnrollmentEntryMapper bootcampEnrollmentEntryMapper;

    public Mono<ServerResponse> registerEnrollment(ServerRequest request) {
        return request.bodyToMono(BootcampEnrollmentDTO.class)
                .map(bootcampEnrollmentEntryMapper::toModel)
                .flatMap(bootcampEnrollmentServicePort::registerEnrollment)
                .doOnSuccess(savedReport -> log.info("Enrollment added for bootcampId: {}", savedReport.id()))
                .flatMap(savedReport -> ServerResponse.status(HttpStatus.OK).bodyValue(savedReport))
                .onErrorResume(DecodingException.class, ex -> buildBadRequestResponse(ex))
                .onErrorResume(ServerWebInputException.class, ex -> buildBadRequestResponse(ex))
                .onErrorResume(BusinessException.class, ex -> buildBadRequestResponse(ex))
                .onErrorResume(TechnicalException.class, ex -> buildInternalErrorResponse(ex))
                .onErrorResume(ex -> buildInternalErrorResponse(ex));
    }

    private Mono<ServerResponse> buildBadRequestResponse(Throwable ex) {
        log.warn("Invalid enrollment payload", ex);
        return ServerResponse.status(HttpStatus.BAD_REQUEST).bodyValue("Invalid enrollment payload");
    }

    private Mono<ServerResponse> buildInternalErrorResponse(Throwable ex) {
        log.error("Enrollment processing failed", ex);
        return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue("Unable to register enrollment");
    }
}