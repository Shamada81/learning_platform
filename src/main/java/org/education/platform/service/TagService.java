package org.education.platform.service;

import org.education.platform.web.dto.TagCreateRequest;
import org.education.platform.web.dto.TagDto;

import java.util.List;

public interface TagService {

    TagDto create(TagCreateRequest request);

    List<TagDto> findAll();
}


