package org.education.platform.web.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.Set;

public record CourseUpdateRequest(
        @NotBlank String title,
        @NotBlank String description,
        String duration,
        LocalDate startDate,
        Set<Long> tagIds
) {
}


