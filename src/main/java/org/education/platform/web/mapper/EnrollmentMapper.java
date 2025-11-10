package org.education.platform.web.mapper;

import org.education.platform.domain.entity.Enrollment;
import org.education.platform.web.dto.EnrollmentDto;
import org.education.platform.web.mapper.config.MapStructConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface EnrollmentMapper {

    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "studentId", source = "student.id")
    EnrollmentDto toDto(Enrollment enrollment);
}


