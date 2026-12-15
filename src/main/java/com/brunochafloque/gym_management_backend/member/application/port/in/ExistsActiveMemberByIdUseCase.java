package com.brunochafloque.gym_management_backend.member.application.port.in;

import java.util.UUID;

public interface ExistsActiveMemberByIdUseCase {

  boolean execute(UUID memberId);
}
