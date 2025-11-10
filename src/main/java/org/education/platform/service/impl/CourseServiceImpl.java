package org.education.platform.service.impl;

import lombok.RequiredArgsConstructor;
import org.education.platform.domain.entity.Category;
import org.education.platform.domain.entity.Course;
import org.education.platform.domain.entity.CourseModule;
import org.education.platform.domain.entity.CourseReview;
import org.education.platform.domain.entity.Tag;
import org.education.platform.domain.entity.User;
import org.education.platform.domain.enumtype.UserRole;
import org.education.platform.domain.repository.CategoryRepository;
import org.education.platform.domain.repository.CourseRepository;
import org.education.platform.domain.repository.CourseReviewRepository;
import org.education.platform.domain.repository.TagRepository;
import org.education.platform.domain.repository.UserRepository;
import org.education.platform.exception.BadRequestException;
import org.education.platform.exception.NotFoundException;
import org.education.platform.service.CourseService;
import org.education.platform.web.dto.CourseCreateRequest;
import org.education.platform.web.dto.CourseDetailDto;
import org.education.platform.web.dto.CourseDto;
import org.education.platform.web.dto.CourseUpdateRequest;
import org.education.platform.web.mapper.CourseMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;
    private final CourseReviewRepository reviewRepository;
    private final CourseMapper courseMapper;

    @Override
    @Transactional
    public CourseDto createCourse(CourseCreateRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException("Категория не найдена"));
        User teacher = userRepository.findById(request.teacherId())
                .orElseThrow(() -> new NotFoundException("Преподаватель не найден"));
        if (teacher.getRole() != UserRole.TEACHER && teacher.getRole() != UserRole.ADMIN) {
            throw new BadRequestException("Назначить курс может только преподаватель или администратор");
        }

        Set<Tag> tags = resolveTags(request.tagIds());

        Course course = Course.builder()
                .title(request.title())
                .description(request.description())
                .duration(request.duration())
                .startDate(request.startDate())
                .category(category)
                .teacher(teacher)
                .tags(tags)
                .build();

        Course saved = courseRepository.save(course);
        return courseMapper.toDto(saved);
    }

    @Override
    @Transactional
    public CourseDto updateCourse(Long courseId, CourseUpdateRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Курс не найден"));
        course.setTitle(request.title());
        course.setDescription(request.description());
        course.setDuration(request.duration());
        course.setStartDate(request.startDate());
        Set<Tag> tags = resolveTags(request.tagIds());
        course.getTags().clear();
        course.getTags().addAll(tags);
        return courseMapper.toDto(course);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseDetailDto getCourseDetail(Long courseId) {
        Course course = courseRepository.findWithStructureById(courseId)
                .orElseThrow(() -> new NotFoundException("Курс не найден"));
        List<CourseModule> modules = course.getModules().stream()
                .sorted((a, b) -> {
                    Integer indexA = a.getOrderIndex() != null ? a.getOrderIndex() : Integer.MAX_VALUE;
                    Integer indexB = b.getOrderIndex() != null ? b.getOrderIndex() : Integer.MAX_VALUE;
                    return indexA.compareTo(indexB);
                })
                .toList();
        List<CourseReview> reviews = reviewRepository.findByCourseId(courseId);
        return courseMapper.toDetailDto(course, modules, reviews);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDto> findAll() {
        return courseRepository.findAll().stream()
                .map(courseMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void deleteCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Курс не найден"));
        courseRepository.delete(course);
    }

    private Set<Tag> resolveTags(Set<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return new HashSet<>();
        }
        List<Tag> tags = tagRepository.findAllById(tagIds);
        if (tags.size() != tagIds.size()) {
            Set<Long> found = tags.stream().map(Tag::getId).collect(Collectors.toSet());
            Set<Long> missing = tagIds.stream()
                    .filter(id -> !found.contains(id))
                    .collect(Collectors.toSet());
            throw new NotFoundException("Не найдены теги: " + missing);
        }
        return new HashSet<>(tags);
    }
}

