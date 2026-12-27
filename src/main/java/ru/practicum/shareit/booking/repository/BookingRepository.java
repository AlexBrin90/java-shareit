package ru.practicum.shareit.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("""
            select b from Booking b
            where ((:owner = true and b.item.owner.id = :userId)
                or (:owner = false and b.booker.id = :userId))
              and (:state = 'ALL'
                or (:state = 'CURRENT' and b.start <= :now and b.end > :now)
                or (:state = 'PAST' and b.end <= :now)
                or (:state = 'FUTURE' and b.start > :now)
                or (:state = 'WAITING' and b.status = WAITING)
                or (:state = 'REJECTED' and b.status = REJECTED))
            order by b.start desc, b.id desc
            """)
    List<Booking> findBookings(Long userId, boolean owner, String state, LocalDateTime now);

    List<Booking> findByItemIdInAndStatusOrderByStart(List<Long> itemIds, BookingStatus status);

    boolean existsByItemIdAndBookerIdAndStatusAndEndLessThanEqual(
            Long itemId, Long bookerId, BookingStatus status, LocalDateTime now);
}
