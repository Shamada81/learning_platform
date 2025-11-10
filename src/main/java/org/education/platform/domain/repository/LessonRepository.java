package org.education.platform.domain.repository;

import org.education.platform.domain.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByModuleIdOrderByCreatedAt(Long moduleId);
}


