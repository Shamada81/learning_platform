package org.education.platform.web.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record QuizAnswerRequest(
        @NotNull Long questionId,
        @NotEmpty List<Long> selectedOptionIds
) {
}


