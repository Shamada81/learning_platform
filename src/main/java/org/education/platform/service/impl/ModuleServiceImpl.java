package org.education.platform.service.impl;

import lombok.RequiredArgsConstructor;
import org.education.platform.domain.entity.Course;
import org.education.platform.domain.entity.CourseModule;
import org.education.platform.domain.repository.CourseModuleRepository;
import org.education.platform.domain.repository.CourseRepository;
import org.education.platform.exception.NotFoundException;
import org.education.platform.service.ModuleService;
import org.education.platform.web.dto.ModuleCreateRequest;
import org.education.platform.web.dto.ModuleDto;
import org.education.platform.web.mapper.ModuleMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ModuleServiceImpl implements ModuleService {

    private final CourseModuleRepository moduleRepository;
    private final CourseRepository courseRepository;
    private final ModuleMapper moduleMapper;

    @Override
    @Transactional
    public ModuleDto createModule(ModuleCreateRequest request) {
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new NotFoundException("Курс не найден"));
        CourseModule module = CourseModule.builder()
                .title(request.title())
                .description(request.description())
                .orderIndex(request.orderIndex())
                .course(course)
                .build();
        course.getModules().add(module);
        CourseModule saved = moduleRepository.save(module);
        return moduleMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ModuleDto> findByCourse(Long courseId) {
        return moduleRepository.findByCourseIdOrderByOrderIndex(courseId).stream()
                .sorted(Comparator.comparing(module -> module.getOrderIndex() != null ? module.getOrderIndex() : Integer.MAX_VALUE))
                .map(moduleMapper::toDto)
                .toList();
    }
}


