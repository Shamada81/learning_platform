package org.education.platform.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record QuizCreateRequest(
        @NotNull Long courseId,
        Long moduleId,
        @NotBlank String title,
        Integer timeLimitMinutes,
        @Valid List<QuestionCreateRequest> questions
) {
}


