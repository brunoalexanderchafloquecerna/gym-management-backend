package com.brunochafloque.gym_management_backend.user.infrastructure.configuration;

import com.brunochafloque.gym_management_backend.user.application.command.PermissionCommand;
import com.brunochafloque.gym_management_backend.user.application.port.in.permission.CreatePermissionUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.out.PermissionRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class PermissionSeeder implements ApplicationRunner {

  private final CreatePermissionUseCase createPermissionUseCase;

  private final PermissionRepository permissionRepository;

  @Override
  @Transactional
  public void run(@NonNull ApplicationArguments args) {
    for (PermissionResource resource : PermissionResource.values()) {
      for (PermissionAction action : PermissionAction.values()) {
        String code = resource.getCode() + ":" + action.getCode();
        String description = String.format("Acceso para %s los registros de %s.", action.getVerb(),
            resource.getLabel());
        if (!permissionRepository.existsByCode(code)) {
          createPermissionUseCase.create(new PermissionCommand(code, description));
        }
      }
    }
  }
}
