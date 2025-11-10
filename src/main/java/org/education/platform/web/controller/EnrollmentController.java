package org.education.platform.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.education.platform.service.EnrollmentService;
import org.education.platform.web.dto.EnrollmentDto;
import org.education.platform.web.dto.EnrollmentRequest;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping("/courses/{courseId}/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentDto enroll(@PathVariable Long courseId, @Valid @RequestBody EnrollmentRequest request) {
        return enrollmentService.enroll(courseId, request);
    }

    @DeleteMapping("/courses/{courseId}/enrollments/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unenroll(@PathVariable Long courseId, @PathVariable Long studentId) {
        enrollmentService.unenroll(courseId, studentId);
    }

    @GetMapping("/courses/{courseId}/enrollments")
    public List<EnrollmentDto> getCourseEnrollments(@PathVariable Long courseId) {
        return enrollmentService.findByCourse(courseId);
    }

    @GetMapping("/users/{studentId}/enrollments")
    public List<EnrollmentDto> getStudentEnrollments(@PathVariable Long studentId) {
        return enrollmentService.findByStudent(studentId);
    }
}


