package org.education.platform.service;

import org.education.platform.web.dto.CategoryCreateRequest;
import org.education.platform.web.dto.CategoryDto;

import java.util.List;

public interface CategoryService {

    CategoryDto create(CategoryCreateRequest request);

    List<CategoryDto> findAll();
}


