package ru.practicum.shareit;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.item.ItemController;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemCommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemDtoForUpdate;
import ru.practicum.shareit.item.ItemService;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ItemController.class)
class ItemControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @MockBean
    private ItemService itemService;

    private ItemDto itemDto;
    private ItemCommentDto itemCommentDto;
    private CommentDto commentDto;

    @BeforeEach
    void setUp() {
        itemDto = new ItemDto();
        itemDto.setId(1L);
        itemDto.setName("Дрель");
        itemDto.setDescription("Ударная дрель");
        itemDto.setAvailable(true);

        itemCommentDto = new ItemCommentDto();
        itemCommentDto.setId(1L);
        itemCommentDto.setName("Дрель");
        itemCommentDto.setDescription("Ударная дрель");
        itemCommentDto.setAvailable(true);
        itemCommentDto.setComments(Collections.emptyList());

        commentDto = new CommentDto();
        commentDto.setId(1L);
        commentDto.setText("Отличная вещь!");
        commentDto.setAuthorName("Ivan");
        commentDto.setCreated(LocalDateTime.now());
    }

    @Test
    void getAll_shouldReturnListOfOwnerItems() throws Exception {
        when(itemService.getItems(1L)).thenReturn(List.of(itemCommentDto));

        mvc.perform(get("/items")
                        .header("X-Sharer-User-Id", 1L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(1L), Long.class))
                .andExpect(jsonPath("$[0].name", is("Дрель")));

        verify(itemService, times(1)).getItems(1L);
    }

    @Test
    void getItem_shouldReturnItemById() throws Exception {
        when(itemService.getItem(1L, 1L)).thenReturn(itemCommentDto);

        mvc.perform(get("/items/1")
                        .header("X-Sharer-User-Id", 1L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1L), Long.class))
                .andExpect(jsonPath("$.name", is("Дрель")))
                .andExpect(jsonPath("$.description", is("Ударная дрель")));

        verify(itemService, times(1)).getItem(1L, 1L);
    }

    @Test
    void searchItem_shouldReturnMatchingItems() throws Exception {
        when(itemService.search("дрель")).thenReturn(List.of(itemDto));

        mvc.perform(get("/items/search")
                        .param("text", "дрель")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(1L), Long.class))
                .andExpect(jsonPath("$[0].name", is("Дрель")));

        verify(itemService, times(1)).search("дрель");
    }

    @Test
    void add_shouldCreateAndReturnItem() throws Exception {
        when(itemService.addNewItem(eq(1L), any(ItemDto.class))).thenReturn(itemDto);

        mvc.perform(post("/items")
                        .header("X-Sharer-User-Id", 1L)
                        .content(mapper.writeValueAsString(itemDto))
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1L), Long.class))
                .andExpect(jsonPath("$.name", is("Дрель")))
                .andExpect(jsonPath("$.available", is(true)));

        verify(itemService, times(1)).addNewItem(eq(1L), any(ItemDto.class));
    }

    @Test
    void addComment_shouldCreateAndReturnComment() throws Exception {
        when(itemService.addNewComment(eq(1L), eq(1L), any(CommentDto.class))).thenReturn(commentDto);

        mvc.perform(post("/items/1/comment")
                        .header("X-Sharer-User-Id", 1L)
                        .content(mapper.writeValueAsString(commentDto))
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1L), Long.class))
                .andExpect(jsonPath("$.text", is("Отличная вещь!")))
                .andExpect(jsonPath("$.authorName", is("Ivan")));

        verify(itemService, times(1)).addNewComment(eq(1L), eq(1L), any(CommentDto.class));
    }

    @Test
    void update_shouldUpdateAndReturnItem() throws Exception {
        ItemDtoForUpdate updateDto = new ItemDtoForUpdate();
        updateDto.setName("Новая дрель");

        ItemDto updatedItem = new ItemDto();
        updatedItem.setId(1L);
        updatedItem.setName("Новая дрель");
        updatedItem.setDescription("Ударная дрель");
        updatedItem.setAvailable(true);

        when(itemService.update(eq(1L), eq(1L), any(ItemDtoForUpdate.class))).thenReturn(updatedItem);

        mvc.perform(patch("/items/1")
                        .header("X-Sharer-User-Id", 1L)
                        .content(mapper.writeValueAsString(updateDto))
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1L), Long.class))
                .andExpect(jsonPath("$.name", is("Новая дрель")));

        verify(itemService, times(1)).update(eq(1L), eq(1L), any(ItemDtoForUpdate.class));
    }

    @Test
    void deleteItem_shouldReturnOk() throws Exception {
        doNothing().when(itemService).deleteItem(1L, 1L);

        mvc.perform(delete("/items/1")
                        .header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk());

        verify(itemService, times(1)).deleteItem(1L, 1L);
    }

    @Test
    void errorHandler_shouldHandleStandardWebExceptions() throws Exception {
        // 1. MissingRequestHeaderException -> 400
        mvc.perform(get("/items")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        // 2. HttpMessageNotReadableException (битый JSON) -> 400
        mvc.perform(post("/items")
                        .header("X-Sharer-User-Id", 1L)
                        .content("{invalid_json")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        // 3. HttpMediaTypeNotSupportedException (text/plain вместо application/json) -> 415
        mvc.perform(post("/items")
                        .header("X-Sharer-User-Id", 1L)
                        .content("plain text")
                        .contentType(MediaType.TEXT_PLAIN))
                .andExpect(status().isUnsupportedMediaType());
    }
}
