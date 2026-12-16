package com.brunochafloque.gym_management_backend.user.application.result;

import java.time.LocalDateTime;

public record AuthenticationResult(String accessToken, String refreshToken,
                                   LocalDateTime accessTokenExpiresAt,
                                   LocalDateTime refreshTokenExpiresAt) {

}
