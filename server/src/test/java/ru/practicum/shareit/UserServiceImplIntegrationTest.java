package ru.practicum.shareit;

import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.UserService;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.dto.UserDtoForUpdate;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class UserServiceImplIntegrationTest {

    private final UserService userService;

    @Test
    void saveUpdateAndDeleteUser_shouldWorkWithDatabase() {
        // 1. Создание пользователя
        UserDto newUser = new UserDto();
        newUser.setName("Ivan");
        newUser.setEmail("ivan@example.com");

        UserDto savedUser = userService.saveUser(newUser);

        assertThat(savedUser.getId(), notNullValue());
        assertThat(savedUser.getName(), equalTo("Ivan"));
        assertThat(savedUser.getEmail(), equalTo("ivan@example.com"));

        // 2. Проверка ошибки при дублировании email
        UserDto duplicateEmailUser = new UserDto();
        duplicateEmailUser.setName("Petr");
        duplicateEmailUser.setEmail("ivan@example.com");

        assertThrows(ConflictException.class, () -> userService.saveUser(duplicateEmailUser));

        // 3. Обновление данных пользователя
        UserDtoForUpdate updateDto = new UserDtoForUpdate();
        updateDto.setName("Ivan Updated");

        UserDto updatedUser = userService.update(savedUser.getId(), updateDto);

        assertThat(updatedUser.getName(), equalTo("Ivan Updated"));
        assertThat(updatedUser.getEmail(), equalTo("ivan@example.com"));

        // 4. Получение списка всех пользователей
        List<UserDto> allUsers = userService.getAllUsers();
        assertThat(allUsers, hasSize(1));
        assertThat(allUsers.get(0).getId(), equalTo(savedUser.getId()));

        // 5. Удаление пользователя и проверка, что он больше не находится
        userService.delete(savedUser.getId());
        assertThrows(NotFoundException.class, () -> userService.getUser(savedUser.getId()));
    }
}
