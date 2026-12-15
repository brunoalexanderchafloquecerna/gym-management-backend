package com.brunochafloque.gym_management_backend.member.application.port.in;

import com.brunochafloque.gym_management_backend.member.domain.model.Member;
import java.util.UUID;

public interface FindMemberByIdUseCase {

  Member execute(UUID memberId);
}
