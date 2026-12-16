package com.brunochafloque.gym_management_backend.member.infrastructure.adapter.in.rest.mapper;

import com.brunochafloque.gym_management_backend.member.application.command.CreateMemberCommand;
import com.brunochafloque.gym_management_backend.member.application.command.UpdateMemberCommand;
import com.brunochafloque.gym_management_backend.member.domain.model.Member;
import com.brunochafloque.gym_management_backend.member.infrastructure.adapter.in.rest.dto.request.CreateMemberRequest;
import com.brunochafloque.gym_management_backend.member.infrastructure.adapter.in.rest.dto.request.UpdateMemberRequest;
import com.brunochafloque.gym_management_backend.member.infrastructure.adapter.in.rest.dto.response.MemberResponse;
import org.mapstruct.Mapper;

@Mapper
public interface MemberResponseMapper {

  MemberResponse toResponse(Member member);

  CreateMemberCommand toCreateMemberCommand(CreateMemberRequest createMemberRequest);

  UpdateMemberCommand toUpdateMemberCommand(UpdateMemberRequest updateMemberRequest);
}
