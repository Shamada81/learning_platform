package org.education.platform.web.dto;

import org.education.platform.domain.enumtype.SubmissionStatus;

import java.time.OffsetDateTime;

public record SubmissionDto(
        Long id,
        Long assignmentId,
        Long studentId,
        OffsetDateTime submittedAt,
        Integer score,
        String feedback,
        SubmissionStatus status
) {
}


