package com.example.resilient_api.domain.usecase;

import com.example.resilient_api.domain.api.BootcampEnrollmentServicePort;
import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.domain.spi.BootcampReportPersistencePort;
import reactor.core.publisher.Mono;

public class BootcampEnrollmentUseCase implements BootcampEnrollmentServicePort {

    private final BootcampReportPersistencePort bootcampReportPersistencePort;

    public BootcampEnrollmentUseCase(BootcampReportPersistencePort bootcampReportPersistencePort) {
        this.bootcampReportPersistencePort = bootcampReportPersistencePort;
    }

    @Override
    public Mono<BootcampReport> registerEnrollment(BootcampReport.BootcampEnrollment bootcampEnrollment) {
        return bootcampReportPersistencePort.updateEnrollment(bootcampEnrollment);
    }
}