package com.example.resilient_api.domain.usecase;

import com.example.resilient_api.domain.api.BootcampReportServicePort;
import com.example.resilient_api.domain.enums.TechnicalMessage;
import com.example.resilient_api.domain.exceptions.BusinessException;
import com.example.resilient_api.domain.model.BootcampReport;
import com.example.resilient_api.domain.spi.AbilityServiceGateway;
import com.example.resilient_api.domain.spi.BootcampReportPersistencePort;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class BootcampReportUseCase implements BootcampReportServicePort {

    private final BootcampReportPersistencePort bootcampReportPersistencePort;
    private final AbilityServiceGateway abilityServiceGateway;

    public BootcampReportUseCase(BootcampReportPersistencePort bootcampReportPersistencePort,
                                 AbilityServiceGateway abilityServiceGateway) {
        this.bootcampReportPersistencePort = bootcampReportPersistencePort;
        this.abilityServiceGateway = abilityServiceGateway;
    }

    @Override
    public reactor.core.publisher.Mono<BootcampReport> registerBootcampReport(BootcampReport bootcampReport) {
        List<Long> capabilityIds = extractCapabilityIds(bootcampReport);

        return validateCapabilitiesExist(capabilityIds)
                .map(capabilities -> enrichReport(bootcampReport, capabilities))
                .flatMap(bootcampReportPersistencePort::save);
    }

    @Override
    public Mono<BootcampReport> findBootcampWithMostPeople() {
        return bootcampReportPersistencePort.findBootcampWithMostPeople();
    }

    private BootcampReport enrichReport(BootcampReport bootcampReport, List<BootcampReport.Capability> capabilities) {
        int cantidadCapacidades = capabilities.size();
        int cantidadTecnologias = countTechnologies(capabilities);

        return new BootcampReport(
                bootcampReport.id(),
                bootcampReport.name(),
                bootcampReport.description(),
                bootcampReport.releaseDate(),
                bootcampReport.duration(),
                capabilities,
            List.of(),
                cantidadCapacidades,
                cantidadTecnologias,
            0,
                Instant.now()
        );
    }

    private List<Long> extractCapabilityIds(BootcampReport bootcampReport) {
        if (bootcampReport.capabilities() == null || bootcampReport.capabilities().isEmpty()) {
            throw new BusinessException(TechnicalMessage.INVALID_REQUEST);
        }

        List<Long> capabilityIds = bootcampReport.capabilities().stream()
                .map(BootcampReport.Capability::id)
                .filter(Objects::nonNull)
                .toList();

        if (capabilityIds.isEmpty()) {
            throw new BusinessException(TechnicalMessage.INVALID_REQUEST);
        }

        return capabilityIds;
    }

    private Mono<List<BootcampReport.Capability>> validateCapabilitiesExist(List<Long> capabilityIds) {
        return abilityServiceGateway.findCapabilitiesByIds(capabilityIds)
                .flatMap(capabilities -> {
                    if (capabilities == null || capabilities.isEmpty()) {
                        return Mono.error(new BusinessException(TechnicalMessage.INVALID_REQUEST));
                    }

                    List<Long> foundCapabilityIds = capabilities.stream()
                            .map(BootcampReport.Capability::id)
                            .filter(Objects::nonNull)
                            .toList();

                    boolean allRequestedIdsFound = capabilityIds.stream().allMatch(foundCapabilityIds::contains);
                    boolean sameSize = capabilityIds.size() == foundCapabilityIds.size();

                    if (!allRequestedIdsFound || !sameSize) {
                        return Mono.error(new BusinessException(TechnicalMessage.INVALID_REQUEST));
                    }

                    return Mono.just(capabilities);
                });
    }

    private int countTechnologies(List<BootcampReport.Capability> capabilities) {
        if (capabilities == null) {
            return 0;
        }

        return capabilities.stream()
                .mapToInt(capability -> capability.tecnologias() == null ? 0 : capability.tecnologias().size())
                .sum();
    }
}