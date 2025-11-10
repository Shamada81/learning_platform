package org.education.platform.web.dto;

import java.time.LocalDate;
import java.util.Set;

public record CourseDto(
        Long id,
        String title,
        String description,
        String duration,
        LocalDate startDate,
        CategoryDto category,
        UserDto teacher,
        Set<TagDto> tags
) {
}


