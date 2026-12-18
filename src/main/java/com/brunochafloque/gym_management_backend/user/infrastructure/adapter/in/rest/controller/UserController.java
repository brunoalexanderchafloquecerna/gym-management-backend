package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.controller;

import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import com.brunochafloque.gym_management_backend.shared.infrastructure.adapter.in.rest.PagedResponse;
import com.brunochafloque.gym_management_backend.shared.infrastructure.pagination.SpringPaginationMapper;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.CreateUserUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.FindAllUsersUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.FindUserWithRoleDetailsByIdUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.ToggleUserStatusUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.UpdateUserInformationUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.UpdateUserPasswordUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.UpdateUserRolesUseCase;
import com.brunochafloque.gym_management_backend.user.application.result.UserDetailResult;
import com.brunochafloque.gym_management_backend.user.application.result.UserSummaryResult;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request.ChangeOwnPasswordRequest;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request.ChangeRolesRequest;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request.CreateUserRequest;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request.ResetPasswordRequest;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request.UpdateUserInformationRequest;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.response.UserResponse;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.mapper.UserResponseMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Users management endpoints")
public class UserController {

  private final CreateUserUseCase createUserUseCase;

  private final FindAllUsersUseCase findAllUsersUseCase;

  private final FindUserWithRoleDetailsByIdUseCase findUserWithRoleDetailsByIdUseCase;

  private final UpdateUserInformationUseCase updateUserInformationUseCase;

  private final UpdateUserRolesUseCase updateUserRolesUseCase;

  private final UpdateUserPasswordUseCase updateUserPasswordUseCase;

  private final ToggleUserStatusUseCase toggleUserStatusUseCase;

  private final UserResponseMapper userResponseMapper;

  @PostMapping
  @Operation(summary = "Create new user", description = "Create a new user.")
  @ApiResponse(responseCode = "201", description = "New user created.")
  public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(userResponseMapper.toResponse(
        createUserUseCase.create(userResponseMapper.toCreateUserCommand(request))));
  }

  @GetMapping
  @Operation(summary = "Paginated list of users", description = "Returns users in a page.")
  @ApiResponse(responseCode = "200", description = "Page of users returned.")
  public ResponseEntity<PagedResponse<UserSummaryResult>> findAll(
      @ParameterObject @PageableDefault(sort = "name", direction = Direction.ASC) Pageable pageable) {
    PageResult<UserSummaryResult> page = findAllUsersUseCase.findAll(
        SpringPaginationMapper.toPageQuery(pageable));
    return ResponseEntity.ok(PagedResponse.from(page));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get a user with details", description = "Returns a user by ID.")
  @ApiResponse(responseCode = "200", description = "User found.")
  public ResponseEntity<UserDetailResult> findByIdWithDetails(
      @Parameter(description = "Role ID", required = true) @PathVariable UUID id) {
    return ResponseEntity.ok(findUserWithRoleDetailsByIdUseCase.findWithRoleDetailsById(id));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Activate a system account", description = "Enables a system account.")
  @ApiResponse(responseCode = "200", description = "System account activated.")
  public ResponseEntity<UserResponse> updateInformation(
      @Parameter(description = "UUID of the account to activate", required = true) @PathVariable UUID id,
      @Valid @RequestBody UpdateUserInformationRequest request) {
    return ResponseEntity.ok(userResponseMapper.toResponse(
        updateUserInformationUseCase.updateInformation(id,
            userResponseMapper.toUpdateUserInformationCommand(request))));
  }

  @PutMapping("/{id}/activate")
  @Operation(summary = "Activate a system account", description = "Enables a system account.")
  @ApiResponse(responseCode = "200", description = "System account activated.")
  public ResponseEntity<UserResponse> activate(
      @Parameter(description = "UUID of the account to activate", required = true) @PathVariable UUID id) {
    return ResponseEntity.ok(userResponseMapper.toResponse(toggleUserStatusUseCase.activate(id)));
  }

  @PutMapping("/{id}/deactivate")
  @Operation(summary = "Deactivate a system account", description = "Disables the account and revokes all its refresh sessions.")
  @ApiResponse(responseCode = "200", description = "System account deactivated.")
  public ResponseEntity<UserResponse> deactivate(
      @Parameter(description = "UUID of the account to deactivate", required = true) @PathVariable UUID id) {
    return ResponseEntity.ok(userResponseMapper.toResponse(toggleUserStatusUseCase.deactivate(id)));
  }

  @PutMapping("/{id}/password-reset")
  @Operation(summary = "Reset a system account password as an administrator", description = "Sets a new password and revokes all refresh sessions for the account.")
  @ApiResponse(responseCode = "204", description = "Password reset and refresh sessions revoked.")
  public ResponseEntity<Void> resetPassword(
      @Parameter(description = "UUID of the account to reset", required = true) @PathVariable UUID id,
      @Valid @RequestBody ResetPasswordRequest request) {
    updateUserPasswordUseCase.resetPassword(id, request.newPassword());
    return ResponseEntity.noContent().build();
  }

  @PutMapping("/password")
  @Operation(summary = "Change your password", description = "Uses the account UUID from the access token and requires the current password. All refresh sessions are revoked afterwards.")
  @ApiResponse(responseCode = "204", description = "Password changed and refresh sessions revoked.")
  public ResponseEntity<Void> changeOwnPassword(
      @Valid @RequestBody ChangeOwnPasswordRequest request) {
    updateUserPasswordUseCase.changeOwnPassword(request.currentPassword(), request.newPassword());
    return ResponseEntity.noContent().build();
  }

  @PutMapping("/{id}/roles")
  @Operation(summary = "Change a system account roles", description = "Assigns the supplied roles to the system account.")
  @ApiResponse(responseCode = "200", description = "System account roles changed.")
  public ResponseEntity<UserResponse> changeRoles(
      @Parameter(description = "UUID of the account to update", required = true) @PathVariable UUID id,
      @Valid @RequestBody ChangeRolesRequest request) {
    return ResponseEntity.ok(
        userResponseMapper.toResponse(updateUserRolesUseCase.updateRoles(id, request.roleIds())));
  }
}
