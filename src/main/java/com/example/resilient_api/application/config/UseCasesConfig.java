package com.example.resilient_api.application.config;

import com.example.resilient_api.domain.api.BootcampReportServicePort;
import com.example.resilient_api.domain.api.BootcampEnrollmentServicePort;
import com.example.resilient_api.domain.spi.AbilityServiceGateway;
import com.example.resilient_api.domain.spi.BootcampReportPersistencePort;
import com.example.resilient_api.domain.usecase.BootcampEnrollmentUseCase;
import com.example.resilient_api.domain.usecase.BootcampReportUseCase;
import com.example.resilient_api.infrastructure.adapters.reportesbootcamp.BootcampReportPersistenceAdapter;
import com.example.resilient_api.infrastructure.adapters.reportesbootcamp.mapper.BootcampReportMapper;
import com.example.resilient_api.infrastructure.adapters.reportesbootcamp.repository.BootcampReportRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCasesConfig {

	@Bean
	public BootcampReportPersistencePort bootcampReportPersistencePort(BootcampReportRepository bootcampReportRepository,
																								 BootcampReportMapper bootcampReportMapper) {
		return new BootcampReportPersistenceAdapter(bootcampReportRepository, bootcampReportMapper);
	}

	@Bean
	public BootcampReportServicePort bootcampReportServicePort(BootcampReportPersistencePort bootcampReportPersistencePort,
																								AbilityServiceGateway abilityServiceGateway) {
		return new BootcampReportUseCase(bootcampReportPersistencePort, abilityServiceGateway);
	}

	@Bean
	public BootcampEnrollmentServicePort bootcampEnrollmentServicePort(BootcampReportPersistencePort bootcampReportPersistencePort) {
		return new BootcampEnrollmentUseCase(bootcampReportPersistencePort);
	}

}
