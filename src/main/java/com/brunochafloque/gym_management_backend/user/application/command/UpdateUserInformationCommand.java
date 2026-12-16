package com.brunochafloque.gym_management_backend.user.application.command;

import java.util.Set;

public record UpdateUserInformationCommand(String name, String username, String email,
                                           Set<Long> roleIds) {

}
