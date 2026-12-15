package com.brunochafloque.gym_management_backend.member.application.exception;

import com.brunochafloque.gym_management_backend.shared.application.exception.NotFoundException;
import java.util.UUID;

public class MemberNotFoundException extends NotFoundException {

  public MemberNotFoundException(UUID memberId) {
    super("MEMBER-NOT-FOUND", "Member with ID: %s was not found.".formatted(memberId));
  }
}
