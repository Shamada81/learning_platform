package org.education.platform.service;

import org.education.platform.web.dto.ModuleCreateRequest;
import org.education.platform.web.dto.ModuleDto;

import java.util.List;

public interface ModuleService {

    ModuleDto createModule(ModuleCreateRequest request);

    List<ModuleDto> findByCourse(Long courseId);
}


