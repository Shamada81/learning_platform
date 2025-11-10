package org.education.platform.service.impl;

import lombok.RequiredArgsConstructor;
import org.education.platform.domain.entity.AnswerOption;
import org.education.platform.domain.entity.Course;
import org.education.platform.domain.entity.CourseModule;
import org.education.platform.domain.entity.Question;
import org.education.platform.domain.entity.Quiz;
import org.education.platform.domain.entity.QuizSubmission;
import org.education.platform.domain.entity.User;
import org.education.platform.domain.enumtype.QuestionType;
import org.education.platform.domain.enumtype.UserRole;
import org.education.platform.domain.repository.CourseModuleRepository;
import org.education.platform.domain.repository.CourseRepository;
import org.education.platform.domain.repository.QuizRepository;
import org.education.platform.domain.repository.QuizSubmissionRepository;
import org.education.platform.domain.repository.UserRepository;
import org.education.platform.exception.BadRequestException;
import org.education.platform.exception.NotFoundException;
import org.education.platform.service.QuizService;
import org.education.platform.web.dto.AnswerOptionCreateRequest;
import org.education.platform.web.dto.QuestionCreateRequest;
import org.education.platform.web.dto.QuizCreateRequest;
import org.education.platform.web.dto.QuizDto;
import org.education.platform.web.dto.QuizSubmissionDto;
import org.education.platform.web.dto.QuizSubmissionRequest;
import org.education.platform.web.mapper.QuizMapper;
import org.education.platform.web.mapper.QuizSubmissionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizServiceImpl implements QuizService {

    private final QuizRepository quizRepository;
    private final QuizSubmissionRepository submissionRepository;
    private final CourseRepository courseRepository;
    private final CourseModuleRepository moduleRepository;
    private final UserRepository userRepository;
    private final QuizMapper quizMapper;
    private final QuizSubmissionMapper submissionMapper;

    @Override
    @Transactional
    public QuizDto createQuiz(QuizCreateRequest request) {
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new NotFoundException("Курс не найден"));

        CourseModule module = null;
        if (request.moduleId() != null) {
            module = moduleRepository.findById(request.moduleId())
                    .orElseThrow(() -> new NotFoundException("Модуль не найден"));
        }

        Quiz quiz = Quiz.builder()
                .title(request.title())
                .timeLimitMinutes(request.timeLimitMinutes())
                .course(course)
                .module(module)
                .build();

        quiz.setQuestions(buildQuestions(quiz, request.questions()));

        Quiz saved = quizRepository.save(quiz);
        return quizMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public QuizDto findById(Long quizId) {
        Quiz quiz = quizRepository.findWithQuestionsById(quizId)
                .orElseThrow(() -> new NotFoundException("Квиз не найден"));
        return quizMapper.toDto(quiz);
    }

    @Override
    @Transactional
    public QuizSubmissionDto submit(Long quizId, QuizSubmissionRequest request) {
        Quiz quiz = quizRepository.findWithQuestionsById(quizId)
                .orElseThrow(() -> new NotFoundException("Квиз не найден"));
        User student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new NotFoundException("Студент не найден"));
        if (student.getRole() != UserRole.STUDENT && student.getRole() != UserRole.ADMIN) {
            throw new BadRequestException("Проходить квиз может только студент или администратор");
        }

        if (submissionRepository.existsByQuizIdAndStudentId(quizId, student.getId())) {
            throw new BadRequestException("Квиз уже был пройден этим студентом");
        }

        Map<Long, Set<Long>> answers = mapAnswers(request);
        int totalQuestions = quiz.getQuestions().size();
        int correctAnswers = 0;

        for (Question question : quiz.getQuestions()) {
            Set<Long> selected = answers.getOrDefault(question.getId(), Set.of());
            validateSelectedOptions(question, selected);
            if (isCorrectAnswer(question, selected)) {
                correctAnswers++;
            }
        }

        double percentage = totalQuestions == 0 ? 0.0 : (double) correctAnswers / totalQuestions * 100;
        boolean passed = percentage >= 60.0;

        QuizSubmission submission = QuizSubmission.builder()
                .quiz(quiz)
                .student(student)
                .score(correctAnswers)
                .percentage(Math.round(percentage * 10.0) / 10.0)
                .passed(passed)
                .takenAt(OffsetDateTime.now())
                .build();

        quiz.getSubmissions().add(submission);
        student.getQuizSubmissions().add(submission);

        QuizSubmission saved = submissionRepository.save(submission);
        return submissionMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizSubmissionDto> findSubmissionsByQuiz(Long quizId) {
        return submissionRepository.findByQuizId(quizId).stream()
                .map(submissionMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizSubmissionDto> findSubmissionsByStudent(Long studentId) {
        return submissionRepository.findByStudentId(studentId).stream()
                .map(submissionMapper::toDto)
                .toList();
    }

    private Set<Question> buildQuestions(Quiz quiz, List<QuestionCreateRequest> questionRequests) {
        if (questionRequests == null || questionRequests.isEmpty()) {
            throw new BadRequestException("Необходимо добавить хотя бы один вопрос");
        }
        return questionRequests.stream()
                .map(request -> createQuestion(quiz, request))
                .collect(Collectors.toCollection(HashSet::new));
    }

    private Question createQuestion(Quiz quiz, QuestionCreateRequest request) {
        if (request.options() == null || request.options().isEmpty()) {
            throw new BadRequestException("Вопрос должен содержать варианты ответов");
        }
        long correctCount = request.options().stream().filter(AnswerOptionCreateRequest::correct).count();
        if (correctCount == 0) {
            throw new BadRequestException("Должен быть хотя бы один правильный ответ");
        }
        if (request.type() == QuestionType.SINGLE_CHOICE && correctCount > 1) {
            throw new BadRequestException("Для одиночного выбора допускается только один правильный ответ");
        }
        Question question = Question.builder()
                .quiz(quiz)
                .text(request.text())
                .type(request.type())
                .orderIndex(request.orderIndex())
                .build();
        question.setOptions(buildOptions(question, request.options()));
        return question;
    }

    private Set<AnswerOption> buildOptions(Question question, List<AnswerOptionCreateRequest> options) {
        return options.stream()
                .map(opt -> AnswerOption.builder()
                        .question(question)
                        .text(opt.text())
                        .correct(opt.correct())
                        .build())
                .collect(Collectors.toCollection(HashSet::new));
    }

    private Map<Long, Set<Long>> mapAnswers(QuizSubmissionRequest request) {
        Map<Long, Set<Long>> map = new HashMap<>();
        if (request.answers() == null) {
            return map;
        }
        request.answers().forEach(answer -> map.put(answer.questionId(), new HashSet<>(answer.selectedOptionIds())));
        return map;
    }

    private void validateSelectedOptions(Question question, Set<Long> selectedOptionIds) {
        Set<Long> optionIds = question.getOptions().stream()
                .map(AnswerOption::getId)
                .collect(Collectors.toSet());
        if (!optionIds.containsAll(selectedOptionIds)) {
            throw new BadRequestException("Некорректные варианты ответа для вопроса " + question.getId());
        }
    }

    private boolean isCorrectAnswer(Question question, Set<Long> selectedOptionIds) {
        Set<Long> correctIds = question.getOptions().stream()
                .filter(AnswerOption::isCorrect)
                .map(AnswerOption::getId)
                .collect(Collectors.toSet());
        return correctIds.equals(selectedOptionIds);
    }
}


