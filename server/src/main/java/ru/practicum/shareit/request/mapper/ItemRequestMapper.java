package ru.practicum.shareit.request.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.model.ItemRequest;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ItemRequestMapper {

    ItemRequestDto toDto(ItemRequest itemRequest);

    ItemRequest toEntity(ItemRequestDto itemRequestDto);

    List<ItemRequestDto> toDtoList(List<ItemRequest> itemRequests);

}
