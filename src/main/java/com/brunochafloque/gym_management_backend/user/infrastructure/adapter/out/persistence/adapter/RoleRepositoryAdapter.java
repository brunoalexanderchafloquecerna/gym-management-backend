package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.adapter;

import com.brunochafloque.gym_management_backend.shared.application.pagination.PageQuery;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import com.brunochafloque.gym_management_backend.shared.infrastructure.pagination.SpringPaginationMapper;
import com.brunochafloque.gym_management_backend.user.application.port.out.RoleRepository;
import com.brunochafloque.gym_management_backend.user.application.result.RoleDetailResult;
import com.brunochafloque.gym_management_backend.user.application.result.RoleDetailResult.PermissionDetails;
import com.brunochafloque.gym_management_backend.user.domain.model.Role;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.mapper.RolePersistenceMapper;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.repository.PermissionJpaRepository;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.repository.RoleJpaRepository;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class RoleRepositoryAdapter implements RoleRepository {

  private final RoleJpaRepository roleJpaRepository;

  private final PermissionJpaRepository permissionJpaRepository;

  private final RolePersistenceMapper rolePersistenceMapper;

  public RoleRepositoryAdapter(RoleJpaRepository roleJpaRepository,
      PermissionJpaRepository permissionJpaRepository,
      RolePersistenceMapper rolePersistenceMapper) {
    this.roleJpaRepository = roleJpaRepository;
    this.permissionJpaRepository = permissionJpaRepository;
    this.rolePersistenceMapper = rolePersistenceMapper;
  }

  @Override
  public Role save(Role role) {
    return rolePersistenceMapper.toDomain(
        roleJpaRepository.save(rolePersistenceMapper.toEntity(role)));
  }

  @Override
  public Optional<Role> findById(Long id) {
    return roleJpaRepository.findById(id).map(rolePersistenceMapper::toDomain);
  }

  @Override
  public Optional<Role> findByName(String roleName) {
    return roleJpaRepository.findByName(roleName).map(rolePersistenceMapper::toDomain);
  }

  @Override
  public Optional<RoleDetailResult> findByIdWithPermissionDetails(Long id) {
    return roleJpaRepository.findById(id).map(roleEntity -> {
      Set<PermissionDetails> permissions = roleEntity.getPermissionIds().isEmpty() ? Set.of()
          : permissionJpaRepository.findAllById(roleEntity.getPermissionIds()).stream().map(
                  permissionEntity -> new PermissionDetails(permissionEntity.getId(),
                      permissionEntity.getCode(), permissionEntity.getDescription()))
              .collect(Collectors.toSet());
      return new RoleDetailResult(roleEntity.getId(), roleEntity.getName(),
          roleEntity.getDescription(), permissions);
    });
  }

  @Override
  public PageResult<Role> findAll(PageQuery pageQuery) {
    return SpringPaginationMapper.toPageResult(
        roleJpaRepository.findAll(SpringPaginationMapper.toPageable(pageQuery))
            .map(rolePersistenceMapper::toDomain));
  }

  @Override
  public Set<Role> findAllByIds(Set<Long> ids) {
    if (ids == null || ids.isEmpty()) {
      return Set.of();
    }
    return roleJpaRepository.findAllById(ids).stream().map(rolePersistenceMapper::toDomain)
        .collect(Collectors.toSet());
  }

  @Override
  public boolean existsByName(String name) {
    return roleJpaRepository.existsByName(name);
  }

  @Override
  public void deleteById(Long id) {
    roleJpaRepository.deleteById(id);
  }
}
