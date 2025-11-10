package org.education.platform.integration;

import org.education.platform.domain.enumtype.QuestionType;
import org.education.platform.domain.enumtype.SubmissionStatus;
import org.education.platform.domain.enumtype.UserRole;
import org.education.platform.service.AssignmentService;
import org.education.platform.service.CategoryService;
import org.education.platform.service.CourseReviewService;
import org.education.platform.service.CourseService;
import org.education.platform.service.EnrollmentService;
import org.education.platform.service.LessonService;
import org.education.platform.service.ModuleService;
import org.education.platform.service.QuizService;
import org.education.platform.service.SubmissionService;
import org.education.platform.service.TagService;
import org.education.platform.service.UserService;
import org.education.platform.web.dto.AnswerOptionCreateRequest;
import org.education.platform.web.dto.AnswerOptionDto;
import org.education.platform.web.dto.AssignmentCreateRequest;
import org.education.platform.web.dto.AssignmentDto;
import org.education.platform.web.dto.CategoryCreateRequest;
import org.education.platform.web.dto.CourseCreateRequest;
import org.education.platform.web.dto.CourseDetailDto;
import org.education.platform.web.dto.CourseReviewDto;
import org.education.platform.web.dto.CourseReviewRequest;
import org.education.platform.web.dto.CourseUpdateRequest;
import org.education.platform.web.dto.EnrollmentDto;
import org.education.platform.web.dto.EnrollmentRequest;
import org.education.platform.web.dto.LessonCreateRequest;
import org.education.platform.web.dto.ModuleCreateRequest;
import org.education.platform.web.dto.QuizAnswerRequest;
import org.education.platform.web.dto.QuizCreateRequest;
import org.education.platform.web.dto.QuizDto;
import org.education.platform.web.dto.QuizSubmissionDto;
import org.education.platform.web.dto.QuizSubmissionRequest;
import org.education.platform.web.dto.SubmissionCreateRequest;
import org.education.platform.web.dto.SubmissionDto;
import org.education.platform.web.dto.SubmissionGradeRequest;
import org.education.platform.web.dto.TagCreateRequest;
import org.education.platform.web.dto.TagDto;
import org.education.platform.web.dto.UserCreateRequest;
import org.education.platform.web.dto.UserDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CourseWorkflowIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private UserService userService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private TagService tagService;
    @Autowired
    private CourseService courseService;
    @Autowired
    private ModuleService moduleService;
    @Autowired
    private LessonService lessonService;
    @Autowired
    private AssignmentService assignmentService;
    @Autowired
    private EnrollmentService enrollmentService;
    @Autowired
    private SubmissionService submissionService;
    @Autowired
    private QuizService quizService;
    @Autowired
    private CourseReviewService courseReviewService;

    @Test
    void fullCourseLifecycleScenario() {
        UserDto teacher = userService.createUser(new UserCreateRequest(
                "Teacher " + UUID.randomUUID(),
                UUID.randomUUID() + "@teacher.org",
                UserRole.TEACHER,
                null,
                null,
                null
        ));

        UserDto student = userService.createUser(new UserCreateRequest(
                "Student " + UUID.randomUUID(),
                UUID.randomUUID() + "@student.org",
                UserRole.STUDENT,
                null,
                null,
                null
        ));

        var category = categoryService.create(new CategoryCreateRequest("Категория " + UUID.randomUUID()));
        TagDto tag = tagService.create(new TagCreateRequest("Tag-" + UUID.randomUUID()));

        var course = courseService.createCourse(new CourseCreateRequest(
                "Course " + UUID.randomUUID(),
                "Описание курса",
                "4 недели",
                LocalDate.now().plusDays(3),
                category.id(),
                teacher.id(),
                Set.of(tag.id())
        ));

        var module = moduleService.createModule(new ModuleCreateRequest(
                "Модуль 1",
                "Содержит базовые уроки",
                1,
                course.id()
        ));

        var lesson = lessonService.createLesson(new LessonCreateRequest(
                "Урок 1",
                "Основы ORM",
                null,
                module.id()
        ));

        AssignmentDto assignment = assignmentService.createAssignment(new AssignmentCreateRequest(
                "Домашнее задание 1",
                "Создайте сущность User",
                OffsetDateTime.now().plusDays(2),
                100,
                lesson.id()
        ));

        EnrollmentDto enrollment = enrollmentService.enroll(course.id(), new EnrollmentRequest(student.id()));
        assertThat(enrollment).isNotNull();
        assertThat(enrollment.studentId()).isEqualTo(student.id());

        SubmissionDto submission = submissionService.submit(
                assignment.id(),
                new SubmissionCreateRequest(student.id(), "Ответ на задание")
        );
        assertThat(submission.status()).isEqualTo(SubmissionStatus.SUBMITTED);

        SubmissionDto gradedSubmission = submissionService.grade(
                submission.id(),
                new SubmissionGradeRequest(90, "Хорошая работа")
        );
        assertThat(gradedSubmission.status()).isEqualTo(SubmissionStatus.GRADED);
        assertThat(gradedSubmission.score()).isEqualTo(90);

        QuizDto quiz = quizService.createQuiz(new QuizCreateRequest(
                course.id(),
                module.id(),
                "Тест по уроку",
                15,
                List.of(
                        new org.education.platform.web.dto.QuestionCreateRequest(
                                "Что означает LAZY?",
                                QuestionType.SINGLE_CHOICE,
                                1,
                                List.of(
                                        new AnswerOptionCreateRequest("Данные загружаются только при обращении", true),
                                        new AnswerOptionCreateRequest("Данные всегда загружаются сразу", false)
                                )
                        )
                )
        ));

        QuizDto quizDetails = quizService.findById(quiz.id());
        Long questionId = quizDetails.questions().get(0).id();
        Long correctOptionId = quizDetails.questions().get(0).options().stream()
                .filter(AnswerOptionDto::correct)
                .map(AnswerOptionDto::id)
                .findFirst()
                .orElseThrow();

        QuizSubmissionDto quizSubmission = quizService.submit(
                quiz.id(),
                new QuizSubmissionRequest(student.id(), List.of(new QuizAnswerRequest(questionId, List.of(correctOptionId))))
        );
        assertThat(quizSubmission.score()).isEqualTo(1);
        assertThat(quizSubmission.passed()).isTrue();

        CourseReviewDto review = courseReviewService.addReview(
                course.id(),
                new CourseReviewRequest(student.id(), 5, "Отличный курс!")
        );
        assertThat(review.rating()).isEqualTo(5);

        CourseDetailDto detail = courseService.getCourseDetail(course.id());
        assertThat(detail.modules()).hasSize(1);
        assertThat(detail.modules().get(0).lessons()).hasSize(1);
        assertThat(detail.modules().get(0).lessons().get(0).assignments()).hasSize(1);
        assertThat(detail.reviews()).hasSize(1);

        CourseUpdateRequest updateRequest = new CourseUpdateRequest(
                "Обновлённый курс",
                "Расширенное описание",
                "5 недель",
                LocalDate.now().plusWeeks(1),
                Set.of(tag.id())
        );
        var updatedCourse = courseService.updateCourse(course.id(), updateRequest);
        assertThat(updatedCourse.title()).isEqualTo("Обновлённый курс");
    }
}

