package ru.practicum.shareit.booking;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingDtoCreation;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final BookingMapper bookingMapper;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;

    @Override
    public List<BookingDto> getAllBooking(Long bookerId, State state) {
        switch (state) {
            case ALL -> {
                return bookingMapper.toDtoList(bookingRepository.findAllByBooker_idOrderByStartDesc(bookerId));
            }
            case PAST -> {
                return bookingMapper.toDtoList(
                        bookingRepository.findAllByBooker_idAndEndBeforeOrderByStartDesc(bookerId, LocalDateTime.now()));
            }
            case FUTURE -> {
                return bookingMapper.toDtoList(
                        bookingRepository.findAllByBooker_idAndStartAfterOrderByStartDesc(bookerId, LocalDateTime.now()));
            }
            case CURRENT -> {
                return bookingMapper.toDtoList(
                        bookingRepository.findCurrentBookingsByBookerId(bookerId, LocalDateTime.now()));
            }
            case WAITING -> {
                return bookingMapper.toDtoList(
                        bookingRepository.findAllByBooker_idAndStatusOrderByStartDesc(bookerId, Status.WAITING));
            }
            case REJECTED -> {
                return bookingMapper.toDtoList(
                        bookingRepository.findAllByBooker_idAndStatusOrderByStartDesc(bookerId, Status.REJECTED));
            }
            default -> throw new ValidationException("Некорректный state = " + state);
        }
    }

    @Override
    public List<BookingDto> getAllBookingByOwner(Long ownerId, State state) {
        if (itemRepository.findFirstByOwner(ownerId).isEmpty()) {
            throw new NotFoundException("Отсутствуют вещи у пользователя с id = " + ownerId);
        }
        switch (state) {
            case ALL -> {
                return bookingMapper.toDtoList(bookingRepository.findAllByItem_OwnerOrderByStartDesc(ownerId));
            }
            case PAST -> {
                return bookingMapper.toDtoList(
                        bookingRepository.findAllByItem_OwnerAndEndBeforeOrderByStartDesc(ownerId, LocalDateTime.now()));
            }
            case FUTURE -> {
                return bookingMapper.toDtoList(
                        bookingRepository.findAllByItem_OwnerAndStartAfterOrderByStartDesc(ownerId, LocalDateTime.now()));
            }
            case CURRENT -> {
                return bookingMapper.toDtoList(
                        bookingRepository.findCurrentBookingsByOwner(ownerId, LocalDateTime.now()));
            }
            case WAITING -> {
                return bookingMapper.toDtoList(
                        bookingRepository.findAllByItem_OwnerAndStatusOrderByStartDesc(ownerId, Status.WAITING));
            }
            case REJECTED -> {
                return bookingMapper.toDtoList(
                        bookingRepository.findAllByItem_OwnerAndStatusOrderByStartDesc(ownerId, Status.REJECTED));
            }
            default -> throw new ValidationException("Некорректный state = " + state);
        }
    }

    @Override
    public BookingDto getBooking(Long bookerId, Long id) {
        return bookingMapper.toDto(bookingRepository.findByIdAndBooker(id, bookerId)
                .orElseThrow(() -> new NotFoundException("Бронирование с id = " + id + " не найдено," +
                        " либо у вас нет права на просмотр этого бронирования")));
    }

    @Transactional
    @Override
    public BookingDto addBooking(Long bookerId, BookingDtoCreation bookingDtoCreation) {
        Booking booking = new Booking();
        booking.setBooker(userRepository.findById(bookerId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + bookerId + " не найден")));
        booking.setItem(itemRepository.findById(bookingDtoCreation.getItemId())
                .orElseThrow(() -> new NotFoundException("Вещь с id = " + bookingDtoCreation.getItemId() + " не найдена")));
        if (!booking.getItem().getAvailable()) {
            throw new ValidationException("Вещь с id = " + booking.getItem().getId() + " недоступна для бронирования");
        }
        if (bookingDtoCreation.getStart().isAfter(bookingDtoCreation.getEnd())
                || bookingDtoCreation.getStart().equals(bookingDtoCreation.getEnd())) {
            throw new ValidationException("Дата окончания бронирования должна быть больше даты начала");
        }
        booking.setStart(bookingDtoCreation.getStart());
        booking.setEnd(bookingDtoCreation.getEnd());
        return bookingMapper.toDto(bookingRepository.save(booking));
    }

    @Transactional
    @Override
    public BookingDto updateBooking(Long userId, Long bookingId, Boolean approved) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Бронирование с id = " + bookingId + " не найдено"));
        if (!userId.equals(booking.getItem().getOwner())) {
            throw new ForbiddenException("Подтвердить/отклонить бронирование может только владелец вещи");
        }
        if (approved == null) {
            throw new ValidationException("Параметр approved не может быть null");
        }

        if (approved) {
            booking.setStatus(Status.APPROVED);
        } else {
            booking.setStatus(Status.REJECTED);
        }
        return bookingMapper.toDto(bookingRepository.save(booking));
    }

    @Override
    public void deleteBooking(Long bookerId, Long id) {
        bookingRepository.deleteById(id);
    }

}
