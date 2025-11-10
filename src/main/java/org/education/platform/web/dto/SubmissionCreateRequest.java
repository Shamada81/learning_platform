package org.education.platform.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SubmissionCreateRequest(
        @NotNull Long studentId,
        @NotBlank String content
) {
}


