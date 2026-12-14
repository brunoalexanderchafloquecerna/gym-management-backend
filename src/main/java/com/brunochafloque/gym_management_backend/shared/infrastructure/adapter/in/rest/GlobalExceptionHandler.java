package com.brunochafloque.gym_management_backend.shared.infrastructure.adapter.in.rest;

import com.brunochafloque.gym_management_backend.shared.application.exception.ApplicationException;
import com.brunochafloque.gym_management_backend.shared.application.exception.ConflictException;
import com.brunochafloque.gym_management_backend.shared.application.exception.NotFoundException;
import com.brunochafloque.gym_management_backend.shared.application.exception.UnauthorizedException;
import com.brunochafloque.gym_management_backend.shared.domain.exception.DomainException;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.databind.exc.InvalidFormatException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ApiResponse(responseCode = "401", description = "Authentication credentials are invalid or expired.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
  @ExceptionHandler(UnauthorizedException.class)
  public ResponseEntity<ApiErrorResponse> handleUnauthorized(UnauthorizedException ex,
      HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .header(HttpHeaders.WWW_AUTHENTICATE, "Bearer").body(
            new ApiErrorResponse(HttpStatus.UNAUTHORIZED.value(), ex.getCode(), ex.getMessage(),
                request.getRequestURI(), LocalDateTime.now(), null));
  }

  //OWN EXCEPTION
  @ApiResponse(responseCode = "400", description = "Domain validation or state transition failed.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
  @ExceptionHandler(DomainException.class)
  public ResponseEntity<ApiErrorResponse> handleDomainException(DomainException ex,
      HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
        new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(),
            StringUtils.defaultIfBlank(ex.getCode(), HttpStatus.BAD_REQUEST.name()),
            ex.getMessage(), request.getRequestURI(), LocalDateTime.now(), null));
  }

  @ApiResponse(responseCode = "400", description = "Application validation or business rule failed.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
  @ExceptionHandler(ApplicationException.class)
  public ResponseEntity<ApiErrorResponse> handleApplicationException(ApplicationException ex,
      HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
        new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(),
            StringUtils.defaultIfBlank(ex.getCode(), HttpStatus.BAD_REQUEST.name()),
            ex.getMessage(), request.getRequestURI(), LocalDateTime.now(), null));
  }

  @ApiResponse(responseCode = "400", description = "A required request header is missing.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
  @ExceptionHandler(MissingRequestHeaderException.class)
  public ResponseEntity<ApiErrorResponse> handleMissingRequestHeaderException(
      MissingRequestHeaderException ex, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
        new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.name(),
            ex.getMessage(), request.getRequestURI(), LocalDateTime.now(), null));
  }

  @ApiResponse(responseCode = "409", description = "Request conflicts with an existing resource or idempotency key.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
  @ExceptionHandler(ConflictException.class)
  public ResponseEntity<ApiErrorResponse> handleConflictException(ConflictException ex,
      HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.CONFLICT).body(
        new ApiErrorResponse(HttpStatus.CONFLICT.value(),
            StringUtils.defaultIfBlank(ex.getCode(), HttpStatus.CONFLICT.name()), ex.getMessage(),
            request.getRequestURI(), LocalDateTime.now(), null));
  }

  @ApiResponse(responseCode = "404", description = "Requested resource was not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<ApiErrorResponse> handleNotFoundException(NotFoundException ex,
      HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
        new ApiErrorResponse(HttpStatus.NOT_FOUND.value(),
            StringUtils.defaultIfBlank(ex.getCode(), HttpStatus.NOT_FOUND.name()), ex.getMessage(),
            request.getRequestURI(), LocalDateTime.now(), null));
  }

  //GENERIC EXCEPTIONS
  @ApiResponse(responseCode = "400", description = "An argument has an invalid value.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ApiErrorResponse> handleIllegalArgument(IllegalArgumentException ex,
      HttpServletRequest request) {
    return ResponseEntity.badRequest().body(
        new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.name(),
            ex.getMessage(), request.getRequestURI(), LocalDateTime.now(), null));
  }

  @ApiResponse(responseCode = "400", description = "One or more request fields failed validation; details contains field messages.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex,
      HttpServletRequest request) {
    Map<String, String> details = new HashMap<>();
    ex.getBindingResult().getFieldErrors()
        .forEach(fieldError -> details.put(fieldError.getField(), fieldError.getDefaultMessage()));

    return ResponseEntity.badRequest().body(
        new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.name(),
            "Validation failed", request.getRequestURI(), LocalDateTime.now(), details));
  }

  @ApiResponse(responseCode = "400", description = "One or more request parameters failed validation.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ApiErrorResponse> handleConstraintViolation(ConstraintViolationException ex,
      HttpServletRequest request) {
    Map<String, String> details = new HashMap<>();
    ex.getConstraintViolations().forEach(
        violation -> details.put(violation.getPropertyPath().toString(), violation.getMessage()));

    return ResponseEntity.badRequest().body(
        new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.name(),
            "Validation failed", request.getRequestURI(), LocalDateTime.now(), details));
  }

  @ApiResponse(responseCode = "400", description = "Request JSON is malformed or contains an unsupported enum value; details may list allowed enum values.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiErrorResponse> handleHttpMessageNotReadable(
      HttpMessageNotReadableException ex, HttpServletRequest request) {
    Map<String, String> details = new HashMap<>();
    if (ex.getCause() instanceof InvalidFormatException invalidFormatException) {
      if (invalidFormatException.getTargetType().isEnum()) {
        invalidFormatException.getPath().forEach(reference -> {
          String allowedValues = Arrays.toString(
              invalidFormatException.getTargetType().getEnumConstants());
          details.put(reference.getPropertyName(),
              "Invalid value, the allowed values are: " + allowedValues);
        });
        return ResponseEntity.badRequest().body(
            new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.name(),
                "Validation failed", request.getRequestURI(), LocalDateTime.now(), details));
      }
    }
    return ResponseEntity.badRequest().body(
        new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.name(),
            "The JSON request body is unreadable or poorly formatted", request.getRequestURI(),
            LocalDateTime.now(), null));
  }

  @ApiResponse(responseCode = "400", description = "A path, query, or header parameter has an invalid type or format; details contains the expected type.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ApiErrorResponse> handleMethodArgumentTypeMismatch(
      MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
    Map<String, String> details = new HashMap<>();
    details.put(ex.getName(), "Expected type: %s".formatted(
        ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "different"));
    return ResponseEntity.badRequest().body(
        new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.name(),
            "Method argument type mismatch", request.getRequestURI(), LocalDateTime.now(),
            details));
  }

  @ApiResponse(responseCode = "405", description = "HTTP method is not supported for this endpoint.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<ApiErrorResponse> handleHttpRequestMethodNotSupported(
      HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(
        new ApiErrorResponse(HttpStatus.METHOD_NOT_ALLOWED.value(),
            HttpStatus.METHOD_NOT_ALLOWED.name(), "The requested method is not supported",
            request.getRequestURI(), LocalDateTime.now(), null));
  }

  @ApiResponse(responseCode = "404", description = "The requested route does not exist.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<ApiErrorResponse> handleNoResourceFound(NoResourceFoundException ex,
      HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
        new ApiErrorResponse(HttpStatus.NOT_FOUND.value(),
            StringUtils.defaultIfBlank(ex.getBody().getDetail(), HttpStatus.NOT_FOUND.name()),
            "The requested resource was not found", request.getRequestURI(), LocalDateTime.now(),
            null));
  }

  //DB EXCEPTION
  @ApiResponse(responseCode = "409", description = "A database constraint rejected the request.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ApiErrorResponse> handleDataIntegrityViolation(
      DataIntegrityViolationException ex, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.CONFLICT).body(
        new ApiErrorResponse(HttpStatus.CONFLICT.value(),
            StringUtils.defaultIfBlank(ex.getMessage(), HttpStatus.CONFLICT.name()),
            "Data integrity violation occurred", request.getRequestURI(), LocalDateTime.now(),
            null));
  }

  //OTHER UNFORESEEN EXCEPTIONS
  @ApiResponse(responseCode = "500", description = "Unexpected server error.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {
    log.error("An unexpected error occurred", ex);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
        new ApiErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(),
            HttpStatus.INTERNAL_SERVER_ERROR.name(), "An unexpected error occurred",
            request.getRequestURI(), LocalDateTime.now(), null));
  }
}
