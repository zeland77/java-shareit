package ru.practicum.shareit;

import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.ItemRequestService;
import ru.practicum.shareit.request.mapper.ItemRequestMapper;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class ItemRequestServiceImplIntegrationTest {

    private final ItemRequestService itemRequestService;
    private final UserRepository userRepository;
    private final ItemRequestMapper itemRequestMapper;

    private User requestor;
    private User otherUser;

    @BeforeEach
    void setUp() {
        User user1 = new User();
        user1.setName("Requestor");
        user1.setEmail("requestor@example.com");
        requestor = userRepository.save(user1);

        User user2 = new User();
        user2.setName("Other User");
        user2.setEmail("other_user@example.com");
        otherUser = userRepository.save(user2);
    }

    @Test
    void createAndGetItemRequests_shouldWorkWithDatabase() {
        // 1. Попытка создать запрос несуществующим пользователем
        ItemRequestDto invalidUserRequest = new ItemRequestDto();
        invalidUserRequest.setDescription("Нужна газонокосилка");

        assertThrows(NotFoundException.class,
                () -> itemRequestService.addNewRequest(999999L, invalidUserRequest));

        // 2. Создание запроса от лица requestor
        ItemRequestDto newRequest = new ItemRequestDto();
        newRequest.setDescription("Нужна бетономешалка на выходные");

        ItemRequestDto created = itemRequestService.addNewRequest(requestor.getId(), newRequest);

        assertThat(created.getId(), notNullValue());
        assertThat(created.getDescription(), equalTo("Нужна бетономешалка на выходные"));

        // 3. Проверка получения своих запросов (getRequestsByUser)
        List<ItemRequestDto> ownRequests = itemRequestService.getRequestsByUser(requestor.getId());
        assertThat(ownRequests, hasSize(1));
        assertThat(ownRequests.get(0).getId(), equalTo(created.getId()));

        // 4. Проверка получения чужих запросов от лица otherUser (getRequestsByOther)
        List<ItemRequestDto> otherRequests = itemRequestService.getRequestsByOther(otherUser.getId());
        assertThat(otherRequests, hasItem(hasProperty("id", equalTo(created.getId()))));

        // У самого автора этот запрос не должен попадать в чужие
        List<ItemRequestDto> ownInOther = itemRequestService.getRequestsByOther(requestor.getId());
        assertThat(ownInOther, not(hasItem(hasProperty("id", equalTo(created.getId())))));

        // 5. Получение запроса по ID и проверка ошибки для несуществующего ID
        ItemRequestDto foundById = itemRequestService.getRequest(created.getId());
        assertThat(foundById.getId(), equalTo(created.getId()));

        assertThrows(NotFoundException.class, () -> itemRequestService.getRequest(999999L));

        ItemRequestDto fullReqDto = new ItemRequestDto();
        fullReqDto.setId(10L);
        fullReqDto.setDescription("Описание");
        fullReqDto.setCreated(LocalDateTime.now());
        fullReqDto.setItems(Collections.emptySet());

        ItemRequest mappedEntity = itemRequestMapper.toEntity(fullReqDto);
        assertThat(mappedEntity.getDescription(), equalTo("Описание"));
        assertThat(itemRequestMapper.toEntity(null), nullValue());
        assertThat(itemRequestMapper.toDto(null), nullValue());
        assertThat(itemRequestMapper.toDtoList(null), nullValue());
    }
}
