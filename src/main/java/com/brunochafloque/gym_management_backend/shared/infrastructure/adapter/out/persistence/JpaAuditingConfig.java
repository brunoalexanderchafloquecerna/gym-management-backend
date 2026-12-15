package com.brunochafloque.gym_management_backend.shared.infrastructure.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

  @Bean
  public AuditorAware<UUID> auditorProvider() {
    return () -> {
      Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

      if (authentication == null || !authentication.isAuthenticated()
          || authentication instanceof AnonymousAuthenticationToken) {
        return Optional.empty();
      }

      // Adapta esta parte según cómo guardes el UUID en tu principal/JWT:
      // Ejemplo A: Si tu principal es un objeto UserDetails personalizado con getId()
      //CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
      //return Optional.of(userDetails.getId());

      // Ejemplo B: Si el subject (name) del JWT es directamente el UUID en String
      // return Optional.of(UUID.fromString(authentication.getName()));
      return Optional.empty(); //borrar
    };
  }
}
