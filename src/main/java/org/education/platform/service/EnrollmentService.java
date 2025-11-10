package org.education.platform.service;

import org.education.platform.web.dto.EnrollmentDto;
import org.education.platform.web.dto.EnrollmentRequest;

import java.util.List;

public interface EnrollmentService {

    EnrollmentDto enroll(Long courseId, EnrollmentRequest request);

    void unenroll(Long courseId, Long studentId);

    List<EnrollmentDto> findByCourse(Long courseId);

    List<EnrollmentDto> findByStudent(Long studentId);
}


