package org.education.platform.service;

import org.education.platform.web.dto.SubmissionCreateRequest;
import org.education.platform.web.dto.SubmissionDto;
import org.education.platform.web.dto.SubmissionGradeRequest;

import java.util.List;

public interface SubmissionService {

    SubmissionDto submit(Long assignmentId, SubmissionCreateRequest request);

    SubmissionDto grade(Long submissionId, SubmissionGradeRequest request);

    List<SubmissionDto> findByAssignment(Long assignmentId);

    List<SubmissionDto> findByStudent(Long studentId);
}


