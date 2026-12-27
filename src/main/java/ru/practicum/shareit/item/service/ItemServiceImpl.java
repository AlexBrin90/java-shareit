package ru.practicum.shareit.item.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.booking.repository.BookingRepository;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.repository.CommentRepository;
import ru.practicum.shareit.exception.BadRequestException;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDetailsDto;
import ru.practicum.shareit.item.dto.NewCommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.NewItemDto;
import ru.practicum.shareit.item.dto.OwnerItemDto;
import ru.practicum.shareit.item.dto.UpdateItemDto;
import ru.practicum.shareit.item.mapper.ItemMapper;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemRepository;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.service.UserService;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@Slf4j
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final BookingRepository bookingRepository;
    private final CommentRepository commentRepository;
    private final UserService userService;

    @Override
    @Transactional
    public ItemDto create(Long userId, NewItemDto dto) {
        User owner = userService.getEntityById(userId);
        Item item = ItemMapper.toModel(dto, owner);
        Item savedItem = itemRepository.save(item);
        log.debug("Создана вещь с id {}", savedItem.getId());
        return ItemMapper.toItemDto(savedItem);
    }

    @Override
    @Transactional
    public ItemDto update(Long userId, Long itemId, UpdateItemDto dto) {
        Item item = getEntityById(itemId);

        if (!item.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("Редактировать вещь может только её владелец");
        }

        if (dto.getName() != null) {
            if (dto.getName().isBlank()) {
                throw new BadRequestException("Поле name не может быть пустым");
            }
            item.setName(dto.getName());
        }

        if (dto.getDescription() != null) {
            if (dto.getDescription().isBlank()) {
                throw new BadRequestException("Поле description не может быть пустым");
            }
            item.setDescription(dto.getDescription());
        }

        if (dto.getAvailable() != null) {
            item.setAvailable(dto.getAvailable());
        }

        return ItemMapper.toItemDto(itemRepository.save(item));
    }

    @Override
    public ItemDetailsDto getById(Long userId, Long itemId) {
        Item item = getEntityById(itemId);
        ItemData data = loadData(List.of(itemId), item.getOwner().getId().equals(userId));
        return new ItemDetailsDto(itemId, item.getName(), item.getDescription(), item.isAvailable(),
                ItemMapper.getRequestId(item), data.last().get(itemId), data.next().get(itemId),
                data.comments().getOrDefault(itemId, List.of()));
    }

    @Override
    public List<OwnerItemDto> getByOwner(Long userId) {
        userService.getEntityById(userId);
        List<Item> items = itemRepository.findByOwnerIdOrderById(userId);
        if (items.isEmpty()) {
            return List.of();
        }
        ItemData data = loadData(items.stream().map(Item::getId).toList(), true);
        return items.stream().map(item -> new OwnerItemDto(item.getId(), item.getName(), item.getDescription(),
                item.isAvailable(), ItemMapper.getRequestId(item), data.last().get(item.getId()),
                data.next().get(item.getId()), data.comments().getOrDefault(item.getId(), List.of()))).toList();
    }

    @Override
    public List<ItemDto> search(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return itemRepository.search(text).stream().map(ItemMapper::toItemDto).toList();
    }

    @Override
    @Transactional
    public CommentDto addComment(Long userId, Long itemId, NewCommentDto dto) {
        Item item = getEntityById(itemId);
        User author = userService.getEntityById(userId);
        LocalDateTime now = LocalDateTime.now();
        if (!bookingRepository.existsByItemIdAndBookerIdAndStatusAndEndLessThanEqual(
                itemId, userId, BookingStatus.APPROVED, now)) {
            throw new BadRequestException("Отзыв можно оставить только после завершения аренды");
        }
        Comment comment = new Comment();
        comment.setItem(item);
        comment.setAuthor(author);
        comment.setCreated(now);
        comment.setText(dto.text());
        return CommentDto.from(commentRepository.save(comment));
    }

    private ItemData loadData(List<Long> ids, boolean owner) {
        Map<Long, List<CommentDto>> comments = commentRepository.findByItemIdInOrderByCreated(ids).stream()
                .collect(Collectors.groupingBy(c -> c.getItem().getId(),
                        Collectors.mapping(CommentDto::from, Collectors.toList())));
        Map<Long, LocalDateTime> last = new HashMap<>();
        Map<Long, LocalDateTime> next = new HashMap<>();
        if (owner) {
            LocalDateTime now = LocalDateTime.now();
            for (Booking booking : bookingRepository.findByItemIdInAndStatusOrderByStart(ids, BookingStatus.APPROVED)) {
                Long id = booking.getItem().getId();
                if (booking.getStart().isAfter(now)) {
                    next.putIfAbsent(id, booking.getStart());
                } else {
                    last.put(id, booking.getStart());
                }
            }
        }
        return new ItemData(last, next, comments);
    }

    private record ItemData(Map<Long, LocalDateTime> last, Map<Long, LocalDateTime> next,
                            Map<Long, List<CommentDto>> comments) {
    }

    private Item getEntityById(Long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Вещь с id = " + itemId + " не найдена"));
    }
}
