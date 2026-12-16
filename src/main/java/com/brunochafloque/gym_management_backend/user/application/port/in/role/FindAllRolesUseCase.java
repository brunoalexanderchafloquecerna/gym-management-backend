package com.brunochafloque.gym_management_backend.user.application.port.in.role;

import com.brunochafloque.gym_management_backend.shared.application.pagination.PageQuery;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import com.brunochafloque.gym_management_backend.user.domain.model.Role;

public interface FindAllRolesUseCase {

  PageResult<Role> findAll(PageQuery pageQuery);
}
