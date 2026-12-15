package com.brunochafloque.gym_management_backend.member.application.port.in;

import com.brunochafloque.gym_management_backend.member.domain.model.Member;
import java.util.UUID;

public interface ToggleMemberStatusUseCase {

  Member activate(UUID memberId);

  Member deactivate(UUID memberId, String deactivateReason);
}
