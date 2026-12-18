package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.mapper;

import com.brunochafloque.gym_management_backend.user.domain.model.User;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface UserPersistenceMapper {

  @Mapping(target = "roleIds", expression = "java(new java.util.HashSet<>(user.getRoleIds()))")
  UserEntity toEntity(User user);

  default User toDomain(UserEntity userEntity) {
    return User.restore(userEntity.getId(), userEntity.getName(), userEntity.getUsername(),
        userEntity.getEmail(), userEntity.getPasswordHash(), userEntity.isActive(),
        userEntity.getRoleIds(), userEntity.getRecordedBy(), userEntity.getCreatedAt(),
        userEntity.getUpdatedAt());
  }
}
