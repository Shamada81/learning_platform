package org.education.platform.web.mapper;

import org.education.platform.domain.entity.QuizSubmission;
import org.education.platform.web.dto.QuizSubmissionDto;
import org.education.platform.web.mapper.config.MapStructConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface QuizSubmissionMapper {

    @Mapping(target = "quizId", source = "quiz.id")
    @Mapping(target = "studentId", source = "student.id")
    QuizSubmissionDto toDto(QuizSubmission submission);
}


