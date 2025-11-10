package org.education.platform.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.education.platform.service.ModuleService;
import org.education.platform.web.dto.ModuleCreateRequest;
import org.education.platform.web.dto.ModuleDto;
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
public class ModuleController {

    private final ModuleService moduleService;

    @PostMapping("/modules")
    @ResponseStatus(HttpStatus.CREATED)
    public ModuleDto createModule(@Valid @RequestBody ModuleCreateRequest request) {
        return moduleService.createModule(request);
    }

    @GetMapping("/courses/{courseId}/modules")
    public List<ModuleDto> getModules(@PathVariable Long courseId) {
        return moduleService.findByCourse(courseId);
    }
}


