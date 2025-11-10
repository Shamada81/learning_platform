package org.education.platform.web.dto;

public record AnswerOptionDto(
        Long id,
        String text,
        boolean correct
) {
}


