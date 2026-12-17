package com.brunochafloque.gym_management_backend.user.application.result;

import java.util.Set;
import java.util.UUID;

public record UserAuthResult(UUID id, String name, String username, String email,
                             Set<String> roleNames, Set<String> permissionCodes) {

}
