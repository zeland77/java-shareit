package ru.practicum.shareit;

import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.BookingService;
import ru.practicum.shareit.booking.State;
import ru.practicum.shareit.booking.Status;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingDtoCreation;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class BookingServiceImplIntegrationTest {

    private final BookingService bookingService;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;

    private User owner;
    private User booker;
    private Item item;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setName("Owner");
        user.setEmail("booking_owner@example.com");
        owner = userRepository.save(user);

        User user1 = new User();
        user1.setName("Booker");
        user1.setEmail("booking_booker@example.com");
        booker = userRepository.save(user1);

        Item itemm = new Item();
        itemm.setName("Перфоратор");
        itemm.setDescription("Мощный перфоратор");
        itemm.setAvailable(true);
        itemm.setOwner(owner.getId());
        item = itemRepository.save(itemm);
    }

    @Test
    void createApproveAndGetBookings_shouldWorkWithDatabase() {
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = LocalDateTime.now().plusDays(2);

        BookingDtoCreation creationDto = new BookingDtoCreation();
        creationDto.setItemId(item.getId());
        creationDto.setStart(start);
        creationDto.setEnd(end);

        // 1. Создание бронирования
        BookingDto created = bookingService.addBooking(booker.getId(), creationDto);

        assertThat(created.getId(), notNullValue());
        assertThat(created.getStatus(), equalTo(Status.WAITING));

        // 2. Попытка подтвердить бронирование не владельцем (ожидаем ForbiddenException)
        assertThrows(ForbiddenException.class,
                () -> bookingService.updateBooking(booker.getId(), created.getId(), true));

        // 3. Подтверждение бронирования владельцем
        BookingDto approved = bookingService.updateBooking(owner.getId(), created.getId(), true);
        assertThat(approved.getStatus(), equalTo(Status.APPROVED));

        // 4. Проверка списков бронирований арендатора (FUTURE и WAITING)
        List<BookingDto> futureBookings = bookingService.getAllBooking(booker.getId(), State.FUTURE);
        assertThat(futureBookings, hasSize(1));
        assertThat(futureBookings.get(0).getId(), equalTo(created.getId()));

        List<BookingDto> waitingBookings = bookingService.getAllBooking(booker.getId(), State.WAITING);
        assertThat(waitingBookings, empty());

        // 5. Проверка списка бронирований для владельца вещи (ALL)
        List<BookingDto> ownerBookings = bookingService.getAllBookingByOwner(owner.getId(), State.ALL);
        assertThat(ownerBookings, hasSize(1));
        assertThat(ownerBookings.get(0).getId(), equalTo(created.getId()));
    }
}
