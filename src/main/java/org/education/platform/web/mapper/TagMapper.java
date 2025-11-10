package org.education.platform.web.mapper;

import org.education.platform.domain.entity.Tag;
import org.education.platform.web.dto.TagDto;
import org.education.platform.web.mapper.config.MapStructConfig;
import org.mapstruct.Mapper;

@Mapper(config = MapStructConfig.class)
public interface TagMapper {

    TagDto toDto(Tag tag);
}


