package org.education.platform.web.dto;

import java.util.List;

public record QuizDto(
        Long id,
        String title,
        Integer timeLimitMinutes,
        Long courseId,
        Long moduleId,
        List<QuestionDto> questions
) {
}


