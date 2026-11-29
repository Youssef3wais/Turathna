package com.turathna.authentication.service;

import com.turathna.authentication.dto.AuthResponse;
import com.turathna.authentication.dto.UserLoginDto;
import com.turathna.authentication.dto.UserRegistrationDto;
import com.turathna.authentication.exception.EmailAlreadyExistsException;
import com.turathna.authentication.exception.InvalidCredentialsException;
import com.turathna.authentication.model.User;
import com.turathna.authentication.model.UserRole;
import com.turathna.authentication.repository.UserRepository;
import com.turathna.authentication.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService implements IAuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public AuthResponse register(UserRegistrationDto request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException("409 Conflict: An account with this email already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.USER);

        User savedUser = userRepository.save(user);
        String token = jwtService.generateToken(savedUser);

        return toAuthResponse(savedUser, token);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(UserLoginDto request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidCredentialsException("401 Unauthorized: Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("401 Unauthorized: Invalid email or password");
        }

        String token = jwtService.generateToken(user);
        return toAuthResponse(user, token);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean validateToken(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        String cleanedToken = token.startsWith("Bearer ") ? token.substring(7).trim() : token.trim();
        return jwtService.validateToken(cleanedToken);
    }

    private AuthResponse toAuthResponse(User user, String token) {
        AuthResponse response = new AuthResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setToken(token);
        return response;
    }
}