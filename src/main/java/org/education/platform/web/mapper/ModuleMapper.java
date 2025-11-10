package org.education.platform.web.mapper;

import org.education.platform.domain.entity.CourseModule;
import org.education.platform.web.dto.ModuleDto;
import org.education.platform.web.mapper.config.MapStructConfig;
import org.mapstruct.Mapper;

@Mapper(config = MapStructConfig.class, uses = LessonMapper.class)
public interface ModuleMapper {

    ModuleDto toDto(CourseModule module);
}


