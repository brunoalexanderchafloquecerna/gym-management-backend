package com.brunochafloque.gym_management_backend.user.application.command;

import java.util.Set;

public record CreateUserCommand(String name, String username, String email, String password,
                                Set<Long> roleIds) {

}
