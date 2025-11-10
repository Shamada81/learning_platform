package org.education.platform.web.dto;

import java.util.List;

public record ModuleDto(
        Long id,
        String title,
        Integer orderIndex,
        String description,
        List<LessonDto> lessons
) {
}


