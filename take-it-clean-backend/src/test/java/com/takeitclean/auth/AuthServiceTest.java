package com.takeitclean.auth;

import com.takeitclean.auth.dto.LoginRequest;
import com.takeitclean.auth.dto.LoginResponse;
import com.takeitclean.auth.repository.PasswordResetTokenRepository;
import com.takeitclean.auth.repository.UserRepository;
import com.takeitclean.auth.service.AuthService;
import com.takeitclean.common.entity.User;
import com.takeitclean.common.exception.AppException;
import com.takeitclean.common.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordResetTokenRepository tokenRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtUtil jwtUtil;
    @InjectMocks AuthService authService;

    @Test
    void login_withValidCredentials_returnsToken() {
        User user = User.builder()
                .username("testuser")
                .passwordHash("hashed")
                .role(User.Role.USER)
                .build();
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "hashed")).thenReturn(true);
        when(jwtUtil.generateToken("testuser", "USER")).thenReturn("jwt-token");

        LoginRequest req = new LoginRequest();
        req.setUsername("testuser");
        req.setPassword("password");

        LoginResponse res = authService.login(req);

        assertThat(res.getAccessToken()).isEqualTo("jwt-token");
        assertThat(res.getRole()).isEqualTo("USER");
    }

    @Test
    void login_withWrongPassword_throwsException() {
        User user = User.builder()
                .username("testuser")
                .passwordHash("hashed")
                .role(User.Role.USER)
                .build();
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        LoginRequest req = new LoginRequest();
        req.setUsername("testuser");
        req.setPassword("wrong");

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(AppException.class);
    }

    @Test
    void login_withUnknownUser_throwsException() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        LoginRequest req = new LoginRequest();
        req.setUsername("unknown");
        req.setPassword("password");

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(AppException.class);
    }
}
