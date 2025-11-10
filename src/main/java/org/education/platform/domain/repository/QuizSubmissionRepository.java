package org.education.platform.domain.repository;

import org.education.platform.domain.entity.QuizSubmission;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {

    boolean existsByQuizIdAndStudentId(Long quizId, Long studentId);

    List<QuizSubmission> findByStudentId(Long studentId);

    List<QuizSubmission> findByQuizId(Long quizId);

    @EntityGraph(attributePaths = {"quiz", "student"})
    Optional<QuizSubmission> findDetailedById(Long id);
}


