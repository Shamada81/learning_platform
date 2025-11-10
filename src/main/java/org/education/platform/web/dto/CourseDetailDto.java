package org.education.platform.web.dto;

import java.util.List;

public record CourseDetailDto(
        CourseDto course,
        List<ModuleDto> modules,
        List<CourseReviewDto> reviews
) {
}


