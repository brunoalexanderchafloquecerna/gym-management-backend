package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.adapter;

import com.brunochafloque.gym_management_backend.user.application.port.out.SessionRepository;
import com.brunochafloque.gym_management_backend.user.domain.model.Session;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.mapper.SessionPersistenceMapper;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.repository.SessionJpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class SessionRepositoryAdapter implements SessionRepository {

  private final SessionJpaRepository sessionJpaRepository;

  private final SessionPersistenceMapper sessionPersistenceMapper;

  public SessionRepositoryAdapter(SessionJpaRepository sessionJpaRepository,
      SessionPersistenceMapper sessionPersistenceMapper) {
    this.sessionJpaRepository = sessionJpaRepository;
    this.sessionPersistenceMapper = sessionPersistenceMapper;
  }

  @Override
  public Session save(Session session) {
    return sessionPersistenceMapper.toDomain(
        sessionJpaRepository.save(sessionPersistenceMapper.toEntity(session)));
  }

  @Override
  public Optional<Session> findByRefreshTokenHash(String refreshTokenHash) {
    return sessionJpaRepository.findByRefreshTokenHash(refreshTokenHash)
        .map(sessionPersistenceMapper::toDomain);
  }

  @Override
  public List<Session> findActiveByUserId(UUID userId) {
    return sessionJpaRepository.findByUserIdAndRevokedAtIsNull(userId).stream()
        .map(sessionPersistenceMapper::toDomain).toList();
  }
}
