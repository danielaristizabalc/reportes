package com.example.resilient_api.infrastructure.adapters.reportesbootcamp.repository;

import com.example.resilient_api.infrastructure.adapters.reportesbootcamp.entity.BootcampReportDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface BootcampReportRepository extends ReactiveMongoRepository<BootcampReportDocument, String> {
	Mono<BootcampReportDocument> findByBootcampId(Long bootcampId);
	Mono<BootcampReportDocument> findFirstByOrderByCantidadPersonasInscritasDesc();
}