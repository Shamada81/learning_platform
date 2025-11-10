package org.education.platform.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.education.platform.domain.enumtype.UserRole;

public record UserCreateRequest(
        @NotBlank String fullName,
        @Email @NotBlank String email,
        @NotNull UserRole role,
        String bio,
        String avatarUrl,
        String phone
) {
}


