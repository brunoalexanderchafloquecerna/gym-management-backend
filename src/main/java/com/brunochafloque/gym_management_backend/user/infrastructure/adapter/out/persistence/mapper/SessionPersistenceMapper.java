package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.mapper;

import com.brunochafloque.gym_management_backend.user.domain.model.Session;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.entity.SessionEntity;
import org.mapstruct.Mapper;

@Mapper
public interface SessionPersistenceMapper {

  SessionEntity toEntity(Session session);

  default Session toDomain(SessionEntity sessionEntity) {
    return Session.restore(sessionEntity.getId(), sessionEntity.getUserId(),
        sessionEntity.getRefreshTokenHash(), sessionEntity.getRefreshTokenExpiresAt(),
        sessionEntity.getRevokedAt(), sessionEntity.getLastUsedAt(), sessionEntity.getCreatedAt());
  }
}
