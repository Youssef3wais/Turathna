package com.turathna.authentication.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.turathna.authentication.dto.AuthResponse;
import com.turathna.authentication.dto.UserLoginDto;
import com.turathna.authentication.dto.UserRegistrationDto;
import com.turathna.authentication.exception.EmailAlreadyExistsException;
import com.turathna.authentication.exception.InvalidCredentialsException;
import com.turathna.authentication.model.User;
import com.turathna.authentication.model.UserRole;
import com.turathna.authentication.repository.UserRepository;
import com.turathna.authentication.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void registersUserWithNormalizedEmailAndEncodedPassword() {
        UserRegistrationDto request =
                new UserRegistrationDto("  Amina  ", " AMINA@EXAMPLE.COM ", "password123");
        when(userRepository.existsByEmail("amina@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(7L);
            return savedUser;
        });
        when(jwtService.generateToken(any(User.class))).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertEquals(7L, response.getUserId());
        assertEquals("Amina", response.getUsername());
        assertEquals("amina@example.com", response.getEmail());
        assertEquals(UserRole.USER, response.getRole());
        assertEquals("jwt-token", response.getToken());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals("encoded-password", userCaptor.getValue().getPasswordHash());
        assertEquals(UserRole.USER, userCaptor.getValue().getRole());
        verify(passwordEncoder).encode("password123");
    }

    @Test
    void rejectsRegistrationWhenEmailAlreadyExists() {
        UserRegistrationDto request =
                new UserRegistrationDto("Amina", " AMINA@EXAMPLE.COM ", "password123");
        when(userRepository.existsByEmail("amina@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> authService.register(request));

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(any(String.class));
        verify(jwtService, never()).generateToken(any(User.class));
    }

    @Test
    void logsInWithNormalizedEmailAndReturnsToken() {
        UserLoginDto request =
                new UserLoginDto(" AMINA@EXAMPLE.COM ", "password123");
        User user = User.builder()
                .id(7L)
                .username("Amina")
                .email("amina@example.com")
                .passwordHash("encoded-password")
                .role(UserRole.USER)
                .build();
        when(userRepository.findByEmail("amina@example.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encoded-password"))
                .thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        assertEquals(7L, response.getUserId());
        assertEquals("Amina", response.getUsername());
        assertEquals("amina@example.com", response.getEmail());
        assertEquals("jwt-token", response.getToken());
        verify(passwordEncoder).matches("password123", "encoded-password");
        verify(jwtService).generateToken(user);
    }

    @Test
    void rejectsLoginWhenEmailDoesNotExist() {
        UserLoginDto request = new UserLoginDto("missing@example.com", "password123");
        when(userRepository.findByEmail("missing@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(request));

        verify(passwordEncoder, never()).matches(any(String.class), any(String.class));
        verify(jwtService, never()).generateToken(any(User.class));
    }

    @Test
    void rejectsLoginWhenPasswordDoesNotMatch() {
        UserLoginDto request =
                new UserLoginDto("amina@example.com", "wrong-password");
        User user = User.builder()
                .email("amina@example.com")
                .passwordHash("encoded-password")
                .role(UserRole.USER)
                .build();
        when(userRepository.findByEmail("amina@example.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "encoded-password"))
                .thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(request));

        verify(jwtService, never()).generateToken(any(User.class));
    }

    @Test
    void validatesBearerAndPlainTokensAndRejectsBlankTokens() {
        when(jwtService.validateToken("jwt-token")).thenReturn(true);
        when(jwtService.validateToken("invalid-token")).thenReturn(false);

        assertTrue(authService.validateToken("Bearer jwt-token"));
        assertTrue(authService.validateToken(" jwt-token "));
        assertFalse(authService.validateToken("  "));
        assertFalse(authService.validateToken(null));
        assertFalse(authService.validateToken("Bearer invalid-token"));

        verify(jwtService, times(2)).validateToken("jwt-token");
        verify(jwtService).validateToken("invalid-token");
    }
}
