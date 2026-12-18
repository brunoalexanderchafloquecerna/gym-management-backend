package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.repository;

import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.entity.SessionEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionJpaRepository extends JpaRepository<SessionEntity, Long> {

  Optional<SessionEntity> findByRefreshTokenHash(String refreshTokenHash);

  List<SessionEntity> findByUserIdAndRevokedAtIsNull(UUID userId);
}
