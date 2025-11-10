package org.education.platform.web.mapper;

import org.education.platform.domain.entity.CourseReview;
import org.education.platform.web.dto.CourseReviewDto;
import org.education.platform.web.mapper.config.MapStructConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface CourseReviewMapper {

    @Mapping(target = "studentId", source = "student.id")
    CourseReviewDto toDto(CourseReview review);
}


