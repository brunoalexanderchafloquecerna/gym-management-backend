package com.brunochafloque.gym_management_backend.member.application.port.in;

import com.brunochafloque.gym_management_backend.member.domain.model.Member;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageQuery;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;

public interface FindAllMembersUseCase {

  PageResult<Member> execute(String searchName, PageQuery pageQuery);
}
