package org.education.platform.service;

import org.education.platform.web.dto.QuizCreateRequest;
import org.education.platform.web.dto.QuizDto;
import org.education.platform.web.dto.QuizSubmissionDto;
import org.education.platform.web.dto.QuizSubmissionRequest;

import java.util.List;

public interface QuizService {

    QuizDto createQuiz(QuizCreateRequest request);

    QuizDto findById(Long quizId);

    QuizSubmissionDto submit(Long quizId, QuizSubmissionRequest request);

    List<QuizSubmissionDto> findSubmissionsByQuiz(Long quizId);

    List<QuizSubmissionDto> findSubmissionsByStudent(Long studentId);
}


