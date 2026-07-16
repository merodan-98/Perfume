package com.perfume.perfume_api.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserRequest(

        @NotBlank
        String firebaseUid,

        @Email
        @NotBlank
        String email,

        @NotBlank
        String nickname

) {
}