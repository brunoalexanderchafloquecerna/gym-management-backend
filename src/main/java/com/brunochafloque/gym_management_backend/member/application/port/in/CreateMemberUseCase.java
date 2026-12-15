package com.brunochafloque.gym_management_backend.member.application.port.in;

import com.brunochafloque.gym_management_backend.member.application.command.CreateMemberCommand;
import com.brunochafloque.gym_management_backend.member.domain.model.Member;

public interface CreateMemberUseCase {

  Member execute(CreateMemberCommand command);
}
