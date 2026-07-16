package com.perfume.perfume_api.dto.user;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record UserResponse(

        UUID id,

        String email,

        String nickname,

        String profileImage,

        LocalDateTime createdAt

) {
}