package com.brunochafloque.gym_management_backend.user.application.command;

import java.util.Set;

public record RoleCommand(String name, String description, Set<Long> permissionIds) {

}
