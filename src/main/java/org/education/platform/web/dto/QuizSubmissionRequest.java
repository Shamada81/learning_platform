package org.education.platform.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record QuizSubmissionRequest(
        @NotNull Long studentId,
        @Valid List<QuizAnswerRequest> answers
) {
}


