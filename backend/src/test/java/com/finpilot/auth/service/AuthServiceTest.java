package com.finpilot.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.finpilot.auth.entity.UserSessionEntity;
import com.finpilot.auth.repository.UserSessionRepository;
import com.finpilot.auth.mapper.AuthMapper;
import com.finpilot.common.utils.TokenHasher;
import com.finpilot.config.EmailService;
import com.finpilot.security.JwtService;
import com.finpilot.user.entity.UserEntity;
import com.finpilot.user.repository.UserProfileRepository;
import com.finpilot.user.repository.UserRepository;
import java.time.Duration;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock UserRepository users;
    @Mock UserProfileRepository profiles;
    @Mock UserSessionRepository sessions;
    @Mock PasswordEncoder encoder;
    @Mock JwtService jwt;
    @Mock EmailService email;
    @Mock JdbcTemplate jdbc;
    private AuthService service;
    private UserEntity user;

    @BeforeEach
    void setUp() {
        service = new AuthService(users, profiles, sessions, encoder, new TokenHasher(), jwt, email, new RateLimiter(), jdbc, new AuthMapper(), Duration.ofDays(30).toMillis(), "http://localhost:5173");
        user = new UserEntity("person@example.test", "hashed", "First", "Last");
    }

    @Test
    void loginCreatesSessionAndReturnsOnlyUserSafeFields() {
        user.setEmailVerified(true);
        when(users.findByEmailIgnoreCase("person@example.test")).thenReturn(Optional.of(user));
        when(encoder.matches("correct-password", "hashed")).thenReturn(true);
        when(sessions.save(any(UserSessionEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwt.createAccessToken(eq(user), any())).thenReturn("access-token");

        var result = service.login(new com.finpilot.auth.dto.AuthDtos.LoginRequest("person@example.test", "correct-password"), "test-agent", "127.0.0.1");

        assertEquals("access-token", result.accessToken());
        assertNotNull(result.refreshToken());
        assertEquals("person@example.test", result.user().email());
        assertTrue(result.user().emailVerified());
    }

    @Test
    void loginRejectsUnverifiedAccounts() {
        when(users.findByEmailIgnoreCase("person@example.test")).thenReturn(Optional.of(user));
        when(encoder.matches("correct-password", "hashed")).thenReturn(true);

        assertThrows(ResponseStatusException.class, () -> service.login(
                new com.finpilot.auth.dto.AuthDtos.LoginRequest("person@example.test", "correct-password"), "test-agent", "127.0.0.1"));
    }
}
