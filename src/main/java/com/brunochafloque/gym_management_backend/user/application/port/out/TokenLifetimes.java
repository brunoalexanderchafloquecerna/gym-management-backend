package com.brunochafloque.gym_management_backend.user.application.port.out;

import java.time.Duration;

public interface TokenLifetimes {

  Duration accessTokenLifetime();

  Duration refreshTokenLifetime();
}
