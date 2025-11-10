package org.education.platform.web.dto;

import java.time.OffsetDateTime;

public record QuizSubmissionDto(
        Long id,
        Long quizId,
        Long studentId,
        Integer score,
        Double percentage,
        Boolean passed,
        OffsetDateTime takenAt
) {
}


