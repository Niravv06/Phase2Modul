package com.finpilot.user.controller;

import com.finpilot.auth.dto.AuthDtos;
import com.finpilot.common.ApiResponse;
import com.finpilot.user.service.UserService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me")
@PreAuthorize("hasRole('USER')")
public class UserController {
    private final UserService users;
    public UserController(UserService users) { this.users = users; }
    @GetMapping
    ApiResponse<AuthDtos.ProfileResponse> me(Authentication auth) { return ApiResponse.ok(users.me(auth.getName())); }
    @PutMapping
    ApiResponse<AuthDtos.ProfileResponse> update(Authentication auth, @Valid @RequestBody AuthDtos.ProfileRequest body) { return ApiResponse.ok(users.update(auth.getName(), body)); }
    @PutMapping("/password")
    ApiResponse<Void> password(Authentication auth, @Valid @RequestBody AuthDtos.ChangePasswordRequest body) { users.changePassword(auth.getName(), body); return ApiResponse.ok("Password updated", null); }
    @PutMapping("/settings")
    ApiResponse<Void> settings(Authentication auth, @Valid @RequestBody AuthDtos.SettingsRequest body) { users.updateSettings(auth.getName(), body); return ApiResponse.ok("Settings updated", null); }
    @GetMapping("/sessions")
    ApiResponse<Page<AuthDtos.SessionResponse>> sessions(Authentication auth, Pageable pageable) { return ApiResponse.ok(users.listSessions(auth.getName(), pageable.getPageNumber(), pageable.getPageSize())); }
    @DeleteMapping("/sessions/{id}")
    @ResponseStatus(HttpStatus.OK)
    ApiResponse<Void> revoke(Authentication auth, @PathVariable UUID id) { users.revokeSession(auth.getName(), id); return ApiResponse.ok("Session revoked", null); }
    @DeleteMapping
    ApiResponse<Void> delete(Authentication auth) { users.delete(auth.getName()); return ApiResponse.ok("Account deleted", null); }
}
