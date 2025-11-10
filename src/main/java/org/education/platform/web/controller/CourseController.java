package org.education.platform.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.education.platform.service.CourseService;
import org.education.platform.web.dto.CourseCreateRequest;
import org.education.platform.web.dto.CourseDetailDto;
import org.education.platform.web.dto.CourseDto;
import org.education.platform.web.dto.CourseUpdateRequest;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseDto createCourse(@Valid @RequestBody CourseCreateRequest request) {
        return courseService.createCourse(request);
    }

    @PutMapping("/{courseId}")
    public CourseDto updateCourse(@PathVariable Long courseId, @Valid @RequestBody CourseUpdateRequest request) {
        return courseService.updateCourse(courseId, request);
    }

    @GetMapping
    public List<CourseDto> getCourses() {
        return courseService.findAll();
    }

    @GetMapping("/{courseId}")
    public CourseDetailDto getCourse(@PathVariable Long courseId) {
        return courseService.getCourseDetail(courseId);
    }

    @DeleteMapping("/{courseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCourse(@PathVariable Long courseId) {
        courseService.deleteCourse(courseId);
    }
}


