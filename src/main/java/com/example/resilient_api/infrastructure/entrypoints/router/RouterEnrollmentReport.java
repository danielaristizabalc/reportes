package com.example.resilient_api.infrastructure.entrypoints.router;

import com.example.resilient_api.infrastructure.entrypoints.handler.BootcampEnrollmentHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterEnrollmentReport {

    @Bean
    public RouterFunction<ServerResponse> bootcampEnrollmentRouter(BootcampEnrollmentHandler bootcampEnrollmentHandler) {
        return route(POST("/report/registration"), bootcampEnrollmentHandler::registerEnrollment);
    }
}