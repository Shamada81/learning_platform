package org.education.platform.service;

import org.education.platform.domain.enumtype.UserRole;
import org.education.platform.exception.BadRequestException;
import org.education.platform.integration.AbstractIntegrationTest;
import org.education.platform.web.dto.AssignmentCreateRequest;
import org.education.platform.web.dto.AssignmentDto;
import org.education.platform.web.dto.CategoryCreateRequest;
import org.education.platform.web.dto.CourseCreateRequest;
import org.education.platform.web.dto.CourseDto;
import org.education.platform.web.dto.LessonCreateRequest;
import org.education.platform.web.dto.ModuleCreateRequest;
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
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SubmissionServiceTest extends AbstractIntegrationTest {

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
    private LessonService lessonService;
    @Autowired
    private AssignmentService assignmentService;
    @Autowired
    private SubmissionService submissionService;

    @Test
    void submissionBusinessRules() {
        UserDto teacher = createUser(UserRole.TEACHER);
        UserDto student = createUser(UserRole.STUDENT);
        AssignmentDto assignment = createAssignment(teacher);

        SubmissionDto submission = submissionService.submit(
                assignment.id(),
                new SubmissionCreateRequest(student.id(), "Решение")
        );
        assertThat(submission.assignmentId()).isEqualTo(assignment.id());

        assertThrows(BadRequestException.class, () ->
                submissionService.submit(assignment.id(), new SubmissionCreateRequest(student.id(), "Повтор")));

        assertThrows(BadRequestException.class, () ->
                submissionService.grade(submission.id(), new SubmissionGradeRequest(200, "Слишком много баллов")));

        SubmissionDto graded = submissionService.grade(submission.id(), new SubmissionGradeRequest(90, "Хорошо"));
        assertThat(graded.score()).isEqualTo(90);
    }

    private UserDto createUser(UserRole role) {
        return userService.createUser(new UserCreateRequest(
                role.name() + " " + UUID.randomUUID(),
                UUID.randomUUID() + "@submissions.test",
                role,
                null,
                null,
                null
        ));
    }

    private AssignmentDto createAssignment(UserDto teacher) {
        var category = categoryService.create(new CategoryCreateRequest("Категория-" + UUID.randomUUID()));
        TagDto tag = tagService.create(new TagCreateRequest("Тег-" + UUID.randomUUID()));

        CourseDto course = courseService.createCourse(new CourseCreateRequest(
                "Курс-" + UUID.randomUUID(),
                "Описание курса",
                "4 недели",
                LocalDate.now().plusDays(3),
                category.id(),
                teacher.id(),
                Set.of(tag.id())
        ));

        var module = moduleService.createModule(new ModuleCreateRequest(
                "Модуль-" + UUID.randomUUID(),
                null,
                1,
                course.id()
        ));

        var lesson = lessonService.createLesson(new LessonCreateRequest(
                "Урок-" + UUID.randomUUID(),
                "Контент урока",
                null,
                module.id()
        ));

        return assignmentService.createAssignment(new AssignmentCreateRequest(
                "Задание-" + UUID.randomUUID(),
                "Сделайте что-то важное",
                OffsetDateTime.now().plusDays(2),
                100,
                lesson.id()
        ));
    }
}


