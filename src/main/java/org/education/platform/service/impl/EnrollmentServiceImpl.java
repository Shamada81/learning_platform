package org.education.platform.service.impl;

import lombok.RequiredArgsConstructor;
import org.education.platform.domain.entity.Course;
import org.education.platform.domain.entity.Enrollment;
import org.education.platform.domain.entity.User;
import org.education.platform.domain.enumtype.UserRole;
import org.education.platform.domain.repository.CourseRepository;
import org.education.platform.domain.repository.EnrollmentRepository;
import org.education.platform.domain.repository.UserRepository;
import org.education.platform.exception.BadRequestException;
import org.education.platform.exception.NotFoundException;
import org.education.platform.service.EnrollmentService;
import org.education.platform.web.dto.EnrollmentDto;
import org.education.platform.web.dto.EnrollmentRequest;
import org.education.platform.web.mapper.EnrollmentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentMapper enrollmentMapper;

    @Override
    @Transactional
    public EnrollmentDto enroll(Long courseId, EnrollmentRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Курс не найден"));
        User student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new NotFoundException("Студент не найден"));
        if (student.getRole() != UserRole.STUDENT && student.getRole() != UserRole.ADMIN) {
            throw new BadRequestException("Записаться на курс может только студент или администратор");
        }
        if (enrollmentRepository.existsByCourseIdAndStudentId(courseId, request.studentId())) {
            throw new BadRequestException("Студент уже записан на этот курс");
        }
        Enrollment enrollment = Enrollment.builder()
                .course(course)
                .student(student)
                .build();
        Enrollment saved = enrollmentRepository.save(enrollment);
        course.getEnrollments().add(saved);
        student.getEnrollments().add(saved);
        return enrollmentMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void unenroll(Long courseId, Long studentId) {
        Enrollment enrollment = enrollmentRepository.findByCourseIdAndStudentId(courseId, studentId)
                .orElseThrow(() -> new NotFoundException("Запись не найдена"));
        enrollmentRepository.delete(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentDto> findByCourse(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId).stream()
                .map(enrollmentMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentDto> findByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId).stream()
                .map(enrollmentMapper::toDto)
                .toList();
    }
}


