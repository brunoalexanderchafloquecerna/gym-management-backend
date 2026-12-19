package com.brunochafloque.gym_management_backend.user.infrastructure.configuration;

import com.brunochafloque.gym_management_backend.shared.utils.EmailUtils;
import com.brunochafloque.gym_management_backend.shared.utils.GeneralConstants;
import com.brunochafloque.gym_management_backend.user.application.port.out.PasswordHasher;
import com.brunochafloque.gym_management_backend.user.application.port.out.RoleRepository;
import com.brunochafloque.gym_management_backend.user.application.port.out.UserRepository;
import com.brunochafloque.gym_management_backend.user.domain.model.Role;
import com.brunochafloque.gym_management_backend.user.domain.model.User;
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

  private final RoleRepository roleRepository;

  private final PasswordHasher passwordHasher;

  private final String bootstrapName;

  private final String bootstrapUsername;

  private final String bootstrapEmail;

  private final String bootstrapPassword;

  public BootstrapSuperAdminSeeder(UserRepository userRepository, RoleRepository roleRepository,
      PasswordHasher passwordHasher,
      @Value("${identity.bootstrap-admin.name:}") String bootstrapName,
      @Value("${identity.bootstrap-admin.username:}") String bootstrapUsername,
      @Value("${identity.bootstrap-admin.email:}") String bootstrapEmail,
      @Value("${identity.bootstrap-admin.password:}") String bootstrapPassword) {
    this.userRepository = userRepository;
    this.roleRepository = roleRepository;
    this.passwordHasher = passwordHasher;
    this.bootstrapName = bootstrapName;
    this.bootstrapUsername = bootstrapUsername;
    this.bootstrapEmail = bootstrapEmail;
    this.bootstrapPassword = bootstrapPassword;
  }

  @Override
  @Transactional
  public void run(@NonNull ApplicationArguments args) {
    Role superAdminRole = roleRepository.findByName(GeneralConstants.SYSTEM_ROLE_NAME)
        .orElseGet(() -> {
          Role role = Role.create(GeneralConstants.SYSTEM_ROLE_NAME,
              "Administrador del sistema con acceso general", Collections.emptySet());
          return roleRepository.save(role);
        });
    String normalizedBootstrapEmail = EmailUtils.normalizeEmail(bootstrapEmail);
    if (userRepository.existsByEmail(normalizedBootstrapEmail)) {
      return;
    }
    if (bootstrapName.isBlank() || bootstrapUsername.isBlank() || normalizedBootstrapEmail.isBlank()
        || bootstrapPassword.isBlank()) {
      log.warn("Initial admin user are missing. Skipping bootstrap admin creation.");
      return;
    }
    User user = User.create(bootstrapName, bootstrapUsername, normalizedBootstrapEmail,
        passwordHasher.hash(bootstrapPassword), Set.of(superAdminRole.getId()));
    userRepository.save(user);
    log.info("Created an initial administrator account for {} with email {}", bootstrapName,
        normalizedBootstrapEmail);
  }
}
