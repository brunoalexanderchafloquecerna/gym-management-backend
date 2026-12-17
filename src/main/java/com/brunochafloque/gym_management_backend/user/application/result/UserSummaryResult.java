package com.brunochafloque.gym_management_backend.user.application.result;

import java.util.UUID;

public record UserSummaryResult(UUID id, String name, String username, String email,
                                boolean active) {

}
