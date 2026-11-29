package ru.practicum.shareit.booking;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingDtoCreation;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @GetMapping
    public List<BookingDto> getAllBooking(@Valid @RequestHeader("X-Sharer-User-Id") Long bookerId,
                                          @RequestParam(defaultValue = "ALL") State state) {
        return bookingService.getAllBooking(bookerId, state);
    }

    @GetMapping("/owner")
    public List<BookingDto> getAllBookingByOwner(@Valid @RequestHeader("X-Sharer-User-Id") Long ownerId,
                                                 @RequestParam(defaultValue = "ALL") State state) {
        return bookingService.getAllBookingByOwner(ownerId, state);
    }

    @GetMapping("/{id}")
    public BookingDto getBooking(@Valid @RequestHeader("X-Sharer-User-Id") Long bookerId,
                              @Valid @PathVariable("id") Long id) {
        return bookingService.getBooking(bookerId, id);
    }

    @PostMapping
    public BookingDto addBooking(@Valid @RequestHeader("X-Sharer-User-Id") Long bookerId,
                              @Valid @RequestBody BookingDtoCreation bookingDtoCreation) {
        return bookingService.addBooking(bookerId, bookingDtoCreation);
    }

    @PatchMapping("/{bookingId}")
    public BookingDto updateBooking(@Valid @RequestHeader("X-Sharer-User-Id") Long userId,
                                    @Valid @PathVariable("bookingId") Long bookingId,
                                    @RequestParam Boolean approved) {
        return bookingService.updateBooking(userId, bookingId, approved);
    }

    @DeleteMapping("/{id}")
    public void deleteBooking(@Valid @RequestHeader("X-Sharer-User-Id") Long bookerId,
                              @Valid @PathVariable("id") Long id) {
        bookingService.deleteBooking(bookerId, id);
    }

}
