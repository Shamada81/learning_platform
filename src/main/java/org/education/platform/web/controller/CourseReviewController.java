package org.education.platform.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.education.platform.service.CourseReviewService;
import org.education.platform.web.dto.CourseReviewDto;
import org.education.platform.web.dto.CourseReviewRequest;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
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
@RequestMapping("/api/courses/{courseId}/reviews")
public class CourseReviewController {

    private final CourseReviewService reviewService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseReviewDto createReview(@PathVariable Long courseId, @Valid @RequestBody CourseReviewRequest request) {
        return reviewService.addReview(courseId, request);
    }

    @GetMapping
    public List<CourseReviewDto> getReviews(@PathVariable Long courseId) {
        return reviewService.findByCourse(courseId);
    }
}


