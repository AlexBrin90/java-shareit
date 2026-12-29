package ru.practicum.shareit.booking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingState;
import ru.practicum.shareit.booking.dto.NewBookingDto;
import ru.practicum.shareit.booking.mapper.BookingMapper;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.booking.repository.BookingRepository;
import ru.practicum.shareit.exception.BadRequestException;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemRepository;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.service.UserService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookings;
    private final ItemRepository items;
    private final UserService users;

    @Override
    @Transactional
    public BookingDto create(Long userId, NewBookingDto dto) {
        if (!dto.end().isAfter(dto.start())) {
            throw new BadRequestException("Конец бронирования должен быть позже начала");
        }
        User booker = users.getEntityById(userId);
        Item item = items.findByIdWithLock(dto.itemId())
                .orElseThrow(() -> new NotFoundException("Вещь не найдена"));
        if (!item.isAvailable()) {
            throw new BadRequestException("Вещь недоступна");
        }
        if (item.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("Нельзя забронировать свою вещь");
        }
        Booking booking = new Booking();
        booking.setItem(item);
        booking.setBooker(booker);
        booking.setStart(dto.start());
        booking.setEnd(dto.end());
        booking.setStatus(BookingStatus.WAITING);
        return BookingMapper.toDto(bookings.save(booking));
    }

    @Override
    @Transactional
    public BookingDto approve(Long userId, Long bookingId, boolean approved) {
        Booking booking = findBooking(bookingId);
        if (!booking.getItem().getOwner().getId().equals(userId)) {
            throw new ForbiddenException("Решение принимает только владелец вещи");
        }
        if (booking.getStatus() != BookingStatus.WAITING) {
            throw new BadRequestException("Бронирование уже обработано");
        }
        booking.setStatus(approved ? BookingStatus.APPROVED : BookingStatus.REJECTED);
        return BookingMapper.toDto(booking);
    }

    @Override
    public BookingDto getById(Long userId, Long bookingId) {
        Booking booking = findBooking(bookingId);
        if (!booking.getBooker().getId().equals(userId) && !booking.getItem().getOwner().getId().equals(userId)) {
            throw new ForbiddenException("Нет доступа к бронированию");
        }
        return BookingMapper.toDto(booking);
    }

    @Override
    public List<BookingDto> getBookings(Long userId, BookingState state, boolean owner) {
        users.getEntityById(userId);
        return bookings.findBookings(userId, owner, state, LocalDateTime.now()).stream()
                .map(BookingMapper::toDto)
                .toList();
    }

    private Booking findBooking(Long id) {
        return bookings.findById(id).orElseThrow(() -> new NotFoundException("Бронирование не найдено"));
    }
}
