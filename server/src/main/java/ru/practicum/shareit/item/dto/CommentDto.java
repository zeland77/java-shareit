package ru.practicum.shareit.item.dto;

import jakarta.persistence.Column;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentDto {

    Long id;

    String text;

    Long itemId;

    String authorName;

    private LocalDateTime created = LocalDateTime.now();

}
