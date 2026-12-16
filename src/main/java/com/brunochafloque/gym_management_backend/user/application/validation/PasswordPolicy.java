package com.brunochafloque.gym_management_backend.user.application.validation;

import com.brunochafloque.gym_management_backend.user.application.exception.UserArgumentException;
import java.util.regex.Pattern;

public final class PasswordPolicy {

  private final Pattern passwordPattern;

  public PasswordPolicy(String passwordRegex) {
    this.passwordPattern = Pattern.compile(passwordRegex);
  }

  public void validate(String password) {
    if (password == null || !passwordPattern.matcher(password).matches()) {
      throw new UserArgumentException("PASSWORD-ARGUMENT",
          "Password does not meet the configured policy");
    }
  }
}
