package ru.practicum.shareit.request.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
public class ItemRequestDto {

    private Long id;

    @NotBlank(message = "Описание требуемой вещи не должно быть пустым")
    @Size(min = 3, max = 100, message = "Описание должно быть от 3 до 100 символов")
    private String description;

    private Long requestor;

    private LocalDateTime created = LocalDateTime.now();

    Set<ItemDtoForRequest> items = new HashSet<>();

}
