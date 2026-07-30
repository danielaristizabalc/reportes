package com.example.resilient_api.infrastructure.adapters.abilityserviceadapter.dto;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties("ability-service")
public class AbilityServiceProperties {
    private String baseUrl;
    private String timeout;
}