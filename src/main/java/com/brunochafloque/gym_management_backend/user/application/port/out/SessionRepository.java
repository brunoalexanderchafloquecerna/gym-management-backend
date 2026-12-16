package com.brunochafloque.gym_management_backend.user.application.port.out;

import com.brunochafloque.gym_management_backend.user.domain.model.Session;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SessionRepository {

  Session save(Session session);

  Optional<Session> findByRefreshTokenHash(String refreshTokenHash);

  List<Session> findActiveByUserId(UUID userId);
}
