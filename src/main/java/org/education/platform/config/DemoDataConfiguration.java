package org.education.platform.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.education.platform.domain.enumtype.QuestionType;
import org.education.platform.domain.enumtype.UserRole;
import org.education.platform.domain.repository.UserRepository;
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
import org.education.platform.web.dto.AssignmentCreateRequest;
import org.education.platform.web.dto.AssignmentDto;
import org.education.platform.web.dto.CategoryCreateRequest;
import org.education.platform.web.dto.CategoryDto;
import org.education.platform.web.dto.CourseCreateRequest;
import org.education.platform.web.dto.CourseDto;
import org.education.platform.web.dto.CourseReviewRequest;
import org.education.platform.web.dto.EnrollmentRequest;
import org.education.platform.web.dto.LessonCreateRequest;
import org.education.platform.web.dto.ModuleCreateRequest;
import org.education.platform.web.dto.QuizAnswerRequest;
import org.education.platform.web.dto.QuizCreateRequest;
import org.education.platform.web.dto.QuizSubmissionRequest;
import org.education.platform.web.dto.SubmissionCreateRequest;
import org.education.platform.web.dto.SubmissionGradeRequest;
import org.education.platform.web.dto.TagCreateRequest;
import org.education.platform.web.dto.TagDto;
import org.education.platform.web.dto.UserCreateRequest;
import org.education.platform.web.dto.UserDto;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

@Slf4j
@Configuration
@Profile("dev")
@RequiredArgsConstructor
public class DemoDataConfiguration {

    private final UserRepository userRepository;
    private final UserService userService;
    private final CategoryService categoryService;
    private final TagService tagService;
    private final CourseService courseService;
    private final ModuleService moduleService;
    private final LessonService lessonService;
    private final AssignmentService assignmentService;
    private final EnrollmentService enrollmentService;
    private final SubmissionService submissionService;
    private final QuizService quizService;
    private final CourseReviewService courseReviewService;

    @Bean
    CommandLineRunner demoDataInitializer() {
        return args -> initializeDemoData();
    }

    @Transactional
    void initializeDemoData() {
        if (userRepository.count() > 0) {
            log.info("Демо-данные уже существуют, пропускаем инициализацию.");
            return;
        }

        log.info("Создаём демо-данные для учебной платформы...");

        UserDto teacher = userService.createUser(new UserCreateRequest(
                "Анна Преподаватель",
                "teacher@platform.local",
                UserRole.TEACHER,
                "Эксперт по Hibernate",
                null,
                null
        ));

        UserDto student = userService.createUser(new UserCreateRequest(
                "Иван Студент",
                "student@platform.local",
                UserRole.STUDENT,
                "Начинающий Java-разработчик",
                null,
                null
        ));

        CategoryDto category = categoryService.create(new CategoryCreateRequest("ORM и базы данных"));
        TagDto tagHibernate = tagService.create(new TagCreateRequest("Hibernate"));
        TagDto tagJPA = tagService.create(new TagCreateRequest("JPA"));

        CourseDto course = courseService.createCourse(new CourseCreateRequest(
                "Практика ORM и Hibernate",
                "Полный курс по работе с ORM, связям и ленивой загрузке.",
                "6 недель",
                LocalDate.now().plusDays(7),
                category.id(),
                teacher.id(),
                Set.of(tagHibernate.id(), tagJPA.id())
        ));

        var module = moduleService.createModule(new ModuleCreateRequest(
                "Введение в ORM",
                "Основные принципы объектно-реляционного отображения.",
                1,
                course.id()
        ));

        var lesson = lessonService.createLesson(new LessonCreateRequest(
                "Основы Hibernate",
                """
                        В этом уроке рассматриваются базовые концепции Hibernate:
                        - настройка SessionFactory
                        - жизненный цикл сущностей
                        - стратегии загрузки связей
                        """,
                "https://example.com/video/hibernate-intro",
                module.id()
        ));

        AssignmentDto assignment = assignmentService.createAssignment(new AssignmentCreateRequest(
                "Настройка Hibernate в проекте",
                "Подготовьте Spring Boot проект, подключите Hibernate и создайте первые сущности.",
                OffsetDateTime.now().plusDays(5),
                100,
                lesson.id()
        ));

        enrollmentService.enroll(course.id(), new EnrollmentRequest(student.id()));

        var submission = submissionService.submit(
                assignment.id(),
                new SubmissionCreateRequest(student.id(), "Репозиторий с решением: https://github.com/student/hw1")
        );

        submissionService.grade(submission.id(), new SubmissionGradeRequest(95, "Отличная работа, хорошая структура проекта"));

        var quiz = quizService.createQuiz(new QuizCreateRequest(
                course.id(),
                module.id(),
                "Тест по базовым понятиям Hibernate",
                20,
                List.of(
                        new org.education.platform.web.dto.QuestionCreateRequest(
                                "Какой тип связи лучше всего описывает \"многие ко многим\"?",
                                QuestionType.SINGLE_CHOICE,
                                1,
                                List.of(
                                        new AnswerOptionCreateRequest("Association через вспомогательную таблицу", true),
                                        new AnswerOptionCreateRequest("Наследование сущностей", false),
                                        new AnswerOptionCreateRequest("Простое поле с внешним ключом", false)
                                )
                        ),
                        new org.education.platform.web.dto.QuestionCreateRequest(
                                "Выберите все верные утверждения о ленивой загрузке",
                                QuestionType.MULTIPLE_CHOICE,
                                2,
                                List.of(
                                        new AnswerOptionCreateRequest("Ленивая загрузка откладывает получение данных до обращения к ним", true),
                                        new AnswerOptionCreateRequest("Для коллекций @OneToMany по умолчанию используется LAZY", true),
                                        new AnswerOptionCreateRequest("Ленивая загрузка недоступна в JPA", false)
                                )
                        )
                )
        ));

        var quizDetails = quizService.findById(quiz.id());

        var answers = quizDetails.questions().stream()
                .map(question -> {
                    List<Long> selected = question.options().stream()
                            .filter(org.education.platform.web.dto.AnswerOptionDto::correct)
                            .map(org.education.platform.web.dto.AnswerOptionDto::id)
                            .toList();
                    return new QuizAnswerRequest(question.id(), selected);
                })
                .toList();

        quizService.submit(quiz.id(), new QuizSubmissionRequest(student.id(), answers));

        courseReviewService.addReview(course.id(), new CourseReviewRequest(
                student.id(),
                5,
                "Замечательный курс! Теперь я понимаю Hibernate гораздо лучше."
        ));

        log.info("Демо-данные успешно созданы.");
    }
}


