package com.brunochafloque.gym_management_backend.user.application.port.in.user;

import com.brunochafloque.gym_management_backend.shared.application.pagination.PageQuery;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import com.brunochafloque.gym_management_backend.user.domain.model.User;

public interface FindAllUsersUseCase {

  PageResult<User> findAll(PageQuery pageQuery);
}
