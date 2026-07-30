package com.example.resilient_api.domain.api;

import com.example.resilient_api.domain.model.BootcampReport;
import reactor.core.publisher.Mono;

public interface BootcampReportServicePort {
    Mono<BootcampReport> registerBootcampReport(BootcampReport bootcampReport);
    Mono<BootcampReport> findBootcampWithMostPeople();
}