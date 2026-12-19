package com.brunochafloque.gym_management_backend.shared.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class GeneralConstants {

  public static final String API_VERSION_PREFIX = "/api/v1";

  public static final String DATE_FORMAT = "dd-MM-yyyy";

  public static final String EMAIL_REGEX = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";

  public static final String SYSTEM_ROLE_NAME = "SUPER_ADMIN";
}
