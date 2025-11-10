package org.education.platform.web.dto;

import java.time.OffsetDateTime;

public record AssignmentDto(
        Long id,
        String title,
        String description,
        OffsetDateTime dueDate,
        Integer maxScore
) {
}


