package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.mapper;

import com.brunochafloque.gym_management_backend.user.application.command.CreateUserCommand;
import com.brunochafloque.gym_management_backend.user.application.command.UpdateUserInformationCommand;
import com.brunochafloque.gym_management_backend.user.domain.model.User;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request.CreateUserRequest;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request.UpdateUserInformationRequest;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.response.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface UserResponseMapper {

  @Mapping(target = "roleIds", expression = "java(new java.util.HashSet<>(user.getRoleIds()))")
  UserResponse toResponse(User user);

  CreateUserCommand toCreateUserCommand(CreateUserRequest createUserRequest);

  UpdateUserInformationCommand toUpdateUserInformationCommand(
      UpdateUserInformationRequest updateUserInformationRequest);
}
