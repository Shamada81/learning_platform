package org.education.platform.web.mapper;

import org.education.platform.domain.entity.Assignment;
import org.education.platform.web.dto.AssignmentDto;
import org.education.platform.web.mapper.config.MapStructConfig;
import org.mapstruct.Mapper;

@Mapper(config = MapStructConfig.class)
public interface AssignmentMapper {

    AssignmentDto toDto(Assignment assignment);
}


