package org.education.platform.web.mapper;

import org.education.platform.domain.entity.User;
import org.education.platform.web.dto.UserDto;
import org.education.platform.web.mapper.config.MapStructConfig;
import org.mapstruct.Mapper;

@Mapper(config = MapStructConfig.class)
public interface UserMapper {

    UserDto toDto(User user);
}


