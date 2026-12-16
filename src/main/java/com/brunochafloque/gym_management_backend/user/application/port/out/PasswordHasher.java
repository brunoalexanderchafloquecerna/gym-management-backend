package com.brunochafloque.gym_management_backend.user.application.port.out;

public interface PasswordHasher {

  String hash(String password);

  boolean matches(String password, String passwordHash);
}
