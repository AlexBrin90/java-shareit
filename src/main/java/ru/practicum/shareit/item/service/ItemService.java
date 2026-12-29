package ru.practicum.shareit.item.service;

import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDetailsDto;
import ru.practicum.shareit.item.dto.NewCommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.NewItemDto;
import ru.practicum.shareit.item.dto.OwnerItemDto;
import ru.practicum.shareit.item.dto.UpdateItemDto;

import java.util.List;

public interface ItemService {
    ItemDto create(Long userId, NewItemDto dto);

    ItemDto update(Long userId, Long itemId, UpdateItemDto dto);

    ItemDetailsDto getById(Long userId, Long itemId);

    CommentDto addComment(Long userId, Long itemId, NewCommentDto dto);

    List<OwnerItemDto> getByOwner(Long userId);

    List<ItemDto> search(String text);
}
