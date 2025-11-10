package org.education.platform.web.dto;

import org.education.platform.domain.enumtype.UserRole;

public record UserDto(
        Long id,
        String fullName,
        String email,
        UserRole role
) {
}


