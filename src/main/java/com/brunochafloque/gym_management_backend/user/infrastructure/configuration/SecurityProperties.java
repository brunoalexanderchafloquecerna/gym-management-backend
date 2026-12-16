package com.brunochafloque.gym_management_backend.user.infrastructure.configuration;

import com.brunochafloque.gym_management_backend.user.application.port.out.TokenLifetimes;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("identity.security")
public record SecurityProperties(Duration accessTokenLifetime,
                                 Duration refreshTokenLifetime,
                                 String jwtIssuer,
                                 String jwtSecret,
                                 String refreshCookieName,
                                 boolean refreshCookieSecure,
                                 String refreshCookieSameSite,
                                 List<String> allowedOrigins,
                                 String passwordRegex) implements TokenLifetimes {

  public SecurityProperties {
    if (accessTokenLifetime == null || accessTokenLifetime.isZero()
        || accessTokenLifetime.isNegative()) {
      throw new IllegalArgumentException("Access token lifetime must be positive");
    }
    if (refreshTokenLifetime == null || refreshTokenLifetime.isZero()
        || refreshTokenLifetime.isNegative()) {
      throw new IllegalArgumentException("Refresh token lifetime must be positive");
    }
    if (jwtIssuer == null || jwtIssuer.isBlank() || jwtSecret == null || jwtSecret.isBlank()
        || refreshCookieName == null || refreshCookieName.isBlank() || refreshCookieSameSite == null
        || !List.of("Strict", "Lax", "None").contains(refreshCookieSameSite)) {
      throw new IllegalArgumentException("Identity security settings must not be blank");
    }
    if ("None".equals(refreshCookieSameSite) && !refreshCookieSecure) {
      throw new IllegalArgumentException("SameSite=None requires secure refresh cookies");
    }
    allowedOrigins = allowedOrigins == null ? List.of() : List.copyOf(allowedOrigins);
    if (passwordRegex == null || passwordRegex.isBlank()) {
      throw new IllegalArgumentException("Identity password regex must not be blank");
    }
  }
}
