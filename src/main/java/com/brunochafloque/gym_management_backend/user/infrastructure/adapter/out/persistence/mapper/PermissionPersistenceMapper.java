package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.mapper;

import com.brunochafloque.gym_management_backend.user.domain.model.Permission;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.entity.PermissionEntity;
import org.mapstruct.Mapper;

@Mapper
public interface PermissionPersistenceMapper {

  PermissionEntity toEntity(Permission permission);

  default Permission toDomain(PermissionEntity permissionEntity) {
    return Permission.restore(permissionEntity.getId(), permissionEntity.getCode(),
        permissionEntity.getDescription());
  }
}
