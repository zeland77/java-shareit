package ru.practicum.shareit.request;

import ru.practicum.shareit.request.dto.ItemRequestDto;

import java.util.List;

public interface ItemRequestService {

    List<ItemRequestDto> getRequestsByUser(Long userId);

    List<ItemRequestDto> getRequestsByOther(Long userId);

    ItemRequestDto getRequest(Long requestId);

    ItemRequestDto addNewRequest(Long userId, ItemRequestDto itemRequestDto);
}
