package org.education.platform.service;

import org.education.platform.web.dto.AssignmentCreateRequest;
import org.education.platform.web.dto.AssignmentDto;

import java.util.List;

public interface AssignmentService {

    AssignmentDto createAssignment(AssignmentCreateRequest request);

    List<AssignmentDto> findByLesson(Long lessonId);
}


