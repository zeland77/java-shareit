package ru.practicum.shareit;

import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.Status;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemCommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemDtoForUpdate;
import ru.practicum.shareit.item.mapper.CommentMapper;
import ru.practicum.shareit.item.mapper.ItemCommentMapper;
import ru.practicum.shareit.item.mapper.ItemMapper;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.ItemService;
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
class ItemServiceImplIntegrationTest {

    private final ItemService itemService;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final BookingRepository bookingRepository;
    private final ItemMapper itemMapper;
    private final ItemCommentMapper itemCommentMapper;
    private final CommentMapper commentMapper;

    private User owner;
    private User booker;
    private Item item1;
    private Item item2;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setName("Owner");
        user.setEmail("owner@example.com");
        owner = userRepository.save(user);

        User user1 = new User();
        user1.setName("Booker");
        user1.setEmail("booker@example.com");
        booker = userRepository.save(user1);

        Item item = new Item();
        item.setName("Дрель");
        item.setDescription("Ударная дрель");
        item.setAvailable(true);
        item.setOwner(owner.getId());
        item1 = itemRepository.save(item);

        Item itemm = new Item();
        itemm.setName("Отвертка");
        itemm.setDescription("Крестовая отвертка");
        itemm.setAvailable(true);
        itemm.setOwner(owner.getId());
        item2 = itemRepository.save(itemm);
    }

    @Test
    void getItems_shouldReturnOwnerItemsWithBookingsAndComments() {
        LocalDateTime now = LocalDateTime.now();

        // Прошлое завершенное бронирование для item1
        Booking pastBooking = new Booking();
        pastBooking.setStart(now.minusDays(5));
        pastBooking.setEnd(now.minusDays(3));
        pastBooking.setItem(item1);
        pastBooking.setBooker(booker);
        pastBooking.setStatus(Status.APPROVED);
        bookingRepository.save(pastBooking);

        // Будущее подтвержденное бронирование для item1
        Booking futureBooking = new Booking();
        futureBooking.setStart(now.plusDays(2));
        futureBooking.setEnd(now.plusDays(4));
        futureBooking.setItem(item1);
        futureBooking.setBooker(booker);
        futureBooking.setStatus(Status.APPROVED);
        bookingRepository.save(futureBooking);

        // Добавляем комментарий к item1 от лица арендатора после завершенной аренды
        CommentDto commentDto = new CommentDto();
        commentDto.setText("Отличная дрель!");
        itemService.addNewComment(booker.getId(), item1.getId(), commentDto);

        // Вызываем тестируемый метод получения всех вещей владельца
        List<ItemCommentDto> ownerItems = itemService.getItems(owner.getId());

        assertThat(ownerItems, hasSize(2));

        ItemCommentDto firstResult = ownerItems.stream()
                .filter(i -> i.getId().equals(item1.getId()))
                .findFirst()
                .orElseThrow();

        assertThat(firstResult.getName(), equalTo("Дрель"));
        assertThat(firstResult.getLastBooking(), notNullValue());
        assertThat(firstResult.getNextBooking(), notNullValue());
        assertThat(firstResult.getComments(), hasSize(1));
        assertThat(firstResult.getComments().get(0).getText(), equalTo("Отличная дрель!"));

        ItemCommentDto secondResult = ownerItems.stream()
                .filter(i -> i.getId().equals(item2.getId()))
                .findFirst()
                .orElseThrow();

        assertThat(secondResult.getLastBooking(), nullValue());
        assertThat(secondResult.getNextBooking(), nullValue());
        assertThat(secondResult.getComments(), empty());
    }

    @Test
    void search_shouldReturnAvailableItemsMatchingText() {
        List<ItemDto> found = itemService.search("дрель");

        assertThat(found, hasSize(1));
        assertThat(found.get(0).getId(), equalTo(item1.getId()));
    }

    @Test
    void testItemCrudAndExceptions() {
        // 1. Создание вещи через сервис и ошибка для несуществующего пользователя
        ItemDto newItemDto = new ItemDto();
        newItemDto.setName("Пила");
        newItemDto.setDescription("Ручная пила");
        newItemDto.setAvailable(true);

        assertThrows(NotFoundException.class, () -> itemService.addNewItem(999999L, newItemDto));
        ItemDto created = itemService.addNewItem(owner.getId(), newItemDto);
        assertThat(created.getId(), notNullValue());

        // 2. Получение вещи владельцем и посторонним пользователем
        ItemCommentDto byOwner = itemService.getItem(owner.getId(), created.getId());
        assertThat(byOwner.getName(), equalTo("Пила"));

        ItemCommentDto byOther = itemService.getItem(booker.getId(), created.getId());
        assertThat(byOther.getLastBooking(), nullValue());

        assertThrows(NotFoundException.class, () -> itemService.getItem(owner.getId(), 999999L));

        // 3. Обновление вещи (и ошибка при попытке обновить чужую вещь)
        ItemDtoForUpdate updateDto = new ItemDtoForUpdate();
        updateDto.setName("Новая пила");
        updateDto.setDescription("Новое описание");
        updateDto.setAvailable(false);

        assertThrows(NotFoundException.class, () -> itemService.update(booker.getId(), created.getId(), updateDto));
        ItemDto updated = itemService.update(owner.getId(), created.getId(), updateDto);
        assertThat(updated.getName(), equalTo("Новая пила"));
        assertThat(updated.getAvailable(), equalTo(false));

        // 4. Пустой поисковый запрос и отзыв без завершенной аренды
        assertThat(itemService.search(""), empty());
        assertThat(itemService.search(null), empty());

        CommentDto badComment = new CommentDto();
        badComment.setText("Не брал, но осуждаю");
        assertThrows(ValidationException.class, () -> itemService.addNewComment(booker.getId(), created.getId(), badComment));

        // 5. Удаление вещи
        itemService.deleteItem(owner.getId(), created.getId());
        assertThrows(NotFoundException.class, () -> itemService.getItem(owner.getId(), created.getId()));

        assertThat(itemMapper.toDto(null), nullValue());
        assertThat(itemMapper.toEntity(null), nullValue());
        assertThat(itemMapper.toDtoList(null), nullValue());
        assertThat(itemCommentMapper.toDto(null), nullValue());
        assertThat(itemCommentMapper.toDtoList(null), nullValue());
        assertThat(commentMapper.toDto(null), nullValue());
        assertThat(commentMapper.toEntity(null), nullValue());
    }

}
