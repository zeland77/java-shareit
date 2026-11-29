package ru.practicum.shareit.booking;

import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingDtoCreation;

import java.util.List;

public interface BookingService {

    List<BookingDto> getAllBooking(Long bookerId, State state);

    List<BookingDto> getAllBookingByOwner(Long ownerId, State state);

    BookingDto getBooking(Long bookerId, Long id);

    BookingDto addBooking(Long bookerId, BookingDtoCreation bookingDtoCreation);

    BookingDto updateBooking(Long userId, Long bookingId, Boolean approved);

    void deleteBooking(Long bookerId, Long id);

}
