package ru.practicum.shareit.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.shareit.booking.model.Booking;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findAllByBooker_idOrderByStartDesc(Long bookerId);

    List<Booking> findAllByBooker_idAndStatusOrderByStartDesc(Long bookerId, Status status);

    List<Booking> findAllByBooker_idAndEndBeforeOrderByStartDesc(Long bookerId, LocalDateTime now);

    List<Booking> findAllByBooker_idAndStartAfterOrderByStartDesc(Long bookerId, LocalDateTime now);

    @Query("SELECT b FROM Booking b " +
            "WHERE b.booker.id = :bookerId " +
            "AND b.end >= :now " +
            "AND b.start <= :now " +
            "ORDER BY b.start DESC")
    List<Booking> findCurrentBookingsByBookerId(@Param("bookerId") Long bookerId,
                                                @Param("now") LocalDateTime now);

    List<Booking> findAllByItem_OwnerAndStatusOrderByStartDesc(Long ownerId, Status status);

    List<Booking> findAllByItem_OwnerAndEndBeforeOrderByStartDesc(Long ownerId, LocalDateTime now);

    List<Booking> findAllByItem_OwnerAndStartAfterOrderByStartDesc(Long ownerId, LocalDateTime now);

    @Query("SELECT b FROM Booking b " +
            "WHERE b.id = :id " +
            "AND (b.booker.id = :bookerId " +
            "OR b.item.owner = :bookerId)")
    Optional<Booking> findByIdAndBooker(@Param("id") Long id,
                                        @Param("bookerId") Long bookerId);

    @Query("SELECT b FROM Booking b " +
            "WHERE b.item.owner = :ownerId " +
            "AND b.end >= :now " +
            "AND b.start <= :now " +
            "ORDER BY b.start DESC")
    List<Booking> findCurrentBookingsByOwner(@Param("ownerId") Long ownerId,
                                             @Param("now") LocalDateTime now);

    boolean existsByBooker_idAndItem_idAndStatusAndStartBefore(
            Long bookerId,
            Long itemId,
            Status status,
            LocalDateTime now
    );

    List<Booking> findAllByItem_OwnerOrderByStartDesc(Long ownerId);

    Optional<Booking> findFirstByItem_IdAndStatusAndStartBeforeOrderByStartDesc(
            Long itemId,
            Status status,
            LocalDateTime now
    );

    Optional<Booking> findFirstByItem_IdAndStatusAndStartAfterOrderByStartAsc(
            Long itemId,
            Status status,
            LocalDateTime now
    );

    List<Booking> findByItemIdIn(List<Long> itemIds);

    List<Booking> findByItemIdInAndStatusIn(List<Long> itemIds, List<Status> statuses);

}
