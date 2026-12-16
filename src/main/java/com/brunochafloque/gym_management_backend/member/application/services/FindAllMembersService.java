package com.brunochafloque.gym_management_backend.member.application.services;

import com.brunochafloque.gym_management_backend.member.application.port.in.FindAllMembersUseCase;
import com.brunochafloque.gym_management_backend.member.application.port.out.MemberRepository;
import com.brunochafloque.gym_management_backend.member.domain.model.Member;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageQuery;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindAllMembersService implements FindAllMembersUseCase {

  private final MemberRepository memberRepository;

  public FindAllMembersService(MemberRepository memberRepository) {
    this.memberRepository = memberRepository;
  }

  @Override
  @Transactional(readOnly = true)
  @PreAuthorize("hasAuthority('users:read')")
  public PageResult<Member> execute(String searchName, PageQuery pageQuery) {
    if (searchName != null && !searchName.trim().isEmpty()) {
      return memberRepository.findAllBySearchName(searchName, pageQuery);
    }
    return memberRepository.findAll(pageQuery);
  }
}
