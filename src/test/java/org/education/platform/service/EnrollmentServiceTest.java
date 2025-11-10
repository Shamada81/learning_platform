package org.education.platform.service;

import org.education.platform.domain.enumtype.UserRole;
import org.education.platform.exception.BadRequestException;
import org.education.platform.integration.AbstractIntegrationTest;
import org.education.platform.web.dto.CategoryCreateRequest;
import org.education.platform.web.dto.CourseCreateRequest;
import org.education.platform.web.dto.CourseDto;
import org.education.platform.web.dto.EnrollmentRequest;
import org.education.platform.web.dto.TagCreateRequest;
import org.education.platform.web.dto.TagDto;
import org.education.platform.web.dto.UserCreateRequest;
import org.education.platform.web.dto.UserDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnrollmentServiceTest extends AbstractIntegrationTest {

    @Autowired
    private UserService userService;
    @Autowired
    private CourseService courseService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private TagService tagService;
    @Autowired
    private EnrollmentService enrollmentService;

    @Test
    void duplicateEnrollmentIsRejected() {
        UserDto teacher = createUser(UserRole.TEACHER);
        UserDto student = createUser(UserRole.STUDENT);
        CourseDto course = createCourse(teacher);

        var enrollment = enrollmentService.enroll(course.id(), new EnrollmentRequest(student.id()));
        assertThat(enrollment).isNotNull();
        assertThat(enrollment.studentId()).isEqualTo(student.id());

        assertThrows(BadRequestException.class, () ->
                enrollmentService.enroll(course.id(), new EnrollmentRequest(student.id())));
    }

    private UserDto createUser(UserRole role) {
        return userService.createUser(new UserCreateRequest(
                role.name() + " " + UUID.randomUUID(),
                UUID.randomUUID() + "@test.local",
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
                "3 недели",
                LocalDate.now().plusDays(5),
                category.id(),
                teacher.id(),
                Set.of(tag.id())
        ));
    }
}


