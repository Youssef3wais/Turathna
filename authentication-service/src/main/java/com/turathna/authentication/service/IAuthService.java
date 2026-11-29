package com.turathna.authentication.service;

import com.turathna.authentication.dto.AuthResponse;
import com.turathna.authentication.dto.UserLoginDto;
import com.turathna.authentication.dto.UserRegistrationDto;

public interface IAuthService {
    AuthResponse register(UserRegistrationDto request);

    AuthResponse login(UserLoginDto request);

    boolean validateToken(String token);
}
