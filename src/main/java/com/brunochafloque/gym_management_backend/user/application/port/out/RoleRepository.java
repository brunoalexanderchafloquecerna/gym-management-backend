package com.brunochafloque.gym_management_backend.user.application.port.out;

import com.brunochafloque.gym_management_backend.shared.application.pagination.PageQuery;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import com.brunochafloque.gym_management_backend.user.application.result.RoleDetailResult;
import com.brunochafloque.gym_management_backend.user.domain.model.Role;
import java.util.Optional;
import java.util.Set;

public interface RoleRepository {

  Role save(Role role);

  Optional<Role> findById(Long id);

  Optional<Role> findByName(String superAdmin);

  Optional<RoleDetailResult> findByIdWithPermissionDetails(Long id);

  PageResult<Role> findAll(PageQuery pageQuery);

  Set<Role> findAllByIds(Set<Long> ids);

  boolean existsByName(String name);

  void deleteById(Long id);
}
