package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.security;

import com.brunochafloque.gym_management_backend.user.application.port.out.TokenProvider;
import com.brunochafloque.gym_management_backend.user.application.result.UserAuthResult;
import com.brunochafloque.gym_management_backend.user.domain.model.User;
import com.brunochafloque.gym_management_backend.user.infrastructure.configuration.SecurityProperties;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

@Component
public class SpringTokenProvider implements TokenProvider {

  private final JwtEncoder jwtEncoder;

  private final SecurityProperties properties;

  private final SecureRandom secureRandom = new SecureRandom();

  public SpringTokenProvider(JwtEncoder jwtEncoder, SecurityProperties properties) {
    this.jwtEncoder = jwtEncoder;
    this.properties = properties;
  }

  @Override
  public String issueAccessToken(UserAuthResult user, LocalDateTime issuedAt,
      LocalDateTime accessTokenExpiresAt) {
    JwtClaimsSet claims = JwtClaimsSet.builder()
        .issuer(properties.jwtIssuer())
        .subject(user.id().toString())
        .issuedAt(issuedAt.toInstant(ZoneOffset.UTC))
        .expiresAt(accessTokenExpiresAt.toInstant(ZoneOffset.UTC))
        .id(UUID.randomUUID().toString())
        .claim("name", user.name())
        .claim("username", user.username())
        .claim("email", user.email())
        .claim("roles", user.roleNames())
        .claim("permissions", user.permissionCodes())
        .build();
    JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
    return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
  }

  @Override
  public String generateRefreshToken() {
    byte[] randomBytes = new byte[32];
    secureRandom.nextBytes(randomBytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
  }

  @Override
  public String hashRefreshToken(String refreshToken) {
    if (refreshToken == null || refreshToken.isBlank()) {
      return "";
    }
    try {
      byte[] hash = MessageDigest.getInstance("SHA-256")
          .digest(refreshToken.getBytes(StandardCharsets.UTF_8));
      return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("SHA-256 is not available", exception);
    }
  }
}
