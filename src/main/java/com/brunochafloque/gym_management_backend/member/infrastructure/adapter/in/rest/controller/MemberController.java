package com.brunochafloque.gym_management_backend.member.infrastructure.adapter.in.rest.controller;

import com.brunochafloque.gym_management_backend.member.application.port.in.CreateMemberUseCase;
import com.brunochafloque.gym_management_backend.member.application.port.in.FindAllMembersUseCase;
import com.brunochafloque.gym_management_backend.member.application.port.in.FindMemberByIdUseCase;
import com.brunochafloque.gym_management_backend.member.application.port.in.ToggleMemberStatusUseCase;
import com.brunochafloque.gym_management_backend.member.application.port.in.UpdateMemberUseCase;
import com.brunochafloque.gym_management_backend.member.infrastructure.adapter.in.rest.dto.request.CreateMemberRequest;
import com.brunochafloque.gym_management_backend.member.infrastructure.adapter.in.rest.dto.request.DeactivateMemberRequest;
import com.brunochafloque.gym_management_backend.member.infrastructure.adapter.in.rest.dto.request.UpdateMemberRequest;
import com.brunochafloque.gym_management_backend.member.infrastructure.adapter.in.rest.dto.response.MemberResponse;
import com.brunochafloque.gym_management_backend.member.infrastructure.adapter.in.rest.mapper.MemberResponseMapper;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import com.brunochafloque.gym_management_backend.shared.infrastructure.adapter.in.rest.PagedResponse;
import com.brunochafloque.gym_management_backend.shared.infrastructure.pagination.SpringPaginationMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
@Tag(name = "Members", description = "Members management endpoints")
public class MemberController {

  private final CreateMemberUseCase createMemberUseCase;

  private final FindMemberByIdUseCase findMemberByIdUseCase;

  private final FindAllMembersUseCase findAllMembersUseCase;

  private final UpdateMemberUseCase updateMemberUseCase;

  private final ToggleMemberStatusUseCase toggleMemberStatusUseCase;

  private final MemberResponseMapper memberResponseMapper;

  @Operation(summary = "Create a member", description = "Creates a member record for the selected branch.")
  @ApiResponse(responseCode = "201", description = "Member created.")
  @PostMapping
  public ResponseEntity<MemberResponse> create(
      @Valid @RequestBody CreateMemberRequest createMemberRequest) {
    return ResponseEntity.status(HttpStatus.CREATED).body(memberResponseMapper.toResponse(
        createMemberUseCase.execute(
            memberResponseMapper.toCreateMemberCommand(createMemberRequest))));
  }

  @Operation(summary = "Get a member", description = "Returns a member by UUID.")
  @ApiResponse(responseCode = "200", description = "Member found.")
  @GetMapping("/{id}")
  public ResponseEntity<MemberResponse> findMemberById(
      @Parameter(description = "Member UUID", required = true) @PathVariable UUID id) {
    return ResponseEntity.ok(memberResponseMapper.toResponse(findMemberByIdUseCase.execute(id)));
  }

  @Operation(summary = "Paginated list of members", description = "Returns members in a page.")
  @ApiResponse(responseCode = "200", description = "Page of members returned.")
  @GetMapping
  public ResponseEntity<PagedResponse<MemberResponse>> findAllMembers(
      @RequestParam(required = false) String search,
      @ParameterObject @PageableDefault(sort = "lastName", direction = Direction.ASC) Pageable pageable) {
    PageResult<MemberResponse> page = findAllMembersUseCase.execute(search,
        SpringPaginationMapper.toPageQuery(pageable)).map(memberResponseMapper::toResponse);
    return ResponseEntity.ok(PagedResponse.from(page));
  }

  @Operation(summary = "Update a member", description = "Updates the member details using the supplied request fields.")
  @ApiResponse(responseCode = "200", description = "Member updated.")
  @PutMapping("/{id}")
  public ResponseEntity<MemberResponse> updateMember(
      @Parameter(description = "Member UUID", required = true) @PathVariable UUID id,
      @Valid @RequestBody UpdateMemberRequest updateMemberRequest) {
    return ResponseEntity.ok(memberResponseMapper.toResponse(updateMemberUseCase.execute(id,
        memberResponseMapper.toUpdateMemberCommand(updateMemberRequest))));
  }

  @Operation(summary = "Activate a member", description = "Enables a member record.")
  @ApiResponse(responseCode = "200", description = "Member activated.")
  @PutMapping("/{id}/activate")
  public ResponseEntity<MemberResponse> activateMember(
      @Parameter(description = "Member UUID", required = true) @PathVariable UUID id) {
    return ResponseEntity.ok(
        memberResponseMapper.toResponse(toggleMemberStatusUseCase.activate(id)));
  }

  @Operation(summary = "Deactivate a member", description = "Disables a member record.")
  @ApiResponse(responseCode = "200", description = "Member deactivated.")
  @PutMapping("/{id}/deactivate")
  public ResponseEntity<MemberResponse> deactivateMember(
      @Parameter(description = "Member UUID", required = true) @PathVariable UUID id,
      @Valid @RequestBody DeactivateMemberRequest deactivateMemberRequest) {
    return ResponseEntity.ok(memberResponseMapper.toResponse(
        toggleMemberStatusUseCase.deactivate(id, deactivateMemberRequest.deactivateReason())));
  }
}
