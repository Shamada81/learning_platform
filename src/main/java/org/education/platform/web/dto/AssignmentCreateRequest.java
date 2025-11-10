package org.education.platform.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record AssignmentCreateRequest(
        @NotBlank String title,
        @NotBlank String description,
        OffsetDateTime dueDate,
        @NotNull @Min(1) Integer maxScore,
        @NotNull Long lessonId
) {
}


