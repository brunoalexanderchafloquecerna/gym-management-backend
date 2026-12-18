package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.controller;

import com.brunochafloque.gym_management_backend.user.application.port.in.permission.FindAllPermissionsUseCase;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.response.PermissionResponse;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.mapper.PermissionResponseMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
@Tag(name = "Permissions", description = "Permissions management endpoints")
public class PermissionController {

  private final FindAllPermissionsUseCase findAllPermissionsUseCase;

  private final PermissionResponseMapper permissionResponseMapper;

  @GetMapping
  @Operation(summary = "Find all permissions", description = "List all permissions available in the database.")
  @ApiResponse(responseCode = "200", description = "List all permissions registered in the database")
  public ResponseEntity<List<PermissionResponse>> findAll() {
    return ResponseEntity.ok(
        findAllPermissionsUseCase.findAll().stream().map(permissionResponseMapper::toResponse)
            .toList());
  }
}
