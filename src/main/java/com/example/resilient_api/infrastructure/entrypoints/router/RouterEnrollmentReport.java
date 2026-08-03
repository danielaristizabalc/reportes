package com.example.resilient_api.infrastructure.entrypoints.router;

import com.example.resilient_api.infrastructure.entrypoints.handler.BootcampEnrollmentHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterEnrollmentReport {

    @Bean
    @RouterOperations({
        @RouterOperation(
            path = "/report/registration",
            beanClass = BootcampEnrollmentHandler.class,
            beanMethod = "registerEnrollment",
            operation = @Operation(
                operationId = "registerEnrollment",
                summary = "Registra una inscripción de bootcamp",
                description = "Crea una inscripción para un bootcamp y devuelve el reporte actualizado.",
                tags = {"Enrollment"},
                requestBody = @RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(implementation = com.example.resilient_api.infrastructure.entrypoints.dto.BootcampEnrollmentDTO.class))
                ),
                responses = {
                    @ApiResponse(responseCode = "200", description = "Inscripción creada", content = @Content(schema = @Schema(implementation = com.example.resilient_api.domain.model.BootcampReport.class))),
                    @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(schema = @Schema(example = "Invalid enrollment payload"))),
                    @ApiResponse(responseCode = "500", description = "Error interno", content = @Content(schema = @Schema(example = "Unable to register enrollment")))
                }
            )
        )
    })
    public RouterFunction<ServerResponse> bootcampEnrollmentRouter(BootcampEnrollmentHandler bootcampEnrollmentHandler) {
        return route(POST("/report/registration"), bootcampEnrollmentHandler::registerEnrollment);
    }
}