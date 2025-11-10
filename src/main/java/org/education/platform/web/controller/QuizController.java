package org.education.platform.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.education.platform.service.QuizService;
import org.education.platform.web.dto.QuizCreateRequest;
import org.education.platform.web.dto.QuizDto;
import org.education.platform.web.dto.QuizSubmissionDto;
import org.education.platform.web.dto.QuizSubmissionRequest;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api")
public class QuizController {

    private final QuizService quizService;

    @PostMapping("/quizzes")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizDto createQuiz(@Valid @RequestBody QuizCreateRequest request) {
        return quizService.createQuiz(request);
    }

    @GetMapping("/quizzes/{quizId}")
    public QuizDto getQuiz(@PathVariable Long quizId) {
        return quizService.findById(quizId);
    }

    @PostMapping("/quizzes/{quizId}/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizSubmissionDto submitQuiz(@PathVariable Long quizId, @Valid @RequestBody QuizSubmissionRequest request) {
        return quizService.submit(quizId, request);
    }

    @GetMapping("/quizzes/{quizId}/submissions")
    public List<QuizSubmissionDto> getQuizSubmissions(@PathVariable Long quizId) {
        return quizService.findSubmissionsByQuiz(quizId);
    }

    @GetMapping("/users/{studentId}/quiz-submissions")
    public List<QuizSubmissionDto> getStudentQuizSubmissions(@PathVariable Long studentId) {
        return quizService.findSubmissionsByStudent(studentId);
    }
}


