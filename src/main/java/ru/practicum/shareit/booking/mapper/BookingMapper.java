package ru.practicum.shareit.booking.mapper;

import lombok.experimental.UtilityClass;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.model.Booking;

@UtilityClass
public class BookingMapper {
    public BookingDto toDto(Booking booking) {
        return new BookingDto(booking.getId(), booking.getStart(), booking.getEnd(), booking.getStatus(),
                new BookingDto.ItemInfo(booking.getItem().getId(), booking.getItem().getName()),
                new BookingDto.BookerInfo(booking.getBooker().getId()));
    }
}
