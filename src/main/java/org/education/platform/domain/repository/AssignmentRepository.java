package org.education.platform.domain.repository;

import org.education.platform.domain.entity.Assignment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findByLessonId(Long lessonId);

    @EntityGraph(attributePaths = {"lesson", "lesson.module"})
    Optional<Assignment> findDetailedById(Long id);
}


