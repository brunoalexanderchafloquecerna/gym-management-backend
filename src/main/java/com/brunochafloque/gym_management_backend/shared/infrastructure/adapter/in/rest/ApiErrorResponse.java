package com.brunochafloque.gym_management_backend.shared.infrastructure.adapter.in.rest;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.Map;

public record ApiErrorResponse(
    @Schema(description = "HTTP status code", example = "400") int status,
    @Schema(description = "Error code", example = "BAD_REQUEST") String error,
    @Schema(description = "Readable error message", example = "Validation failed") String message,
    @Schema(description = "Request path", example = "/api/v1/payments") String path,
    @Schema(description = "Time when the error occurred", example = "2026-10-27T12:00:00") LocalDateTime timestamp,
    @Schema(description = "Optional field-level validation errors", nullable = true) Map<String, String> details) {

}
