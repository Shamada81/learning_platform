package org.education.platform.service.impl;

import lombok.RequiredArgsConstructor;
import org.education.platform.domain.entity.Assignment;
import org.education.platform.domain.entity.Submission;
import org.education.platform.domain.entity.User;
import org.education.platform.domain.enumtype.SubmissionStatus;
import org.education.platform.domain.repository.AssignmentRepository;
import org.education.platform.domain.repository.SubmissionRepository;
import org.education.platform.domain.repository.UserRepository;
import org.education.platform.exception.BadRequestException;
import org.education.platform.exception.NotFoundException;
import org.education.platform.service.SubmissionService;
import org.education.platform.web.dto.SubmissionCreateRequest;
import org.education.platform.web.dto.SubmissionDto;
import org.education.platform.web.dto.SubmissionGradeRequest;
import org.education.platform.web.mapper.SubmissionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final SubmissionMapper submissionMapper;

    @Override
    @Transactional
    public SubmissionDto submit(Long assignmentId, SubmissionCreateRequest request) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException("Задание не найдено"));
        User student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new NotFoundException("Студент не найден"));

        if (submissionRepository.existsByAssignmentIdAndStudentId(assignmentId, request.studentId())) {
            throw new BadRequestException("Студент уже отправил решение на это задание");
        }

        if (assignment.getDueDate() != null && assignment.getDueDate().isBefore(OffsetDateTime.now())) {
            throw new BadRequestException("Дедлайн задания истёк");
        }

        Submission submission = Submission.builder()
                .assignment(assignment)
                .student(student)
                .content(request.content())
                .submittedAt(OffsetDateTime.now())
                .status(SubmissionStatus.SUBMITTED)
                .build();

        assignment.getSubmissions().add(submission);
        student.getSubmissions().add(submission);

        Submission saved = submissionRepository.save(submission);
        return submissionMapper.toDto(saved);
    }

    @Override
    @Transactional
    public SubmissionDto grade(Long submissionId, SubmissionGradeRequest request) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new NotFoundException("Решение не найдено"));
        Integer maxScore = submission.getAssignment().getMaxScore();
        if (request.score() > maxScore) {
            throw new BadRequestException("Баллы не могут превышать максимальный балл задания");
        }
        submission.setScore(request.score());
        submission.setFeedback(request.feedback());
        submission.setStatus(SubmissionStatus.GRADED);
        return submissionMapper.toDto(submission);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionDto> findByAssignment(Long assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId).stream()
                .map(submissionMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionDto> findByStudent(Long studentId) {
        return submissionRepository.findByStudentId(studentId).stream()
                .map(submissionMapper::toDto)
                .toList();
    }
}


