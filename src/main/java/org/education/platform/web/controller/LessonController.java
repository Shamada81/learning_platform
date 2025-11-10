package org.education.platform.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.education.platform.service.LessonService;
import org.education.platform.web.dto.LessonCreateRequest;
import org.education.platform.web.dto.LessonDto;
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
public class LessonController {

    private final LessonService lessonService;

    @PostMapping("/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public LessonDto createLesson(@Valid @RequestBody LessonCreateRequest request) {
        return lessonService.createLesson(request);
    }

    @GetMapping("/modules/{moduleId}/lessons")
    public List<LessonDto> getLessons(@PathVariable Long moduleId) {
        return lessonService.findByModule(moduleId);
    }
}


