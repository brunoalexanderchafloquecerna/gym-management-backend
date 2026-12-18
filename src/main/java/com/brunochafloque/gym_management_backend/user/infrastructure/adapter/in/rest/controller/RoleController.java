package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.controller;

import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import com.brunochafloque.gym_management_backend.shared.infrastructure.adapter.in.rest.PagedResponse;
import com.brunochafloque.gym_management_backend.shared.infrastructure.pagination.SpringPaginationMapper;
import com.brunochafloque.gym_management_backend.user.application.port.in.role.CreateRoleUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.role.DeleteRoleUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.role.FindAllRolesUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.role.FindRoleWithPermissionDetailsByIdUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.role.UpdateRoleUseCase;
import com.brunochafloque.gym_management_backend.user.application.result.RoleDetailResult;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request.RoleRequest;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.response.RoleResponse;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.mapper.RoleResponseMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
@Tag(name = "Roles", description = "Roles management endpoints")
public class RoleController {

  private final CreateRoleUseCase createRoleUseCase;

  private final FindAllRolesUseCase findAllRolesUseCase;

  private final FindRoleWithPermissionDetailsByIdUseCase findRoleWithPermissionDetailsByIdUseCase;

  private final UpdateRoleUseCase updateRoleUseCase;

  private final DeleteRoleUseCase deleteRoleUseCase;

  private final RoleResponseMapper roleResponseMapper;

  @PostMapping
  @Operation(summary = "Create new role", description = "Create a new role with system permissions.")
  @ApiResponse(responseCode = "201", description = "New role created.")
  public ResponseEntity<RoleResponse> create(@Valid @RequestBody RoleRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(roleResponseMapper.toResponse(
        createRoleUseCase.create(roleResponseMapper.toRoleCommand(request))));
  }

  @GetMapping
  @Operation(summary = "Paginated list of roles", description = "Returns roles in a page.")
  @ApiResponse(responseCode = "200", description = "Page of roles returned.")
  public ResponseEntity<PagedResponse<RoleResponse>> findAll(
      @ParameterObject @PageableDefault(sort = "name", direction = Direction.ASC) Pageable pageable) {
    PageResult<RoleResponse> page = findAllRolesUseCase.findAll(
        SpringPaginationMapper.toPageQuery(pageable)).map(roleResponseMapper::toResponse);
    return ResponseEntity.ok(PagedResponse.from(page));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get a role with details", description = "Returns a role by ID.")
  @ApiResponse(responseCode = "200", description = "Role found.")
  public ResponseEntity<RoleDetailResult> findByIdWithDetails(
      @Parameter(description = "Role ID", required = true) @PathVariable Long id) {
    return ResponseEntity.ok(
        findRoleWithPermissionDetailsByIdUseCase.findWithPermissionDetailsById(id));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Update a role", description = "Update a role.")
  @ApiResponse(responseCode = "200", description = "Role updated.")
  public ResponseEntity<RoleResponse> update(
      @Parameter(description = "Role ID", required = true) @PathVariable Long id,
      @Valid @RequestBody RoleRequest request) {
    return ResponseEntity.ok(roleResponseMapper.toResponse(
        updateRoleUseCase.update(id, roleResponseMapper.toRoleCommand(request))));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete a role", description = "Delete a role.")
  @ApiResponse(responseCode = "204", description = "Role deleted.")
  public ResponseEntity<Void> delete(
      @Parameter(description = "Role ID", required = true) @PathVariable Long id) {
    deleteRoleUseCase.delete(id);
    return ResponseEntity.noContent().build();
  }
}
