package ru.practicum.shareit.item.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import ru.practicum.shareit.item.model.Item;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByOwnerIdOrderById(Long ownerId);

    @Query("select i from Item i where i.available = true and " +
            "(locate(lower(?1), lower(i.name)) > 0 or locate(lower(?1), lower(i.description)) > 0) order by i.id")
    List<Item> search(String text);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Item i where i.id = ?1")
    Optional<Item> findByIdWithLock(Long id);
}
