package com.finpilot.user.mapper;

import com.finpilot.auth.dto.AuthDtos;
import com.finpilot.user.entity.UserEntity;
import com.finpilot.user.entity.UserProfileEntity;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public AuthDtos.ProfileResponse toProfileResponse(UserEntity user, UserProfileEntity profile) {
        return new AuthDtos.ProfileResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.isOnboardingCompleted(), user.isEmailVerified(),
                profile.getPhoneNumber(), profile.getTimezone(), profile.getCurrency(), profile.isEmailNotifications());
    }
}
