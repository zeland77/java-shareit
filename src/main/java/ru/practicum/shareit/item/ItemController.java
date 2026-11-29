package ru.practicum.shareit.item;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemCommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemDtoForUpdate;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {
    private final ItemService itemService;

    @GetMapping
    public List<ItemCommentDto> getAll(@Valid @RequestHeader("X-Sharer-User-Id") Long userId) {
        return itemService.getItems(userId);
    }

    @GetMapping("/{id}")
    public ItemCommentDto getItem(@Valid @RequestHeader("X-Sharer-User-Id") Long userId,
                                  @Valid @PathVariable("id") Long id) {
        return itemService.getItem(userId, id);
    }

    @GetMapping("/search")
    public List<ItemDto> searchItem(@RequestParam("text") String text) {
        return itemService.search(text);
    }

    @PostMapping
    public ItemDto add(@Valid @RequestHeader("X-Sharer-User-Id") Long userId,
                       @Valid @RequestBody ItemDto itemDto) {
        return itemService.addNewItem(userId, itemDto);
    }

    @PostMapping("{itemId}/comment")
    public CommentDto addComment(@Valid @RequestHeader("X-Sharer-User-Id") Long userId,
                                 @Valid @PathVariable("itemId") Long itemId,
                                 @Valid @RequestBody CommentDto commentDto) {
        return itemService.addNewComment(userId, itemId, commentDto);
    }

    @PatchMapping("/{id}")
    public ItemDto update(@Valid @RequestHeader("X-Sharer-User-Id") Long userId,
                          @Valid @PathVariable("id") Long id,
                          @RequestBody ItemDtoForUpdate itemDtoForUpdate) {
        return itemService.update(userId, id, itemDtoForUpdate);
    }

    @DeleteMapping("/{id}")
    public void deleteItem(@Valid @RequestHeader("X-Sharer-User-Id") Long userId,
                           @Valid @PathVariable("id") Long id) {
        itemService.deleteItem(userId, id);
    }

}
