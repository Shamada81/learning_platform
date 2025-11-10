package org.education.platform.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LessonCreateRequest(
        @NotBlank String title,
        @NotBlank String content,
        String videoUrl,
        @NotNull Long moduleId
) {
}


