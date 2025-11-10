package org.education.platform.service.impl;

import lombok.RequiredArgsConstructor;
import org.education.platform.domain.entity.Profile;
import org.education.platform.domain.entity.User;
import org.education.platform.domain.enumtype.UserRole;
import org.education.platform.domain.repository.UserRepository;
import org.education.platform.exception.BadRequestException;
import org.education.platform.exception.NotFoundException;
import org.education.platform.service.UserService;
import org.education.platform.web.dto.UserCreateRequest;
import org.education.platform.web.dto.UserDto;
import org.education.platform.web.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public UserDto createUser(UserCreateRequest request) {
        userRepository.findByEmail(request.email())
                .ifPresent(user -> {
                    throw new BadRequestException("Пользователь с таким email уже существует");
                });

        User user = User.builder()
                .fullName(request.fullName())
                .email(request.email())
                .role(request.role())
                .build();

        if (StringUtils.hasText(request.bio()) || StringUtils.hasText(request.avatarUrl()) || StringUtils.hasText(request.phone())) {
            Profile profile = Profile.builder()
                    .user(user)
                    .bio(request.bio())
                    .avatarUrl(request.avatarUrl())
                    .phone(request.phone())
                    .build();
            user.setProfile(profile);
        }

        User saved = userRepository.save(user);
        return userMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
        return userMapper.toDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> findAll() {
        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> findByRole(UserRole role) {
        return userRepository.findByRole(role).stream()
                .map(userMapper::toDto)
                .toList();
    }
}

