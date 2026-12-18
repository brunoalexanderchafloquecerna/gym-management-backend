package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.mapper;

import com.brunochafloque.gym_management_backend.user.domain.model.Role;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.entity.RoleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface RolePersistenceMapper {

  @Mapping(target = "permissionIds", expression = "java(new java.util.HashSet<>(role.getPermissionsIds()))")
  RoleEntity toEntity(Role role);

  default Role toDomain(RoleEntity roleEntity) {
    return Role.restore(roleEntity.getId(), roleEntity.getName(), roleEntity.getDescription(),
        roleEntity.getPermissionIds());
  }
}
