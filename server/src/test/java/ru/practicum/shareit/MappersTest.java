package ru.practicum.shareit;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import ru.practicum.shareit.item.mapper.CommentMapper;
import ru.practicum.shareit.item.mapper.ItemCommentMapper;
import ru.practicum.shareit.item.mapper.ItemMapper;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.mapper.ItemRequestMapper;
import ru.practicum.shareit.request.model.ItemRequest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MappersTest {

    private final ItemMapper itemMapper = Mappers.getMapper(ItemMapper.class);
    private final ItemCommentMapper itemCommentMapper = Mappers.getMapper(ItemCommentMapper.class);
    private final CommentMapper commentMapper = Mappers.getMapper(CommentMapper.class);
    private final ItemRequestMapper itemRequestMapper = Mappers.getMapper(ItemRequestMapper.class);

    @Test
    void testAllMapperMethods() {
        // Проверка null-веток (они дают основной прирост строк и веток в MapStruct)
        assertNull(itemMapper.toDto(null));
        assertNull(itemMapper.toEntity(null));
        assertNull(itemMapper.toDtoList(null));

        assertNull(itemCommentMapper.toDto(null));
        assertNull(itemCommentMapper.toDtoList(null));

        assertNull(commentMapper.toDto(null));
        assertNull(commentMapper.toEntity(null));

        assertNull(itemRequestMapper.toDto(null));
        assertNull(itemRequestMapper.toEntity(null));
        assertNull(itemRequestMapper.toDtoList(null));

        // Проверка обратного маппинга (Dto -> Entity)
        ItemRequestDto reqDto = new ItemRequestDto();
        reqDto.setId(1L);
        reqDto.setDescription("Desc");
        reqDto.setCreated(LocalDateTime.now());
        ItemRequest reqEntity = itemRequestMapper.toEntity(reqDto);
        assertNotNull(reqEntity);
        assertEquals(1L, reqEntity.getId());

        ItemRequestDto mappedBack = itemRequestMapper.toDto(reqEntity);
        assertEquals("Desc", mappedBack.getDescription());
        assertEquals(1, itemRequestMapper.toDtoList(List.of(reqEntity)).size());
    }
}
