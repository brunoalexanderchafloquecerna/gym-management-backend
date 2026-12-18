package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.adapter;

import com.brunochafloque.gym_management_backend.user.application.port.out.PermissionRepository;
import com.brunochafloque.gym_management_backend.user.domain.model.Permission;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.mapper.PermissionPersistenceMapper;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.repository.PermissionJpaRepository;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
public class PermissionRepositoryAdapter implements PermissionRepository {

  private final PermissionJpaRepository permissionJpaRepository;

  private final PermissionPersistenceMapper permissionPersistenceMapper;

  public PermissionRepositoryAdapter(PermissionJpaRepository permissionJpaRepository,
      PermissionPersistenceMapper permissionPersistenceMapper) {
    this.permissionJpaRepository = permissionJpaRepository;
    this.permissionPersistenceMapper = permissionPersistenceMapper;
  }

  @Override
  public Permission save(Permission permission) {
    return permissionPersistenceMapper.toDomain(
        permissionJpaRepository.save(permissionPersistenceMapper.toEntity(permission)));
  }

  @Override
  public List<Permission> findAll() {
    return permissionJpaRepository.findAll(Sort.by(Sort.Direction.ASC, "code")).stream()
        .map(permissionPersistenceMapper::toDomain).toList();
  }

  @Override
  public Set<Permission> findAllByIdIn(Set<Long> ids) {
    if (ids == null || ids.isEmpty()) {
      return Set.of();
    }
    return permissionJpaRepository.findAllById(ids).stream()
        .map(permissionPersistenceMapper::toDomain).collect(Collectors.toSet());
  }

  @Override
  public boolean existsByCode(String code) {
    return permissionJpaRepository.existsByCode(code);
  }
}
