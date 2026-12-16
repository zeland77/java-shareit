package ru.practicum.shareit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;
import ru.practicum.shareit.item.dto.ItemCommentDto;
import ru.practicum.shareit.item.model.Comment;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class ItemCommentDtoJsonTest {

    @Autowired
    private JacksonTester<ItemCommentDto> json;

    @Test
    void testSerializeAndDeserializeItemCommentDto() throws Exception {
        LocalDateTime lastBooking = LocalDateTime.of(2026, 12, 10, 12, 0, 0);
        LocalDateTime nextBooking = LocalDateTime.of(2026, 12, 20, 15, 30, 0);

        Comment comment = new Comment();
        comment.setId(100L);
        comment.setText("Отличная вещь!");
        comment.setItemId(1L);

        ItemCommentDto dto = new ItemCommentDto();
        dto.setId(1L);
        dto.setName("Дрель");
        dto.setDescription("Ударная дрель");
        dto.setAvailable(true);
        dto.setLastBooking(lastBooking);
        dto.setNextBooking(nextBooking);
        dto.setComments(List.of(comment));

        // 1. Проверка сериализации Java-объекта в JSON
        JsonContent<ItemCommentDto> result = json.write(dto);

        assertThat(result).extractingJsonPathNumberValue("$.id").isEqualTo(1);
        assertThat(result).extractingJsonPathStringValue("$.name").isEqualTo("Дрель");
        assertThat(result).extractingJsonPathStringValue("$.description").isEqualTo("Ударная дрель");
        assertThat(result).extractingJsonPathBooleanValue("$.available").isTrue();
        assertThat(result).extractingJsonPathStringValue("$.lastBooking").isEqualTo("2026-12-10T12:00:00");
        assertThat(result).extractingJsonPathStringValue("$.nextBooking").isEqualTo("2026-12-20T15:30:00");
        assertThat(result).extractingJsonPathArrayValue("$.comments").hasSize(1);
        assertThat(result).extractingJsonPathStringValue("$.comments[0].text").isEqualTo("Отличная вещь!");

        // 2. Проверка десериализации JSON обратно в Java-объект
        String jsonContent = "{"
                + "\"id\": 1,"
                + "\"name\": \"Дрель\","
                + "\"description\": \"Ударная дрель\","
                + "\"available\": true,"
                + "\"lastBooking\": \"2026-12-10T12:00:00\","
                + "\"nextBooking\": \"2026-12-20T15:30:00\","
                + "\"comments\": [{\"id\": 100, \"text\": \"Отличная вещь!\", \"itemId\": 1}]"
                + "}";

        ItemCommentDto parsedDto = json.parseObject(jsonContent);

        assertThat(parsedDto.getId()).isEqualTo(1L);
        assertThat(parsedDto.getName()).isEqualTo("Дрель");
        assertThat(parsedDto.getLastBooking()).isEqualTo(lastBooking);
        assertThat(parsedDto.getNextBooking()).isEqualTo(nextBooking);
        assertThat(parsedDto.getComments()).hasSize(1);
        assertThat(parsedDto.getComments().get(0).getText()).isEqualTo("Отличная вещь!");
    }

}
