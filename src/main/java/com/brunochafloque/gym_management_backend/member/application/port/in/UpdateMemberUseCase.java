package com.brunochafloque.gym_management_backend.member.application.port.in;

import com.brunochafloque.gym_management_backend.member.application.command.UpdateMemberCommand;
import com.brunochafloque.gym_management_backend.member.domain.model.Member;
import java.util.UUID;

public interface UpdateMemberUseCase {

  Member execute(UUID memberId, UpdateMemberCommand command);
}
