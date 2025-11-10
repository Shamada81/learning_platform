package org.education.platform.web.mapper;

import org.education.platform.domain.entity.AnswerOption;
import org.education.platform.web.dto.AnswerOptionDto;
import org.education.platform.web.mapper.config.MapStructConfig;
import org.mapstruct.Mapper;

@Mapper(config = MapStructConfig.class)
public interface AnswerOptionMapper {

    AnswerOptionDto toDto(AnswerOption option);
}


