package ru.practicum.shareit.request;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.mapper.ItemRequestMapper;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.user.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemRequestServiceImpl implements ItemRequestService {
    private final ItemRequestRepository itemRequestRepository;
    private final ItemRequestMapper itemRequestMapper;
    private final UserRepository userRepository;

    @Override
    public List<ItemRequestDto> getRequestsByUser(Long userId) {
        return itemRequestMapper.toDtoList(itemRequestRepository.findByRequestorOrderByCreatedDesc(userId));
    }

    @Override
    public List<ItemRequestDto> getRequestsByOther(Long userId) {
        return itemRequestMapper.toDtoList(itemRequestRepository.findByRequestorNotOrderByCreatedDesc(userId));
    }

    @Override
    public ItemRequestDto getRequest(Long requestId) {
        return itemRequestMapper.toDto(itemRequestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Запрос с id = " + requestId + " не найден")));
    }

    @Override
    public ItemRequestDto addNewRequest(Long userId, ItemRequestDto itemRequestDto) {
        if (userRepository.findById(userId).isEmpty()) {
            throw new NotFoundException("Пользователь с id = " + userId + " не найден");
        }
        ItemRequest itemRequest = itemRequestMapper.toEntity(itemRequestDto);
        itemRequest.setRequestor(userId);
        return itemRequestMapper.toDto(itemRequestRepository.save(itemRequest));
    }

}
