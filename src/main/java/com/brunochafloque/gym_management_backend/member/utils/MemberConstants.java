package com.brunochafloque.gym_management_backend.member.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class MemberConstants {

  public static final String DATE_FORMAT = "dd-MM-yyyy";

  public static final String PHONE_REGEX = "^(\\+51)?\\s?9\\d{8}$";
}
