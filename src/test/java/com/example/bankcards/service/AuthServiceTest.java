package com.example.bankcards.service;

import com.example.bankcards.dto.LoginRequest;
import com.example.bankcards.dto.LoginResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private LoginRequest request;
    private User user;

    @BeforeEach
    void setUp() {
        request = new LoginRequest();
        request.setUsername("user1");
        request.setPassword("123456");

        user = new User();
        user.setUsername("user1");
        user.setPasswordHash("encoded-password");
        user.setEnabled(true);
    }

    @Test
    void login_shouldReturnToken_whenCredentialsAreValid() {
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "encoded-password")).thenReturn(true);
        when(jwtService.generateToken("user1")).thenReturn("jwt-token");

        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
    }

    @Test
    void login_shouldThrow_whenUserNotFound() {
        when(userRepository.findByUsername("user1")).thenReturn(Optional.empty());

        assertThrows(BadRequestException.class, () -> authService.login(request));
    }

    @Test
    void login_shouldThrow_whenUserDisabled() {
        user.setEnabled(false);

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));

        assertThrows(BadRequestException.class, () -> authService.login(request));
    }

    @Test
    void login_shouldThrow_whenPasswordIsInvalid() {
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "encoded-password")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> authService.login(request));
    }

    @Test
    void login_shouldNotGenerateToken_whenPasswordIsInvalid() {
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "encoded-password")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> authService.login(request));

        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    void login_shouldNotGenerateToken_whenUserIsDisabled() {
        user.setEnabled(false);

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));

        assertThrows(BadRequestException.class, () -> authService.login(request));

        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    void login_shouldGenerateTokenOnce_whenCredentialsAreValid() {
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "encoded-password")).thenReturn(true);
        when(jwtService.generateToken("user1")).thenReturn("jwt-token");

        authService.login(request);

        verify(jwtService, times(1)).generateToken("user1");
    }

    @Test
    void login_shouldNotCheckPassword_whenUserNotFound() {
        when(userRepository.findByUsername("user1")).thenReturn(Optional.empty());

        assertThrows(BadRequestException.class, () -> authService.login(request));

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

}
