package ru.practicum.shareit.item.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import ru.practicum.shareit.item.dto.ItemCommentDto;
import ru.practicum.shareit.item.model.Item;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ItemCommentMapper {

    ItemCommentDto toDto(Item item);

    Item toEntity(ItemCommentDto itemCommentDto);

    List<ItemCommentDto> toDtoList(List<Item> items);

}
