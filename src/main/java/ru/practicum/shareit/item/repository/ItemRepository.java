package ru.practicum.shareit.item.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.practicum.shareit.item.model.Item;

import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByOwnerIdOrderById(Long ownerId);

    @Query("select i from Item i where i.available = true and " +
            "(locate(lower(?1), lower(i.name)) > 0 or locate(lower(?1), lower(i.description)) > 0) order by i.id")
    List<Item> search(String text);
}
