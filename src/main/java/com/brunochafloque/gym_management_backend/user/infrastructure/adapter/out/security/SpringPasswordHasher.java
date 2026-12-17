package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.security;

import com.brunochafloque.gym_management_backend.user.application.port.out.PasswordHasher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SpringPasswordHasher implements PasswordHasher {

  private final PasswordEncoder passwordEncoder;

  public SpringPasswordHasher(PasswordEncoder passwordEncoder) {
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public String hash(String password) {
    return passwordEncoder.encode(password);
  }

  @Override
  public boolean matches(String password, String passwordHash) {
    return password != null && passwordEncoder.matches(password, passwordHash);
  }
}
