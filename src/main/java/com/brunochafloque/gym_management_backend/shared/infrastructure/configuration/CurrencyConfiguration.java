package com.brunochafloque.gym_management_backend.shared.infrastructure.configuration;

import com.brunochafloque.gym_management_backend.shared.application.configuration.CurrencySettings;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(CurrencySettings.class)
public class CurrencyConfiguration {

}
