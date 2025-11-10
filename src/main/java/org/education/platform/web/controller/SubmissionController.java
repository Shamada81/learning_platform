package org.education.platform.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.education.platform.service.SubmissionService;
import org.education.platform.web.dto.SubmissionCreateRequest;
import org.education.platform.web.dto.SubmissionDto;
import org.education.platform.web.dto.SubmissionGradeRequest;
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
@RequestMapping("/api")
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping("/assignments/{assignmentId}/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionDto submit(@PathVariable Long assignmentId, @Valid @RequestBody SubmissionCreateRequest request) {
        return submissionService.submit(assignmentId, request);
    }

    @PostMapping("/submissions/{submissionId}/grade")
    public SubmissionDto grade(@PathVariable Long submissionId, @Valid @RequestBody SubmissionGradeRequest request) {
        return submissionService.grade(submissionId, request);
    }

    @GetMapping("/assignments/{assignmentId}/submissions")
    public List<SubmissionDto> getSubmissionsByAssignment(@PathVariable Long assignmentId) {
        return submissionService.findByAssignment(assignmentId);
    }

    @GetMapping("/users/{studentId}/submissions")
    public List<SubmissionDto> getSubmissionsByStudent(@PathVariable Long studentId) {
        return submissionService.findByStudent(studentId);
    }
}


