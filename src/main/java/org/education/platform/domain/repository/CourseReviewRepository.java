package org.education.platform.domain.repository;

import org.education.platform.domain.entity.CourseReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {

    Optional<CourseReview> findByCourseIdAndStudentId(Long courseId, Long studentId);

    List<CourseReview> findByCourseId(Long courseId);
}


