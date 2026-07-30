package com.example.resilient_api.infrastructure.entrypoints;

import com.example.resilient_api.infrastructure.entrypoints.handler.BootcampReportHandler;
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
    public RouterFunction<ServerResponse> bootcampReportRouter(BootcampReportHandler bootcampReportHandler) {
        return route(POST("/reports/bootcamp"), bootcampReportHandler::registerBootcampReport)
                .andRoute(GET("/reports/bootcamp/most-enrolled"), bootcampReportHandler::getBootcampWithMostPeople);
    }
}