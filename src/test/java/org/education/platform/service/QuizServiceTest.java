package org.education.platform.service;

import org.education.platform.domain.enumtype.QuestionType;
import org.education.platform.domain.enumtype.UserRole;
import org.education.platform.integration.AbstractIntegrationTest;
import org.education.platform.web.dto.AnswerOptionCreateRequest;
import org.education.platform.web.dto.CategoryCreateRequest;
import org.education.platform.web.dto.CourseCreateRequest;
import org.education.platform.web.dto.CourseDto;
import org.education.platform.web.dto.ModuleCreateRequest;
import org.education.platform.web.dto.QuizAnswerRequest;
import org.education.platform.web.dto.QuizCreateRequest;
import org.education.platform.web.dto.QuizSubmissionDto;
import org.education.platform.web.dto.QuizSubmissionRequest;
import org.education.platform.web.dto.TagCreateRequest;
import org.education.platform.web.dto.TagDto;
import org.education.platform.web.dto.UserCreateRequest;
import org.education.platform.web.dto.UserDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class QuizServiceTest extends AbstractIntegrationTest {

    @Autowired
    private UserService userService;
    @Autowired
    private CourseService courseService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private TagService tagService;
    @Autowired
    private ModuleService moduleService;
    @Autowired
    private QuizService quizService;

    @Test
    void quizEvaluationCalculatesScoreAndPassFlag() {
        UserDto teacher = createUser(UserRole.TEACHER);
        UserDto student = createUser(UserRole.STUDENT);

        CourseDto course = createCourse(teacher);
        var module = moduleService.createModule(new ModuleCreateRequest(
                "Модуль-" + UUID.randomUUID(),
                null,
                1,
                course.id()
        ));

        var quiz = quizService.createQuiz(new QuizCreateRequest(
                course.id(),
                module.id(),
                "Контрольный тест",
                10,
                List.of(
                        new org.education.platform.web.dto.QuestionCreateRequest(
                                "Выберите ORM-фреймворки",
                                QuestionType.MULTIPLE_CHOICE,
                                1,
                                List.of(
                                        new AnswerOptionCreateRequest("Hibernate", true),
                                        new AnswerOptionCreateRequest("Spring MVC", false),
                                        new AnswerOptionCreateRequest("EclipseLink", true)
                                )
                        ),
                        new org.education.platform.web.dto.QuestionCreateRequest(
                                "FetchType.LAZY означает...",
                                QuestionType.SINGLE_CHOICE,
                                2,
                                List.of(
                                        new AnswerOptionCreateRequest("Данные подгружаются по требованию", true),
                                        new AnswerOptionCreateRequest("Данные всегда загружаются сразу", false)
                                )
                        )
                )
        ));

        var quizDetails = quizService.findById(quiz.id());

        // даём частично неверные ответы
        var firstQuestion = quizDetails.questions().get(0);
        var secondQuestion = quizDetails.questions().get(1);

        var wrongSubmission = quizService.submit(
                quiz.id(),
                new QuizSubmissionRequest(
                        student.id(),
                        List.of(
                                new QuizAnswerRequest(firstQuestion.id(), List.of(
                                        firstQuestion.options().get(0).id() // только один правильный
                                )),
                                new QuizAnswerRequest(secondQuestion.id(), List.of(
                                        secondQuestion.options().get(1).id() // неправильный вариант
                                ))
                        )
                )
        );

        assertThat(wrongSubmission.score()).isLessThan(quizDetails.questions().size());
        assertThat(wrongSubmission.passed()).isFalse();

        UserDto secondStudent = createUser(UserRole.STUDENT);
        var correctSubmission = quizService.submit(
                quiz.id(),
                new QuizSubmissionRequest(
                        secondStudent.id(),
                        List.of(
                                new QuizAnswerRequest(firstQuestion.id(), firstQuestion.options().stream()
                                        .filter(opt -> opt.correct())
                                        .map(org.education.platform.web.dto.AnswerOptionDto::id)
                                        .toList()),
                                new QuizAnswerRequest(secondQuestion.id(), List.of(
                                        secondQuestion.options().stream()
                                                .filter(org.education.platform.web.dto.AnswerOptionDto::correct)
                                                .findFirst()
                                                .orElseThrow()
                                                .id()
                                ))
                        )
                )
        );

        assertThat(correctSubmission.score()).isEqualTo(2);
        assertThat(correctSubmission.passed()).isTrue();
        assertThat(correctSubmission.percentage()).isEqualTo(100.0);
    }

    private UserDto createUser(UserRole role) {
        return userService.createUser(new UserCreateRequest(
                role.name() + " " + UUID.randomUUID(),
                UUID.randomUUID() + "@quiz.test",
                role,
                null,
                null,
                null
        ));
    }

    private CourseDto createCourse(UserDto teacher) {
        var category = categoryService.create(new CategoryCreateRequest("Категория-" + UUID.randomUUID()));
        TagDto tag = tagService.create(new TagCreateRequest("Тег-" + UUID.randomUUID()));

        return courseService.createCourse(new CourseCreateRequest(
                "Курс-" + UUID.randomUUID(),
                "Описание курса",
                "5 недель",
                LocalDate.now().plusDays(7),
                category.id(),
                teacher.id(),
                Set.of(tag.id())
        ));
    }
}

