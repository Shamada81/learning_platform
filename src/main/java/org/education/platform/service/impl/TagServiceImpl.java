package org.education.platform.service.impl;

import lombok.RequiredArgsConstructor;
import org.education.platform.domain.entity.Tag;
import org.education.platform.domain.repository.TagRepository;
import org.education.platform.exception.BadRequestException;
import org.education.platform.service.TagService;
import org.education.platform.web.dto.TagCreateRequest;
import org.education.platform.web.dto.TagDto;
import org.education.platform.web.mapper.TagMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;
    private final TagMapper tagMapper;

    @Override
    @Transactional
    public TagDto create(TagCreateRequest request) {
        tagRepository.findByNameIgnoreCase(request.name())
                .ifPresent(tag -> {
                    throw new BadRequestException("Тег с таким именем уже существует");
                });
        Tag tag = Tag.builder()
                .name(request.name())
                .build();
        return tagMapper.toDto(tagRepository.save(tag));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagDto> findAll() {
        return tagRepository.findAll().stream()
                .map(tagMapper::toDto)
                .toList();
    }
}


