package ru.practicum.shareit.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.BadRequestException;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.dto.NewUserDto;
import ru.practicum.shareit.user.dto.UpdateUserDto;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.mapper.UserMapper;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserRepository;

import java.util.List;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public List<UserDto> getAll() {
        List<UserDto> usersDto = userRepository.findAll().stream()
                .map(UserMapper::toDto)
                .toList();
        log.info("Получен полный список всех пользователей");
        return usersDto;
    }

    @Override
    @Transactional
    public UserDto create(NewUserDto dto) {
        if (userRepository.findByEmailIgnoreCase(dto.getEmail()).isPresent()) {
            throw new ConflictException("Email " + dto.getEmail() + " уже используется");
        }
        User user = UserMapper.toModel(dto);
        User savedUser = userRepository.save(user);
        log.debug("Пользователь с id {} создан", savedUser.getId());
        return UserMapper.toDto(savedUser);
    }

    @Override
    @Transactional
    public UserDto update(Long userId, UpdateUserDto dto) {
        User user = getEntityById(userId);

        if (dto.getName() != null) {
            if (dto.getName().isBlank()) {
                throw new BadRequestException("Поле name не может быть пустым");
            }
            user.setName(dto.getName());
        }

        if (dto.getEmail() != null) {
            if (dto.getEmail().isBlank()) {
                throw new BadRequestException("Поле email не может быть пустым");
            }

            String email = dto.getEmail();
            userRepository.findByEmailIgnoreCase(email)
                .filter(foundUser -> !foundUser.getId().equals(userId))
                .ifPresent(foundUser -> {
                    throw new ConflictException("Пользователь с email " + email + " уже зарегистрирован");
                });
            user.setEmail(email);
        }
        return UserMapper.toDto(userRepository.save(user));
    }

    @Override
    public UserDto getById(Long userId) {
        return UserMapper.toDto(getEntityById(userId));
    }

    @Override
    public User getEntityById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));
    }

    @Override
    @Transactional
    public void delete(Long userId) {
        getEntityById(userId);
        userRepository.deleteById(userId);
    }
}
