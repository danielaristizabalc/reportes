package com.example.resilient_api.infrastructure.entrypoints;

import com.example.resilient_api.infrastructure.entrypoints.handler.BootcampReportHandler;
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

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterReportes {

    @Bean
    @RouterOperations({
        @RouterOperation(
            path = "/reports/bootcamp",
            beanClass = BootcampReportHandler.class,
            beanMethod = "registerBootcampReport",
            operation = @Operation(
                operationId = "registerBootcampReport",
                summary = "Registra un reporte de bootcamp",
                description = "Crea un nuevo reporte de bootcamp con sus capacidades y devuelve el recurso persistido.",
                tags = {"Reports"},
                requestBody = @RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(implementation = com.example.resilient_api.infrastructure.entrypoints.dto.BootcampReportDTO.class))
                ),
                responses = {
                    @ApiResponse(responseCode = "201", description = "Reporte creado", content = @Content(schema = @Schema(implementation = com.example.resilient_api.domain.model.BootcampReport.class))),
                    @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(schema = @Schema(example = "Invalid bootcamp report payload"))),
                    @ApiResponse(responseCode = "500", description = "Error interno", content = @Content(schema = @Schema(example = "Unable to register bootcamp report")))
                }
            )
        ),
        @RouterOperation(
            path = "/reports/bootcamp/most-enrolled",
            beanClass = BootcampReportHandler.class,
            beanMethod = "getBootcampWithMostPeople",
            operation = @Operation(
                operationId = "getBootcampWithMostPeople",
                summary = "Obtiene el bootcamp con más inscritos",
                description = "Consulta el reporte del bootcamp con mayor cantidad de personas inscritas.",
                tags = {"Reports"},
                responses = {
                    @ApiResponse(responseCode = "200", description = "Reporte encontrado", content = @Content(schema = @Schema(implementation = com.example.resilient_api.domain.model.BootcampReport.class))),
                    @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(schema = @Schema(example = "Invalid bootcamp report payload"))),
                    @ApiResponse(responseCode = "404", description = "Reporte no encontrado", content = @Content(schema = @Schema(example = "Bootcamp report not found"))),
                    @ApiResponse(responseCode = "500", description = "Error interno", content = @Content(schema = @Schema(example = "Unable to register bootcamp report")))
                }
            )
        )
    })
    public RouterFunction<ServerResponse> bootcampReportRouter(BootcampReportHandler bootcampReportHandler) {
        return route(POST("/reports/bootcamp"), bootcampReportHandler::registerBootcampReport)
                .andRoute(GET("/reports/bootcamp/most-enrolled"), bootcampReportHandler::getBootcampWithMostPeople);
    }
}