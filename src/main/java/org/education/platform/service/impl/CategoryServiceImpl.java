package org.education.platform.service.impl;

import lombok.RequiredArgsConstructor;
import org.education.platform.domain.entity.Category;
import org.education.platform.domain.repository.CategoryRepository;
import org.education.platform.exception.BadRequestException;
import org.education.platform.service.CategoryService;
import org.education.platform.web.dto.CategoryCreateRequest;
import org.education.platform.web.dto.CategoryDto;
import org.education.platform.web.mapper.CategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryDto create(CategoryCreateRequest request) {
        categoryRepository.findByNameIgnoreCase(request.name())
                .ifPresent(category -> {
                    throw new BadRequestException("Категория с таким именем уже существует");
                });
        Category category = Category.builder()
                .name(request.name())
                .build();
        return categoryMapper.toDto(categoryRepository.save(category));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDto> findAll() {
        return categoryRepository.findAll().stream()
                .map(categoryMapper::toDto)
                .toList();
    }
}


