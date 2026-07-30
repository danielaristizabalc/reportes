package com.example.resilient_api.domain.spi;

import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.domain.model.BootcampReport.BootcampEnrollment;
import reactor.core.publisher.Mono;

public interface BootcampReportPersistencePort {
    Mono<BootcampReport> save(BootcampReport bootcampReport);
    Mono<BootcampReport> updateEnrollment(BootcampEnrollment bootcampEnrollment);
    Mono<BootcampReport> findBootcampWithMostPeople();
}