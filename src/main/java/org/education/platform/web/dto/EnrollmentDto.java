package org.education.platform.web.dto;

import org.education.platform.domain.enumtype.EnrollmentStatus;

import java.time.OffsetDateTime;

public record EnrollmentDto(
        Long id,
        Long courseId,
        Long studentId,
        OffsetDateTime enrolledAt,
        EnrollmentStatus status
) {
}


