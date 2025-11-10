package org.education.platform.web.mapper;

import org.education.platform.domain.entity.Course;
import org.education.platform.domain.entity.CourseModule;
import org.education.platform.domain.entity.CourseReview;
import org.education.platform.web.dto.CourseDetailDto;
import org.education.platform.web.dto.CourseDto;
import org.education.platform.web.mapper.config.MapStructConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = MapStructConfig.class, uses = {CategoryMapper.class, UserMapper.class, TagMapper.class, ModuleMapper.class, CourseReviewMapper.class})
public interface CourseMapper {

    CourseDto toDto(Course course);

    @Mapping(target = "course", source = "course")
    @Mapping(target = "modules", source = "modules")
    @Mapping(target = "reviews", source = "reviews")
    CourseDetailDto toDetailDto(Course course, List<CourseModule> modules, List<CourseReview> reviews);
}


