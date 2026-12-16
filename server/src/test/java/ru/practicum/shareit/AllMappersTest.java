package ru.practicum.shareit;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import ru.practicum.shareit.booking.BookingMapper;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemCommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.mapper.CommentMapper;
import ru.practicum.shareit.item.mapper.ItemCommentMapper;
import ru.practicum.shareit.item.mapper.ItemMapper;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.dto.ItemDtoForRequest;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.mapper.ItemRequestMapper;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.user.UserMapper;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AllMappersTest {

    private final ItemMapper itemMapper = Mappers.getMapper(ItemMapper.class);
    private final ItemCommentMapper itemCommentMapper = Mappers.getMapper(ItemCommentMapper.class);
    private final CommentMapper commentMapper = Mappers.getMapper(CommentMapper.class);
    private final ItemRequestMapper itemRequestMapper = Mappers.getMapper(ItemRequestMapper.class);
    private final BookingMapper bookingMapper = Mappers.getMapper(BookingMapper.class);
    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);

    @Test
    void testMappersNullAndReverseMapping() {
        // 1. ItemRequestMapper
        ItemRequestDto reqDto = new ItemRequestDto();
        reqDto.setId(1L);
        reqDto.setDescription("Нужна вещь");
        reqDto.setCreated(LocalDateTime.now());
        ItemRequest reqEntity = itemRequestMapper.toEntity(reqDto);
        assertNotNull(reqEntity);
        assertNull(itemRequestMapper.toEntity(null));
        assertNull(itemRequestMapper.toDto(null));
        assertNull(itemRequestMapper.toDtoList(null));

        // 2. ItemMapper, CommentMapper, ItemCommentMapper
        CommentDto commentDto = new CommentDto();
        commentDto.setId(1L);
        commentDto.setText("Текст");
        Comment comment = commentMapper.toEntity(commentDto);
        assertNotNull(comment);
        assertNull(commentMapper.toDto(null));
        assertNull(commentMapper.toEntity(null));

        assertNull(itemMapper.toDto(null));
        assertNull(itemMapper.toEntity(null));
        assertNull(itemMapper.toDtoList(null));

        assertNull(itemCommentMapper.toDto(null));
        assertNull(itemCommentMapper.toDtoList(null));

        // 3. BookingMapper и UserMapper
        assertNull(bookingMapper.toDto(null));
        assertNull(bookingMapper.toDtoList(null));
        assertNull(userMapper.toDto(null));
        assertNull(userMapper.toEntity(null));
        assertNull(userMapper.toDtoList(null));
    }

    @Test
    void testAllItemAndRequestMappers() {
        // 1. ItemMapper (null + заполненные объекты)
        assertNull(itemMapper.toDto(null));
        assertNull(itemMapper.toEntity(null));
        assertNull(itemMapper.toDtoList(null));

        ItemDto itemDto = new ItemDto();
        itemDto.setId(1L);
        itemDto.setName("Вещь");
        itemDto.setDescription("Описание");
        itemDto.setAvailable(true);

        Item item = itemMapper.toEntity(itemDto);
        assertNotNull(item);
        assertEquals(1, itemMapper.toDtoList(List.of(item)).size());

        // 2. ItemCommentMapper (null + заполненные объекты)
        assertNull(itemCommentMapper.toDto(null));
        assertNull(itemCommentMapper.toDtoList(null));

        ItemCommentDto itemCommentDto = itemCommentMapper.toDto(item);
        assertNotNull(itemCommentDto);
        assertEquals(1, itemCommentMapper.toDtoList(List.of(item)).size());

        // 3. CommentMapper (null + заполненные объекты)
        assertNull(commentMapper.toDto(null));
        assertNull(commentMapper.toEntity(null));

        CommentDto commentDto = new CommentDto();
        commentDto.setId(1L);
        commentDto.setText("Отзыв");
        commentDto.setCreated(LocalDateTime.now());

        Comment comment = commentMapper.toEntity(commentDto);
        assertNotNull(comment);
        assertNotNull(commentMapper.toDto(comment));

        // 4. ItemRequestMapper (null + заполненные объекты)
        assertNull(itemRequestMapper.toDto(null));
        assertNull(itemRequestMapper.toEntity(null));
        assertNull(itemRequestMapper.toDtoList(null));

        ItemRequestDto reqDto = new ItemRequestDto();
        reqDto.setId(1L);
        reqDto.setDescription("Запрос");
        reqDto.setCreated(LocalDateTime.now());
        reqDto.setItems(Collections.emptySet());

        ItemRequest reqEntity = itemRequestMapper.toEntity(reqDto);
        assertNotNull(reqEntity);
        assertNotNull(itemRequestMapper.toDto(reqEntity));
        assertEquals(1, itemRequestMapper.toDtoList(List.of(reqEntity)).size());

        ItemDtoForRequest itemDtoForReq = new ItemDtoForRequest();
        itemDtoForReq.setId(1L);
        itemDtoForReq.setName("Дрель");
        itemDtoForReq.setOwner(2L);

        ItemRequestDto reqDto1 = new ItemRequestDto();
        reqDto1.setId(1L);
        reqDto1.setDescription("Запрос");
        reqDto1.setCreated(LocalDateTime.now());
        reqDto1.setItems(Set.of(itemDtoForReq));

        // Передаем именно reqDto1 (с заполненным Set) и сразу маппим обратно в DTO!
        ItemRequest mappedWithItems = itemRequestMapper.toEntity(reqDto1);
        assertNotNull(mappedWithItems);
        assertNotNull(itemRequestMapper.toDto(mappedWithItems));

        // Передаем Item с заполненным списком комментариев в ItemCommentMapper
        item.setComments(Set.of(comment));
        ItemCommentDto mappedWithComments = itemCommentMapper.toDto(item);
        assertNotNull(mappedWithComments);

        ItemCommentDto icDto = new ItemCommentDto();
        icDto.setId(1L);
        icDto.setName("Дрель");
        icDto.setDescription("Описание");
        icDto.setAvailable(true);
        icDto.setComments(List.of(comment));

        assertNotNull(itemCommentMapper.toEntity(icDto));
        assertNull(itemCommentMapper.toEntity(null));
    }
}
