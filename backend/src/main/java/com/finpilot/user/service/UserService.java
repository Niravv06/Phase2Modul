package com.finpilot.user.service;

import com.finpilot.auth.dto.AuthDtos;
import com.finpilot.auth.entity.UserSessionEntity;
import com.finpilot.auth.repository.UserSessionRepository;
import com.finpilot.onboarding.repository.FinancialPreferencesRepository;
import com.finpilot.user.mapper.UserMapper;
import com.finpilot.user.entity.UserEntity;
import com.finpilot.user.entity.UserProfileEntity;
import com.finpilot.user.repository.UserProfileRepository;
import com.finpilot.user.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {
    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final FinancialPreferencesRepository preferences;
    private final UserSessionRepository sessions;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper mapper;

    public UserService(UserRepository users, UserProfileRepository profiles, FinancialPreferencesRepository preferences,
                       UserSessionRepository sessions, PasswordEncoder passwordEncoder, UserMapper mapper) {
        this.users = users; this.profiles = profiles; this.preferences = preferences;
        this.sessions = sessions; this.passwordEncoder = passwordEncoder; this.mapper = mapper;
    }

    public UserEntity requireUser(String email) {
        return users.findByEmailIgnoreCase(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public AuthDtos.ProfileResponse me(String email) {
        UserEntity user = requireUser(email);
        UserProfileEntity profile = profiles.findById(user.getId()).orElseGet(() -> new UserProfileEntity(user.getId()));
        return toProfileResponse(user, profile);
    }

    @Transactional
    public AuthDtos.ProfileResponse update(String email, AuthDtos.ProfileRequest request) {
        UserEntity user = requireUser(email);
        user.updateName(request.firstName(), request.lastName());
        UserProfileEntity profile = profiles.findById(user.getId()).orElseGet(() -> new UserProfileEntity(user.getId()));
        profile.update(request.phoneNumber(), request.timezone(), request.currency());
        profiles.save(profile);
        syncPreferenceCurrency(user.getId(), request.currency());
        return toProfileResponse(user, profile);
    }

    @Transactional
    public void updateSettings(String email, AuthDtos.SettingsRequest request) {
        UserEntity user = requireUser(email);
        UserProfileEntity profile = profiles.findById(user.getId()).orElseGet(() -> new UserProfileEntity(user.getId()));
        profile.updateSettings(request.currency(), request.emailNotifications(), request.timezone());
        profiles.save(profile);
        syncPreferenceCurrency(user.getId(), request.currency());
    }

    @Transactional
    public void changePassword(String email, AuthDtos.ChangePasswordRequest request) {
        UserEntity user = requireUser(email);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        sessions.findByUserIdAndRevokedAtIsNull(user.getId()).forEach(UserSessionEntity::revoke);
    }

    public Page<AuthDtos.SessionResponse> listSessions(String email, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        return sessions.findByUserIdAndRevokedAtIsNullAndExpiresAtAfter(requireUser(email).getId(), Instant.now(), pageable)
                .map(session -> new AuthDtos.SessionResponse(session.getId(), session.getCreatedAt(), session.getLastUsedAt(), session.getExpiresAt(), session.getUserAgent()));
    }

    @Transactional
    public void revokeSession(String email, UUID id) {
        UserSessionEntity session = sessions.findByIdAndRevokedAtIsNull(id).filter(value -> value.getUserId().equals(requireUser(email).getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Active session not found"));
        session.revoke();
    }

    @Transactional
    public void delete(String email) {
        UserEntity user = requireUser(email);
        users.delete(user);
    }

    private AuthDtos.ProfileResponse toProfileResponse(UserEntity user, UserProfileEntity profile) {
        return mapper.toProfileResponse(user, profile);
    }

    private void syncPreferenceCurrency(UUID userId, String currency) {
        if (currency == null || currency.isBlank()) return;
        preferences.findById(userId).ifPresent(record -> {
            record.updateDisplayCurrency(currency);
            preferences.save(record);
        });
    }
}
