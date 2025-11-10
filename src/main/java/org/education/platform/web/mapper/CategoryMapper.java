package org.education.platform.web.mapper;

import org.education.platform.domain.entity.Category;
import org.education.platform.web.dto.CategoryDto;
import org.education.platform.web.mapper.config.MapStructConfig;
import org.mapstruct.Mapper;

@Mapper(config = MapStructConfig.class)
public interface CategoryMapper {

    CategoryDto toDto(Category category);
}


