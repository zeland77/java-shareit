package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemCommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemDtoForUpdate;

import java.util.List;

public interface ItemService {

    List<ItemCommentDto> getItems(Long userId);

    ItemCommentDto getItem(Long userId, Long id);

    ItemDto addNewItem(Long userId, ItemDto itemDto);

    CommentDto addNewComment(Long userId, Long itemId, CommentDto commentDto);

    void deleteItem(Long userId, Long id);

    List<ItemDto> search(String text);

    ItemDto update(Long userId, Long id, ItemDtoForUpdate itemDtoForUpdate);
}
