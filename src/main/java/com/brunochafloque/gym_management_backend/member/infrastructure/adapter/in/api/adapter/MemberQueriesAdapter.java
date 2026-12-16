package com.brunochafloque.gym_management_backend.member.infrastructure.adapter.in.api.adapter;

import com.brunochafloque.gym_management_backend.member.api.MemberQueries;
import com.brunochafloque.gym_management_backend.member.application.port.in.ExistsActiveMemberByIdUseCase;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class MemberQueriesAdapter implements MemberQueries {

  private final ExistsActiveMemberByIdUseCase existsActiveMemberByIdUseCase;

  public MemberQueriesAdapter(ExistsActiveMemberByIdUseCase existsActiveMemberByIdUseCase) {
    this.existsActiveMemberByIdUseCase = existsActiveMemberByIdUseCase;
  }

  @Override
  public boolean existsActiveMember(UUID memberId) {
    return existsActiveMemberByIdUseCase.execute(memberId);
  }
}
