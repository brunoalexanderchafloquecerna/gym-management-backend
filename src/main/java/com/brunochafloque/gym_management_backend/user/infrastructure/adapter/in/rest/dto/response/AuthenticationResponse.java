package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record AuthenticationResponse(
    @Schema(description = "Signed JWT used as a bearer access token") String access_token,
    @Schema(description = "Authorization scheme") String token_type,
    @Schema(description = "Access token expiration timestamp") LocalDateTime access_token_expires_at,
    @Schema(description = "Refresh session expiration timestamp") LocalDateTime refresh_token_expires_at) {

}