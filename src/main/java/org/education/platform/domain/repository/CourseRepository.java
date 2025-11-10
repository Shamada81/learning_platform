package org.education.platform.domain.repository;

import org.education.platform.domain.entity.Course;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByTeacherId(Long teacherId);

    List<Course> findByCategoryId(Long categoryId);

    @EntityGraph(attributePaths = {"category", "teacher"})
    Optional<Course> findWithTeacherAndCategoryById(Long id);

    @EntityGraph(attributePaths = {"modules", "modules.lessons"})
    Optional<Course> findWithStructureById(Long id);
}


