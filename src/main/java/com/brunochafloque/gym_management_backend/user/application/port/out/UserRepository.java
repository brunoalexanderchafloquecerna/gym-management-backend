package com.brunochafloque.gym_management_backend.user.application.port.out;

import com.brunochafloque.gym_management_backend.shared.application.pagination.PageQuery;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import com.brunochafloque.gym_management_backend.user.domain.model.User;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

  User save(User user);

  Optional<User> findById(UUID id);

  Optional<User> findByIdWithRoles(UUID id);

  Optional<User> findByEmail(String email);

  PageResult<User> findAll(PageQuery pageQuery);

  boolean existsByEmail(String email);

  boolean existsByUsername(String username);

  boolean existsByRoleId(Long roleId);

  int countActiveUsersByRoleName(String roleName);

  void deletedById(UUID id);
}
