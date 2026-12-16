package ru.practicum.shareit.request;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.request.dto.ItemRequestDto;

@Controller
@RequestMapping(path = "/requests")
@RequiredArgsConstructor
@Slf4j
@Validated
public class ItemRequestController {
    private final ItemRequestClient itemRequestClient;

    @GetMapping
    public ResponseEntity<Object> getAllByUser(@Valid @RequestHeader("X-Sharer-User-Id") Long userId) {
        return itemRequestClient.getRequestsByUser(userId);
    }

    @GetMapping("/all")
    public ResponseEntity<Object> getAllByOther(@Valid @RequestHeader("X-Sharer-User-Id") Long userId) {
        return itemRequestClient.getRequestsByOther(userId);
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<Object> getRequest(@Valid @PathVariable("requestId") Long requestId) {
        return itemRequestClient.getRequest(requestId);
    }

    @PostMapping
    public ResponseEntity<Object> addRequest(@Valid @RequestHeader("X-Sharer-User-Id") Long userId,
                                             @Valid @RequestBody ItemRequestDto itemRequestDto) {
        return itemRequestClient.addNewRequest(userId, itemRequestDto);
    }

}
