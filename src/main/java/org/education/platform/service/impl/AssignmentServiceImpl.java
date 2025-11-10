package org.education.platform.service.impl;

import lombok.RequiredArgsConstructor;
import org.education.platform.domain.entity.Assignment;
import org.education.platform.domain.entity.Lesson;
import org.education.platform.domain.repository.AssignmentRepository;
import org.education.platform.domain.repository.LessonRepository;
import org.education.platform.exception.NotFoundException;
import org.education.platform.service.AssignmentService;
import org.education.platform.web.dto.AssignmentCreateRequest;
import org.education.platform.web.dto.AssignmentDto;
import org.education.platform.web.mapper.AssignmentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final LessonRepository lessonRepository;
    private final AssignmentMapper assignmentMapper;

    @Override
    @Transactional
    public AssignmentDto createAssignment(AssignmentCreateRequest request) {
        Lesson lesson = lessonRepository.findById(request.lessonId())
                .orElseThrow(() -> new NotFoundException("Урок не найден"));
        Assignment assignment = Assignment.builder()
                .title(request.title())
                .description(request.description())
                .dueDate(request.dueDate())
                .maxScore(request.maxScore())
                .lesson(lesson)
                .build();
        lesson.getAssignments().add(assignment);
        Assignment saved = assignmentRepository.save(assignment);
        return assignmentMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentDto> findByLesson(Long lessonId) {
        return assignmentRepository.findByLessonId(lessonId).stream()
                .map(assignmentMapper::toDto)
                .toList();
    }
}


