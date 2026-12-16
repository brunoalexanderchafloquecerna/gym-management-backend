package com.brunochafloque.gym_management_backend.user.infrastructure.configuration;

import com.brunochafloque.gym_management_backend.user.application.validation.PasswordPolicy;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.time.Duration;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@Configuration
@EnableConfigurationProperties(SecurityProperties.class)
public class CryptoConfiguration {

  @Bean
  public PasswordPolicy identityPasswordPolicy(SecurityProperties properties) {
    return new PasswordPolicy(properties.passwordRegex());
  }

  @Bean
  public SecretKey identityJwtSecretKey(SecurityProperties properties) {
    byte[] secretBytes;
    try {
      secretBytes = Base64.getDecoder().decode(properties.jwtSecret());
    } catch (IllegalArgumentException exception) {
      throw new IllegalStateException("identity.security.jwt-secret must be Base64 encoded",
          exception);
    }
    if (secretBytes.length < 32) {
      throw new IllegalStateException(
          "identity.security.jwt-secret must contain at least 32 bytes");
    }
    return new SecretKeySpec(secretBytes, "HmacSHA256");
  }

  @Bean
  public JwtEncoder jwtEncoder(SecretKey identityJwtSecretKey) {
    return new NimbusJwtEncoder(new ImmutableSecret<>(identityJwtSecretKey));
  }

  @Bean
  public JwtDecoder jwtDecoder(SecretKey identityJwtSecretKey,
      SecurityProperties properties) {
    NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(identityJwtSecretKey)
        .macAlgorithm(MacAlgorithm.HS256).build();
    OAuth2TokenValidator<Jwt> issuerValidator = new JwtIssuerValidator(properties.jwtIssuer());
    OAuth2TokenValidator<Jwt> timestampValidator = new JwtTimestampValidator(Duration.ZERO);
    decoder.setJwtValidator(
        new DelegatingOAuth2TokenValidator<>(issuerValidator, timestampValidator));
    return decoder;
  }

  @Bean
  public PasswordEncoder identityPasswordEncoder() {
    return Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
  }
}
