package org.education.platform.service;

import org.education.platform.web.dto.LessonCreateRequest;
import org.education.platform.web.dto.LessonDto;

import java.util.List;

public interface LessonService {

    LessonDto createLesson(LessonCreateRequest request);

    List<LessonDto> findByModule(Long moduleId);
}


