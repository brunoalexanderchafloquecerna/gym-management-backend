package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.controller;

import com.brunochafloque.gym_management_backend.user.application.port.in.session.AuthenticateUserUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.session.LogoutSessionUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.session.RefreshSessionUseCase;
import com.brunochafloque.gym_management_backend.user.application.result.AuthenticationResult;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request.LoginRequest;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.response.AuthenticationResponse;
import com.brunochafloque.gym_management_backend.user.infrastructure.configuration.SecurityProperties;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Auth management endpoints")
public class AuthController {

  private static final String REFRESH_COOKIE_PATH = "/api/v1/auth/refresh";

  private final AuthenticateUserUseCase authenticateUserUseCase;

  private final LogoutSessionUseCase logoutSessionUseCase;

  private final RefreshSessionUseCase refreshSessionUseCase;

  private final SecurityProperties securityProperties;

  @PostMapping("/login")
  @SecurityRequirements
  @Operation(summary = "Log in", description = "Authenticates the account and returns an access token. The refresh token is set as an HttpOnly cookie.")
  @ApiResponse(responseCode = "200", description = "Authentication succeeded.")
  public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody LoginRequest request) {
    return authenticationResponse(
        authenticateUserUseCase.authenticate(request.email(), request.password()));
  }

  @PostMapping("/refresh")
  @SecurityRequirements(@SecurityRequirement(name = "refreshCookie"))
  @Operation(summary = "Refresh the access token", description = "Rotates the refresh token cookie and issues a new access token.")
  @ApiResponse(responseCode = "200", description = "Tokens refreshed successfully.")
  public ResponseEntity<AuthenticationResponse> refresh(
      @Parameter(hidden = true) HttpServletRequest request) {
    return authenticationResponse(refreshSessionUseCase.refresh(readRefreshToken(request)));
  }

  @PostMapping("/logout")
  @SecurityRequirements(@SecurityRequirement(name = "refreshCookie"))
  @Operation(summary = "Log out", description = "Revokes the refresh session from the cookie and expires the cookie.")
  @ApiResponse(responseCode = "204", description = "Session revoked and refresh cookie cleared.")
  public ResponseEntity<Void> logout(@Parameter(hidden = true) HttpServletRequest request) {
    logoutSessionUseCase.logout(readRefreshToken(request));
    return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, expiredRefreshCookie())
        .build();
  }

  private ResponseEntity<AuthenticationResponse> authenticationResponse(
      AuthenticationResult authenticate) {
    long cookieMaxAge = Math.max(0,
        Duration.between(LocalDateTime.now(ZoneOffset.UTC), authenticate.refreshTokenExpiresAt())
            .getSeconds());
    ResponseCookie refreshCookie = ResponseCookie.from(securityProperties.refreshCookieName(),
            authenticate.refreshToken()).httpOnly(true).secure(securityProperties.refreshCookieSecure())
        .sameSite(securityProperties.refreshCookieSameSite()).path(REFRESH_COOKIE_PATH)
        .maxAge(cookieMaxAge).build();
    AuthenticationResponse body = new AuthenticationResponse(authenticate.accessToken(), "Bearer",
        authenticate.accessTokenExpiresAt(), authenticate.refreshTokenExpiresAt());
    return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, refreshCookie.toString()).body(body);
  }

  private String readRefreshToken(HttpServletRequest request) {
    Cookie[] cookies = request.getCookies();
    if (cookies == null) {
      return null;
    }
    for (Cookie cookie : cookies) {
      if (securityProperties.refreshCookieName().equals(cookie.getName())) {
        return cookie.getValue();
      }
    }
    return null;
  }

  private String expiredRefreshCookie() {
    return ResponseCookie.from(securityProperties.refreshCookieName(), "").httpOnly(true)
        .secure(securityProperties.refreshCookieSecure())
        .sameSite(securityProperties.refreshCookieSameSite()).path(REFRESH_COOKIE_PATH).maxAge(0)
        .build().toString();
  }
}
