package org.education.platform.web.mapper;

import org.education.platform.domain.entity.Lesson;
import org.education.platform.web.dto.LessonDto;
import org.education.platform.web.mapper.config.MapStructConfig;
import org.mapstruct.Mapper;

@Mapper(config = MapStructConfig.class, uses = AssignmentMapper.class)
public interface LessonMapper {

    LessonDto toDto(Lesson lesson);
}


