package com.takeitclean.integration;

import com.takeitclean.auth.dto.LoginRequest;
import com.takeitclean.auth.dto.LoginResponse;
import com.takeitclean.auth.repository.UserRepository;
import com.takeitclean.auth.repository.PasswordResetTokenRepository;
import com.takeitclean.auth.service.AuthService;
import com.takeitclean.common.entity.User;
import com.takeitclean.common.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthIntegrationTest {

    @Mock UserRepository userRepository;
    @Mock PasswordResetTokenRepository tokenRepository;
    @Mock JwtUtil jwtUtil;
    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

    @Test
    void loginFlow_endToEnd() {
        String rawPassword = "password123";
        String hashed = passwordEncoder.encode(rawPassword);

        User user = User.builder()
                .id(1L).username("testuser").email("test@test.com")
                .passwordHash(hashed).role(User.Role.USER).build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken("testuser", "USER")).thenReturn("test-jwt-token");

        AuthService authService = new AuthService(userRepository, tokenRepository, passwordEncoder, jwtUtil);

        LoginRequest req = new LoginRequest();
        req.setUsername("testuser");
        req.setPassword(rawPassword);

        LoginResponse res = authService.login(req);

        assertThat(res.getAccessToken()).isEqualTo("test-jwt-token");
        assertThat(res.getRole()).isEqualTo("USER");
        assertThat(res.getUsername()).isEqualTo("testuser");
    }
}
