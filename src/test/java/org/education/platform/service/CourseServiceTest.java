package org.education.platform.service;

import org.education.platform.domain.enumtype.UserRole;
import org.education.platform.exception.BadRequestException;
import org.education.platform.integration.AbstractIntegrationTest;
import org.education.platform.web.dto.CategoryCreateRequest;
import org.education.platform.web.dto.CourseCreateRequest;
import org.education.platform.web.dto.TagCreateRequest;
import org.education.platform.web.dto.TagDto;
import org.education.platform.web.dto.UserCreateRequest;
import org.education.platform.web.dto.UserDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

class CourseServiceTest extends AbstractIntegrationTest {

    @Autowired
    private UserService userService;
    @Autowired
    private CourseService courseService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private TagService tagService;

    @Test
    void onlyTeacherOrAdminCanCreateCourse() {
        UserDto student = userService.createUser(new UserCreateRequest(
                "Студент " + UUID.randomUUID(),
                UUID.randomUUID() + "@student.local",
                UserRole.STUDENT,
                null,
                null,
                null
        ));

        var category = categoryService.create(new CategoryCreateRequest("Категория-" + UUID.randomUUID()));
        TagDto tag = tagService.create(new TagCreateRequest("Тег-" + UUID.randomUUID()));

        assertThrows(BadRequestException.class, () -> courseService.createCourse(new CourseCreateRequest(
                "Курс-" + UUID.randomUUID(),
                "Описание курса",
                "2 недели",
                LocalDate.now().plusDays(10),
                category.id(),
                student.id(),
                Set.of(tag.id())
        )));
    }
}


