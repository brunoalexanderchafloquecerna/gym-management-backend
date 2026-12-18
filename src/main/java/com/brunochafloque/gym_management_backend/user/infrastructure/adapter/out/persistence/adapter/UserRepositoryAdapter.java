package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.adapter;

import com.brunochafloque.gym_management_backend.shared.application.pagination.PageQuery;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import com.brunochafloque.gym_management_backend.shared.infrastructure.pagination.SpringPaginationMapper;
import com.brunochafloque.gym_management_backend.user.application.port.out.UserRepository;
import com.brunochafloque.gym_management_backend.user.application.result.UserDetailResult;
import com.brunochafloque.gym_management_backend.user.application.result.UserDetailResult.RoleDetail;
import com.brunochafloque.gym_management_backend.user.application.result.UserSummaryResult;
import com.brunochafloque.gym_management_backend.user.domain.model.User;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.mapper.UserPersistenceMapper;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.repository.RoleJpaRepository;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.repository.UserJpaRepository;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepositoryAdapter implements UserRepository {

  private final UserJpaRepository userJpaRepository;

  private final RoleJpaRepository roleJpaRepository;

  private final UserPersistenceMapper userPersistenceMapper;

  public UserRepositoryAdapter(UserJpaRepository userJpaRepository,
      RoleJpaRepository roleJpaRepository, UserPersistenceMapper userPersistenceMapper) {
    this.userJpaRepository = userJpaRepository;
    this.roleJpaRepository = roleJpaRepository;
    this.userPersistenceMapper = userPersistenceMapper;
  }

  @Override
  public User save(User user) {
    return userPersistenceMapper.toDomain(
        userJpaRepository.save(userPersistenceMapper.toEntity(user)));
  }

  @Override
  public Optional<User> findById(UUID id) {
    return userJpaRepository.findById(id).map(userPersistenceMapper::toDomain);
  }

  @Override
  public Optional<User> findByEmail(String email) {
    return userJpaRepository.findByEmail(email).map(userPersistenceMapper::toDomain);
  }

  @Override
  public Optional<UserDetailResult> findByIdWithRoleDetails(UUID id) {
    return userJpaRepository.findById(id).map(userEntity -> {
      Set<RoleDetail> roles = userEntity.getRoleIds().isEmpty() ? Set.of()
          : roleJpaRepository.findAllById(userEntity.getRoleIds()).stream().map(
              roleEntity -> new RoleDetail(roleEntity.getId(), roleEntity.getName(),
                  roleEntity.getDescription())).collect(Collectors.toSet());
      return new UserDetailResult(userEntity.getId(), userEntity.getName(),
          userEntity.getUsername(), userEntity.getEmail(), userEntity.isActive(), roles,
          userEntity.getCreatedAt(), userEntity.getUpdatedAt());
    });
  }

  @Override
  public PageResult<UserSummaryResult> findAll(PageQuery pageQuery) {
    return SpringPaginationMapper.toPageResult(
        userJpaRepository.findAllSummaries(SpringPaginationMapper.toPageable(pageQuery)));
  }

  @Override
  public boolean existsByEmail(String email) {
    return userJpaRepository.existsByEmail(email);
  }

  @Override
  public boolean existsByUsername(String username) {
    return userJpaRepository.existsByUsername(username);
  }

  @Override
  public boolean existsByRoleId(Long roleId) {
    return userJpaRepository.existsByRoleIdsContaining(roleId);
  }

  @Override
  public long countActiveUsersByRoleName(String roleName) {
    return userJpaRepository.countActiveUsersByRoleName(roleName);
  }
}
