package ru.practicum.shareit.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.practicum.shareit.booking.dto.BookingState;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    String BY_USER = """
            select b from Booking b
            where ((:owner = true and b.item.owner.id = :userId)
                or (:owner = false and b.booker.id = :userId))
            """;
    String NEWEST_FIRST = " order by b.start desc, b.id desc";

    default List<Booking> findBookings(Long userId, boolean owner, BookingState state, LocalDateTime now) {
        return switch (state) {
            case ALL -> findAllForUser(userId, owner);
            case CURRENT -> findCurrent(userId, owner, now);
            case PAST -> findPast(userId, owner, now);
            case FUTURE -> findFuture(userId, owner, now);
            case WAITING -> findByStatus(userId, owner, BookingStatus.WAITING);
            case REJECTED -> findByStatus(userId, owner, BookingStatus.REJECTED);
        };
    }

    @Query(BY_USER + NEWEST_FIRST)
    List<Booking> findAllForUser(Long userId, boolean owner);

    @Query(BY_USER + " and b.start <= :now and b.end > :now" + NEWEST_FIRST)
    List<Booking> findCurrent(Long userId, boolean owner, LocalDateTime now);

    @Query(BY_USER + " and b.end <= :now" + NEWEST_FIRST)
    List<Booking> findPast(Long userId, boolean owner, LocalDateTime now);

    @Query(BY_USER + " and b.start > :now" + NEWEST_FIRST)
    List<Booking> findFuture(Long userId, boolean owner, LocalDateTime now);

    @Query(BY_USER + " and b.status = :status" + NEWEST_FIRST)
    List<Booking> findByStatus(Long userId, boolean owner, BookingStatus status);

    List<Booking> findByItemIdInAndStatusOrderByStart(List<Long> itemIds, BookingStatus status);

    boolean existsByItemIdAndBookerIdAndStatusAndEndLessThanEqual(
            Long itemId, Long bookerId, BookingStatus status, LocalDateTime now);
}
