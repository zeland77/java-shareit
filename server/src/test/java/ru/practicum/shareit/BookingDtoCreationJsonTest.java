package ru.practicum.shareit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;
import ru.practicum.shareit.booking.dto.BookingDtoCreation;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class BookingDtoCreationJsonTest {

    @Autowired
    private JacksonTester<BookingDtoCreation> json;

    @Test
    void testSerializeAndDeserializeBookingDtoCreation() throws Exception {
        LocalDateTime start = LocalDateTime.of(2026, 12, 20, 14, 30, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 21, 14, 30, 0);

        BookingDtoCreation dto = new BookingDtoCreation();
        dto.setItemId(10L);
        dto.setStart(start);
        dto.setEnd(end);

        // 1. Проверка сериализации Java-объекта в JSON
        JsonContent<BookingDtoCreation> result = json.write(dto);

        assertThat(result).extractingJsonPathNumberValue("$.itemId").isEqualTo(10);
        assertThat(result).extractingJsonPathStringValue("$.start").isEqualTo("2026-12-20T14:30:00");
        assertThat(result).extractingJsonPathStringValue("$.end").isEqualTo("2026-12-21T14:30:00");

        // 2. Проверка десериализации JSON обратно в Java-объект
        String jsonContent = "{\"itemId\": 10, \"start\": \"2026-12-20T14:30:00\", \"end\": \"2026-12-21T14:30:00\"}";
        BookingDtoCreation parsedDto = json.parseObject(jsonContent);

        assertThat(parsedDto.getItemId()).isEqualTo(10L);
        assertThat(parsedDto.getStart()).isEqualTo(start);
        assertThat(parsedDto.getEnd()).isEqualTo(end);
    }
}
