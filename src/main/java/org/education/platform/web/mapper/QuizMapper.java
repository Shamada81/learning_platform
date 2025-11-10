package org.education.platform.web.mapper;

import org.education.platform.domain.entity.Quiz;
import org.education.platform.web.dto.QuizDto;
import org.education.platform.web.mapper.config.MapStructConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class, uses = QuestionMapper.class)
public interface QuizMapper {

    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "moduleId", source = "module.id")
    QuizDto toDto(Quiz quiz);
}


