package org.education.platform.service;

import org.education.platform.domain.enumtype.UserRole;
import org.education.platform.web.dto.UserCreateRequest;
import org.education.platform.web.dto.UserDto;

import java.util.List;

public interface UserService {

    UserDto createUser(UserCreateRequest request);

    UserDto findById(Long id);

    List<UserDto> findAll();

    List<UserDto> findByRole(UserRole role);
}

