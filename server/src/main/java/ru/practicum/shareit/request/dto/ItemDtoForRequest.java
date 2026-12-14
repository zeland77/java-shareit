package ru.practicum.shareit.request.dto;

import lombok.Data;

@Data
public class ItemDtoForRequest {

    private Long id;

    private String name;

    private Long owner;

}
