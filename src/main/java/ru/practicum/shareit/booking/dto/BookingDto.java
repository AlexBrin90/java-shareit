package ru.practicum.shareit.booking.dto;

import ru.practicum.shareit.booking.model.BookingStatus;

import java.time.LocalDateTime;

public record BookingDto(Long id, LocalDateTime start, LocalDateTime end, BookingStatus status,
                         ItemInfo item, BookerInfo booker) {
    public record ItemInfo(Long id, String name) {
    }

    public record BookerInfo(Long id) {
    }
}
