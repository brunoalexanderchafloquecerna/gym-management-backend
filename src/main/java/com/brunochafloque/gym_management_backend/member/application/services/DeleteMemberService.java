package com.brunochafloque.gym_management_backend.member.application.services;

import com.brunochafloque.gym_management_backend.member.application.port.in.DeleteMemberUseCase;
import com.brunochafloque.gym_management_backend.member.application.port.out.MemberRepository;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteMemberService implements DeleteMemberUseCase {

  private final MemberRepository memberRepository;

  public DeleteMemberService(MemberRepository memberRepository) {
    this.memberRepository = memberRepository;
  }

  @Override
  @Transactional(readOnly = true)
  @PreAuthorize("hasAuthority('users:delete')")
  public void execute(UUID memberId) {
    memberRepository.deleteMemberById(memberId);
  }
}
