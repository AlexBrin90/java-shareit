package ru.practicum.shareit.user.service;

import ru.practicum.shareit.user.dto.NewUserDto;
import ru.practicum.shareit.user.dto.UpdateUserDto;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.model.User;

import java.util.List;

public interface UserService {
    List<UserDto> getAll();

    UserDto create(NewUserDto dto);

    UserDto update(Long userId, UpdateUserDto dto);

    UserDto getById(Long userId);

    User getEntityById(Long userId);

    void delete(Long userId);
}
