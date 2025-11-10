package org.education.platform.web.mapper;

import org.education.platform.domain.entity.Question;
import org.education.platform.web.dto.QuestionDto;
import org.education.platform.web.mapper.config.MapStructConfig;
import org.mapstruct.Mapper;

@Mapper(config = MapStructConfig.class, uses = AnswerOptionMapper.class)
public interface QuestionMapper {

    QuestionDto toDto(Question question);
}


