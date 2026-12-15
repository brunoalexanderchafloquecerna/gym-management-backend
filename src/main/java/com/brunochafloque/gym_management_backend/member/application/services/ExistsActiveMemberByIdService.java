package com.brunochafloque.gym_management_backend.member.application.services;

import com.brunochafloque.gym_management_backend.member.application.port.in.ExistsActiveMemberByIdUseCase;
import com.brunochafloque.gym_management_backend.member.application.port.out.MemberRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExistsActiveMemberByIdService implements ExistsActiveMemberByIdUseCase {

  private final MemberRepository memberRepository;

  public ExistsActiveMemberByIdService(MemberRepository memberRepository) {
    this.memberRepository = memberRepository;
  }

  @Override
  @Transactional(readOnly = true)
  public boolean execute(UUID id) {
    return memberRepository.existsActiveMemberById(id);
  }
}
