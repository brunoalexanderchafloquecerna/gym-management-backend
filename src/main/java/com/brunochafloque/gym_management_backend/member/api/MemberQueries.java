package com.brunochafloque.gym_management_backend.member.api;

import java.util.UUID;

public interface MemberQueries {

  boolean existsActiveMember(UUID memberId);
}
