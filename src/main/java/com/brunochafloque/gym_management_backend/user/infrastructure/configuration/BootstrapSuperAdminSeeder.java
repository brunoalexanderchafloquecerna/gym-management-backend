package com.brunochafloque.gym_management_backend.user.infrastructure.configuration;

import com.brunochafloque.gym_management_backend.user.application.command.CreateUserCommand;
import com.brunochafloque.gym_management_backend.user.application.command.RoleCommand;
import com.brunochafloque.gym_management_backend.user.application.port.in.role.CreateRoleUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.CreateUserUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.out.UserRepository;
import java.util.Collections;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
public class BootstrapSuperAdminSeeder implements ApplicationRunner {

  private final UserRepository userRepository;

  private final CreateRoleUseCase createRoleUseCase;

  private final CreateUserUseCase createUserUseCase;

  private final String bootstrapName;

  private final String bootstrapUsername;

  private final String bootstrapEmail;

  private final String bootstrapPassword;

  public BootstrapSuperAdminSeeder(UserRepository userRepository,
      CreateRoleUseCase createRoleUseCase, CreateUserUseCase createUserUseCase,
      @Value("${identity.bootstrap-admin.name:}") String bootstrapName,
      @Value("${identity.bootstrap-admin.username:}") String bootstrapUsername,
      @Value("${identity.bootstrap-admin.email:}") String bootstrapEmail,
      @Value("${identity.bootstrap-admin.password:}") String bootstrapPassword) {
    this.userRepository = userRepository;
    this.createRoleUseCase = createRoleUseCase;
    this.createUserUseCase = createUserUseCase;
    this.bootstrapName = bootstrapName;
    this.bootstrapUsername = bootstrapUsername;
    this.bootstrapEmail = bootstrapEmail;
    this.bootstrapPassword = bootstrapPassword;
  }

  @Override
  @Transactional
  public void run(@NonNull ApplicationArguments args) {
    if (userRepository.existsByEmail(bootstrapEmail)) {
      return;
    }
    if (bootstrapName.isBlank() || bootstrapUsername.isBlank() || bootstrapEmail.isBlank()
        || bootstrapPassword.isBlank()) {
      log.warn("Initial user must be configured. Configure IDENTITY_BOOTSTRAP_ADMIN_NAME, "
               + "IDENTITY_BOOTSTRAP_ADMIN_USERNAME, IDENTITY_BOOTSTRAP_ADMIN_EMAIL, and "
               + "IDENTITY_BOOTSTRAP_ADMIN_PASSWORD to create the initial administrator.");
      return;
    }
    Long superAdminRoleId = createRoleUseCase.create(
        new RoleCommand("SUPER_ADMIN", "Administrador del sistema con acceso general",
            Collections.emptySet())).getId();
    createUserUseCase.create(
        new CreateUserCommand(bootstrapName, bootstrapUsername, bootstrapEmail, bootstrapPassword,
            Set.of(superAdminRoleId)));
    log.info("Created an initial administrator account for {} with email {}", bootstrapName,
        bootstrapEmail);
  }
}
