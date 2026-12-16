package com.brunochafloque.gym_management_backend.user.application.port.out;

import com.brunochafloque.gym_management_backend.user.domain.model.User;
import java.time.LocalDateTime;

public interface TokenProvider {

  String issueAccessToken(User user, LocalDateTime issuedAt, LocalDateTime accessTokenExpiresAt);

  String generateRefreshToken();

  String hashRefreshToken(String refreshToken);

}
