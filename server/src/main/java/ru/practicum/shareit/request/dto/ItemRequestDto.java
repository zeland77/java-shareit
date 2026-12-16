package ru.practicum.shareit.request.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
public class ItemRequestDto {

    private Long id;

    private String description;

    private Long requestor;

    private LocalDateTime created = LocalDateTime.now();

    Set<ItemDtoForRequest> items = new HashSet<>();

}
