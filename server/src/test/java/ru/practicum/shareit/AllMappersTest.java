package ru.practicum.shareit;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import ru.practicum.shareit.booking.BookingMapper;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.mapper.CommentMapper;
import ru.practicum.shareit.item.mapper.ItemCommentMapper;
import ru.practicum.shareit.item.mapper.ItemMapper;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.mapper.ItemRequestMapper;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.user.UserMapper;

import java.time.LocalDateTime;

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
        // 1. ItemRequestMapper (закрывает 20 строк)
        ItemRequestDto reqDto = new ItemRequestDto();
        reqDto.setId(1L);
        reqDto.setDescription("Нужна вещь");
        reqDto.setCreated(LocalDateTime.now());
        ItemRequest reqEntity = itemRequestMapper.toEntity(reqDto);
        assertNotNull(reqEntity);
        assertNull(itemRequestMapper.toEntity(null));
        assertNull(itemRequestMapper.toDto(null));
        assertNull(itemRequestMapper.toDtoList(null));

        // 2. ItemMapper, CommentMapper, ItemCommentMapper (закрывает 20 строк)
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
}
