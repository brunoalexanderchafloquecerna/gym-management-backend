package com.brunochafloque.gym_management_backend.user.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UsersConstants {

  public static final String EMAIL_REGEX = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";

  public static final String SYSTEM_ROLE_NAME = "SUPER_ADMIN";
}
