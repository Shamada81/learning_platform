package org.education.platform.web.dto;

public record CourseReviewDto(
        Long id,
        Integer rating,
        String comment,
        Long studentId
) {
}


