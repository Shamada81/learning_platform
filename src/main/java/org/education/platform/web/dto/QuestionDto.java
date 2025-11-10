package org.education.platform.web.dto;

import org.education.platform.domain.enumtype.QuestionType;

import java.util.List;

public record QuestionDto(
        Long id,
        String text,
        QuestionType type,
        Integer orderIndex,
        List<AnswerOptionDto> options
) {
}


