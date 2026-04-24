package com.walkingbuddy.user_service.dto;

import com.walkingbuddy.user_service.entity.User;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
@Data
@Builder
public class UserResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private Double latitude;
    private Double longitude;
    private String profilePicture;
    private User.UserStatus status;
    private LocalDateTime createdAt;

    private String token; // JWT token for authentication
    public static UserResponse from(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .latitude(user.getLatitude())
                .longitude(user.getLongitude())
                .profilePicture(user.getProfilePicture())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
