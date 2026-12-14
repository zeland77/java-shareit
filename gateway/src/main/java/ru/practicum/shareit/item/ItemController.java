package ru.practicum.shareit.item;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemDtoForUpdate;

import java.util.List;

@Controller
@RequestMapping(path = "/items")
@RequiredArgsConstructor
@Slf4j
@Validated
public class ItemController {
    private final ItemClient itemClient;

    @GetMapping
    public ResponseEntity<Object> getAll(@Valid @RequestHeader("X-Sharer-User-Id") Long userId) {
        return itemClient.getAllByOwner(userId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getItem(@Valid @RequestHeader("X-Sharer-User-Id") Long userId,
                                          @Valid @PathVariable("id") Long id) {
        return itemClient.getById(userId, id);
    }

    @GetMapping("/search")
    public ResponseEntity<Object> searchItem(@RequestParam("text") String text) {
        return itemClient.search(text);
    }

    @PostMapping
    public ResponseEntity<Object> add(@Valid @RequestHeader("X-Sharer-User-Id") Long userId,
                                      @Valid @RequestBody ItemDto itemDto) {
        return itemClient.create(userId, itemDto);
    }

    @PostMapping("{itemId}/comment")
    public ResponseEntity<Object> addComment(@Valid @RequestHeader("X-Sharer-User-Id") Long userId,
                                             @Valid @PathVariable("itemId") Long itemId,
                                             @Valid @RequestBody CommentDto commentDto) {
        return itemClient.addComment(userId, itemId, commentDto);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Object> update(@Valid @RequestHeader("X-Sharer-User-Id") Long userId,
                                         @Valid @PathVariable("id") Long id,
                                         @RequestBody ItemDtoForUpdate itemDtoForUpdate) {
        return itemClient.update(userId, id, itemDtoForUpdate);
    }

    @DeleteMapping("/{id}")
    public void deleteItem(@Valid @RequestHeader("X-Sharer-User-Id") Long userId,
                           @Valid @PathVariable("id") Long id) {
        itemClient.delete(userId, id);
    }

}
