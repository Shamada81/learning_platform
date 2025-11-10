package org.education.platform.service;

import org.education.platform.web.dto.CourseReviewDto;
import org.education.platform.web.dto.CourseReviewRequest;

import java.util.List;

public interface CourseReviewService {

    CourseReviewDto addReview(Long courseId, CourseReviewRequest request);

    List<CourseReviewDto> findByCourse(Long courseId);
}


