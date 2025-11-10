package org.education.platform.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.education.platform.domain.enumtype.QuestionType;

import java.util.List;

public record QuestionCreateRequest(
        @NotBlank String text,
        @NotNull QuestionType type,
        Integer orderIndex,
        @Valid List<AnswerOptionCreateRequest> options
) {
}


