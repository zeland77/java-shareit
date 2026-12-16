package ru.practicum.shareit.booking;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.practicum.shareit.booking.dto.BookingDtoCreation;

@Controller
@RequestMapping(path = "/bookings")
@RequiredArgsConstructor
@Slf4j
@Validated
public class BookingController {
    private final BookingClient bookingClient;

    @GetMapping
    public ResponseEntity<Object> getAllBooking(@Valid @RequestHeader("X-Sharer-User-Id") Long bookerId,
                                                @RequestParam(defaultValue = "ALL") State state) {
        log.info("Get booking bookerId={}, state={}", bookerId, state);
        return bookingClient.getAllBooking(bookerId, state);
    }

    @GetMapping("/owner")
    public ResponseEntity<Object> getAllBookingByOwner(@Valid @RequestHeader("X-Sharer-User-Id") Long ownerId,
                                                       @RequestParam(defaultValue = "ALL") State state) {
        log.info("Get booking ownerId={}, state={}", ownerId, state);
        return bookingClient.getAllBookingByOwner(ownerId, state);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getBooking(@Valid @RequestHeader("X-Sharer-User-Id") Long bookerId,
                                             @Valid @PathVariable("id") Long id) {
        log.info("Get booking bookerId={}, id={}", bookerId, id);
        return bookingClient.getBooking(bookerId, id);
    }

    @PostMapping
    public ResponseEntity<Object> addBooking(@Valid @RequestHeader("X-Sharer-User-Id") Long bookerId,
                                             @Valid @RequestBody BookingDtoCreation bookingDtoCreation) {
        log.info("Post booking bookerId={}, bookingDtoCreation={}", bookerId, bookingDtoCreation);
        return bookingClient.addBooking(bookerId, bookingDtoCreation);
    }

    @PatchMapping("/{bookingId}")
    public ResponseEntity<Object> updateBooking(@Valid @RequestHeader("X-Sharer-User-Id") Long userId,
                                                @Valid @PathVariable("bookingId") Long bookingId,
                                                @RequestParam Boolean approved) {
        return bookingClient.updateBooking(userId, bookingId, approved);
    }

    @DeleteMapping("/{id}")
    public void deleteBooking(@Valid @RequestHeader("X-Sharer-User-Id") Long bookerId,
                              @Valid @PathVariable("id") Long id) {
        bookingClient.deleteBooking(bookerId, id);
    }

}
