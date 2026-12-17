package com.brunochafloque.gym_management_backend.shared.infrastructure.adapter.out.persistence;

import com.brunochafloque.gym_management_backend.shared.application.port.out.CurrentUserProvider;
import java.util.UUID;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

  @Bean
  public AuditorAware<UUID> auditorProvider(CurrentUserProvider currentUserProvider) {
    return currentUserProvider::findCurrentUserId;
  }
}
