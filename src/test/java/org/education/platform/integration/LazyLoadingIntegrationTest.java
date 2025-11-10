package org.education.platform.integration;

import jakarta.persistence.EntityManager;
import org.education.platform.domain.enumtype.UserRole;
import org.education.platform.domain.repository.CourseRepository;
import org.education.platform.service.CategoryService;
import org.education.platform.service.CourseService;
import org.education.platform.service.ModuleService;
import org.education.platform.service.TagService;
import org.education.platform.service.UserService;
import org.education.platform.web.dto.CategoryCreateRequest;
import org.education.platform.web.dto.CourseCreateRequest;
import org.education.platform.web.dto.ModuleCreateRequest;
import org.education.platform.web.dto.TagCreateRequest;
import org.education.platform.web.dto.UserCreateRequest;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LazyLoadingIntegrationTest extends AbstractIntegrationTest {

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
    private CourseRepository courseRepository;
    @Autowired
    private EntityManager entityManager;

    @Test
    @Transactional
    void accessingLazyCollectionOutsideSessionThrowsException() {
        var teacher = userService.createUser(new UserCreateRequest(
                "Teacher Lazy " + UUID.randomUUID(),
                UUID.randomUUID() + "@lazy-teacher.org",
                UserRole.TEACHER,
                null,
                null,
                null
        ));
        var category = categoryService.create(new CategoryCreateRequest("Lazy Category " + UUID.randomUUID()));
        var tag = tagService.create(new TagCreateRequest("Lazy Tag " + UUID.randomUUID()));

        var course = courseService.createCourse(new CourseCreateRequest(
                "Lazy Course " + UUID.randomUUID(),
                "Course to test lazy loading",
                "2 недели",
                LocalDate.now().plusDays(1),
                category.id(),
                teacher.id(),
                Set.of(tag.id())
        ));

        moduleService.createModule(new ModuleCreateRequest(
                "Lazy Module",
                "Модуль для проверки ленивости",
                1,
                course.id()
        ));

        entityManager.flush();
        entityManager.clear();

        var courseEntity = courseRepository.findById(course.id()).orElseThrow();
        entityManager.detach(courseEntity);

        assertThatThrownBy(() -> courseEntity.getModules().size())
                .isInstanceOf(LazyInitializationException.class);
    }
}

