package org.education.platform.service.impl;

import lombok.RequiredArgsConstructor;
import org.education.platform.domain.entity.CourseModule;
import org.education.platform.domain.entity.Lesson;
import org.education.platform.domain.repository.CourseModuleRepository;
import org.education.platform.domain.repository.LessonRepository;
import org.education.platform.exception.NotFoundException;
import org.education.platform.service.LessonService;
import org.education.platform.web.dto.LessonCreateRequest;
import org.education.platform.web.dto.LessonDto;
import org.education.platform.web.mapper.LessonMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LessonServiceImpl implements LessonService {

    private final LessonRepository lessonRepository;
    private final CourseModuleRepository moduleRepository;
    private final LessonMapper lessonMapper;

    @Override
    @Transactional
    public LessonDto createLesson(LessonCreateRequest request) {
        CourseModule module = moduleRepository.findById(request.moduleId())
                .orElseThrow(() -> new NotFoundException("Модуль не найден"));
        Lesson lesson = Lesson.builder()
                .title(request.title())
                .content(request.content())
                .videoUrl(request.videoUrl())
                .module(module)
                .build();
        module.getLessons().add(lesson);
        Lesson saved = lessonRepository.save(lesson);
        return lessonMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonDto> findByModule(Long moduleId) {
        return lessonRepository.findByModuleIdOrderByCreatedAt(moduleId).stream()
                .sorted(Comparator.comparing(Lesson::getCreatedAt))
                .map(lessonMapper::toDto)
                .toList();
    }
}


