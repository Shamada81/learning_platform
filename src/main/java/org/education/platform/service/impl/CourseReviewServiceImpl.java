package org.education.platform.service.impl;

import lombok.RequiredArgsConstructor;
import org.education.platform.domain.entity.Course;
import org.education.platform.domain.entity.CourseReview;
import org.education.platform.domain.entity.User;
import org.education.platform.domain.repository.CourseRepository;
import org.education.platform.domain.repository.CourseReviewRepository;
import org.education.platform.domain.repository.EnrollmentRepository;
import org.education.platform.domain.repository.UserRepository;
import org.education.platform.exception.BadRequestException;
import org.education.platform.exception.NotFoundException;
import org.education.platform.service.CourseReviewService;
import org.education.platform.web.dto.CourseReviewDto;
import org.education.platform.web.dto.CourseReviewRequest;
import org.education.platform.web.mapper.CourseReviewMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseReviewServiceImpl implements CourseReviewService {

    private final CourseReviewRepository reviewRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseReviewMapper reviewMapper;

    @Override
    @Transactional
    public CourseReviewDto addReview(Long courseId, CourseReviewRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Курс не найден"));
        User student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new NotFoundException("Студент не найден"));

        if (!enrollmentRepository.existsByCourseIdAndStudentId(courseId, student.getId())) {
            throw new BadRequestException("Студент должен быть записан на курс, чтобы оставить отзыв");
        }

        reviewRepository.findByCourseIdAndStudentId(courseId, student.getId())
                .ifPresent(review -> {
                    throw new BadRequestException("Отзыв уже существует");
                });

        CourseReview review = CourseReview.builder()
                .course(course)
                .student(student)
                .rating(request.rating())
                .comment(request.comment())
                .build();

        CourseReview saved = reviewRepository.save(review);
        course.getReviews().add(saved);
        student.getReviews().add(saved);
        return reviewMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseReviewDto> findByCourse(Long courseId) {
        return reviewRepository.findByCourseId(courseId).stream()
                .map(reviewMapper::toDto)
                .toList();
    }
}


