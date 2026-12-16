package com.brunochafloque.gym_management_backend.user.application.port.in.role;

import com.brunochafloque.gym_management_backend.user.domain.model.Role;
import java.util.Set;

public interface FindAllRolesByIdsUseCase {

  Set<Role> findAllByIds(Set<Long> ids);
}
