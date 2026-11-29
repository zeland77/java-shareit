package ru.practicum.shareit.item.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentDto {

    Long id;

    @NotBlank(message = "Отзыв не может быть пустым")
    @Size(min = 3, max = 200, message = "Отзыв должен быть от 3 до 200 символов")
    String text;

    Long itemId;

    String authorName;

    @Column(name = "created")
    private LocalDateTime created = LocalDateTime.now();

}
