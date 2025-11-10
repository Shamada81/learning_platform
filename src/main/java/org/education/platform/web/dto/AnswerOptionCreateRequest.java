package org.education.platform.web.dto;

import jakarta.validation.constraints.NotBlank;

public record AnswerOptionCreateRequest(
        @NotBlank String text,
        boolean correct
) {
}


