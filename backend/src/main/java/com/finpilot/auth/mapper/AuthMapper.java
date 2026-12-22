package com.finpilot.auth.mapper;

import com.finpilot.auth.dto.AuthDtos;
import com.finpilot.user.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {
    public AuthDtos.UserResponse toUserResponse(UserEntity user) {
        return new AuthDtos.UserResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.isOnboardingCompleted(), user.isEmailVerified());
    }
}
