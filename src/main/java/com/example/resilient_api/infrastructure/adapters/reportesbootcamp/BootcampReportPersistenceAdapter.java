package com.example.resilient_api.infrastructure.adapters.reportesbootcamp;

import com.example.resilient_api.domain.enums.TechnicalMessage;
import com.example.resilient_api.domain.exceptions.BusinessException;
import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.domain.model.BootcampReport.BootcampEnrollment;
import com.example.resilient_api.domain.spi.BootcampReportPersistencePort;
import com.example.resilient_api.infrastructure.adapters.reportesbootcamp.entity.BootcampReportDocument;
import com.example.resilient_api.infrastructure.adapters.reportesbootcamp.mapper.BootcampReportMapper;
import com.example.resilient_api.infrastructure.adapters.reportesbootcamp.repository.BootcampReportRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class BootcampReportPersistenceAdapter implements BootcampReportPersistencePort {

    private final BootcampReportRepository bootcampReportRepository;
    private final BootcampReportMapper bootcampReportMapper;

    @Override
    public Mono<BootcampReport> save(BootcampReport bootcampReport) {
        return bootcampReportRepository.save(bootcampReportMapper.toDocument(bootcampReport))
                .map(bootcampReportMapper::toModel);
    }

    @Override
    public Mono<BootcampReport> updateEnrollment(BootcampEnrollment bootcampEnrollment) {
        return bootcampReportRepository.findByBootcampId(bootcampEnrollment.bootcampId())
                .switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_REPORT_NOT_FOUND)))
                .flatMap(existingReport -> {
                    List<BootcampReportDocument.PersonaInscrita> enrollments = existingReport.getPersonasInscritas() == null
                            ? new ArrayList<>()
                            : new ArrayList<>(existingReport.getPersonasInscritas());

                    enrollments.add(BootcampReportDocument.PersonaInscrita.builder()
                            .bootcampId(bootcampEnrollment.bootcampId())
                            .nombre(bootcampEnrollment.nombre())
                            .correo(bootcampEnrollment.correo())
                            .build());

                    existingReport.setPersonasInscritas(enrollments);
                    existingReport.setCantidadPersonasInscritas(enrollments.size());

                    return bootcampReportRepository.save(existingReport);
                })
                .map(bootcampReportMapper::toModel);
    }

    @Override
    public Mono<BootcampReport> findBootcampWithMostPeople() {
        return bootcampReportRepository.findFirstByOrderByCantidadPersonasInscritasDesc()
                .switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_REPORT_NOT_FOUND)))
                .map(bootcampReportMapper::toModel);
    }
}