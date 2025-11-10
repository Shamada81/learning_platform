package org.education.platform.web.mapper;

import org.education.platform.domain.entity.Submission;
import org.education.platform.web.dto.SubmissionDto;
import org.education.platform.web.mapper.config.MapStructConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface SubmissionMapper {

    @Mapping(target = "assignmentId", source = "assignment.id")
    @Mapping(target = "studentId", source = "student.id")
    SubmissionDto toDto(Submission submission);
}


