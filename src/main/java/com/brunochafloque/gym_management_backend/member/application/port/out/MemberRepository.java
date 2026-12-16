package com.brunochafloque.gym_management_backend.member.application.port.out;

import com.brunochafloque.gym_management_backend.member.domain.model.DocumentType;
import com.brunochafloque.gym_management_backend.member.domain.model.Member;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageQuery;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import java.util.Optional;
import java.util.UUID;

public interface MemberRepository {

  Optional<Member> findMemberById(UUID memberId);

  PageResult<Member> findAll(PageQuery pageQuery);

  PageResult<Member> findAllBySearchName(String searchName, PageQuery pageQuery);

  Member save(Member member);

  boolean existsByDocument(DocumentType documentType, String documentNumber);

  boolean existsActiveMemberById(UUID memberId);

  void deleteMemberById(UUID memberId);
}
