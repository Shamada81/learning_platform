package org.education.platform.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.Set;

public record CourseCreateRequest(
        @NotBlank String title,
        @NotBlank String description,
        String duration,
        LocalDate startDate,
        @NotNull Long categoryId,
        @NotNull Long teacherId,
        Set<Long> tagIds
) {
}


