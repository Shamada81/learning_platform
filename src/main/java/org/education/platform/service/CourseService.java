package org.education.platform.service;

import org.education.platform.web.dto.CourseCreateRequest;
import org.education.platform.web.dto.CourseDetailDto;
import org.education.platform.web.dto.CourseDto;
import org.education.platform.web.dto.CourseUpdateRequest;

import java.util.List;

public interface CourseService {

    CourseDto createCourse(CourseCreateRequest request);

    CourseDto updateCourse(Long courseId, CourseUpdateRequest request);

    CourseDetailDto getCourseDetail(Long courseId);

    List<CourseDto> findAll();

    void deleteCourse(Long courseId);
}


