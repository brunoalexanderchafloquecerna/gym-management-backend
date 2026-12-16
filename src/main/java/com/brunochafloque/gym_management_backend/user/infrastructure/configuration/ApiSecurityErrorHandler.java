package com.brunochafloque.gym_management_backend.user.infrastructure.configuration;

import com.brunochafloque.gym_management_backend.shared.infrastructure.adapter.in.rest.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class ApiSecurityErrorHandler implements AuthenticationEntryPoint,
    AccessDeniedHandler {

  private final ObjectMapper objectMapper;

  public ApiSecurityErrorHandler(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  @Override
  public void commence(@NonNull HttpServletRequest request, HttpServletResponse response,
      @NonNull AuthenticationException exception) throws IOException {
    response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
    writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "UNAUTHORIZED",
        "Authentication is required or the access token is invalid", request);
  }

  @Override
  public void handle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
      @NonNull AccessDeniedException exception) throws IOException {
    writeError(response, HttpServletResponse.SC_FORBIDDEN, "FORBIDDEN",
        "You are not allowed to perform this operation", request);
  }

  private void writeError(HttpServletResponse response, int status, String error, String message,
      HttpServletRequest request) throws IOException {
    response.setStatus(status);
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    objectMapper.writeValue(response.getOutputStream(),
        new ApiErrorResponse(status, error, message, request.getRequestURI(), LocalDateTime.now(),
            null));
  }
}
