package org.education.platform.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ModuleCreateRequest(
        @NotBlank String title,
        String description,
        Integer orderIndex,
        @NotNull Long courseId
) {
}


