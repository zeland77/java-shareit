package ru.practicum.shareit.item;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.Status;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemCommentDto;
import ru.practicum.shareit.item.mapper.CommentMapper;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemDtoForUpdate;
import ru.practicum.shareit.item.mapper.ItemCommentMapper;
import ru.practicum.shareit.item.mapper.ItemMapper;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;
    private final ItemCommentMapper itemCommentMapper;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;

    @Transactional
    @Override
    public List<ItemCommentDto> getItems(Long userId) {
        List<ItemCommentDto> listItemCommentDto = itemCommentMapper.toDtoList(itemRepository.findByOwner(userId));

        List<Long> itemCommentIds = listItemCommentDto.stream()
                .map(ItemCommentDto::getId)
                .collect(Collectors.toList());

        Map<Long, List<Booking>> bookingsByItemId = bookingRepository.findByItemIdInAndStatusIn(itemCommentIds,
                        List.of(Status.WAITING, Status.APPROVED))
                .stream()
                .collect(Collectors.groupingBy(b -> b.getItem().getId()));

        LocalDateTime now = LocalDateTime.now();

        listItemCommentDto.forEach(iDto ->
                iDto.setLastBooking(bookingsByItemId.getOrDefault(iDto.getId(), Collections.emptyList())
                        .stream()
                        .map(Booking::getStart)
                        .filter(Objects::nonNull)
                        .filter(dt -> dt.isBefore(now))
                        .max(Comparator.naturalOrder())
                        .orElse(null)));

        listItemCommentDto.forEach(iDto ->
                iDto.setNextBooking(bookingsByItemId.getOrDefault(iDto.getId(), Collections.emptyList())
                        .stream()
                        .map(Booking::getStart)
                        .filter(Objects::nonNull)
                        .filter(dt -> dt.isAfter(now))
                        .min(Comparator.naturalOrder())
                        .orElse(null)));

        Map<Long, List<Comment>> commentsByItemId = commentRepository.findByItemIdIn(itemCommentIds)
                .stream()
                .collect(Collectors.groupingBy(Comment::getItemId));

        listItemCommentDto.forEach(iDto ->
                iDto.setComments(commentsByItemId.getOrDefault(iDto.getId(), Collections.emptyList())));

        return listItemCommentDto;
    }

    @Transactional
    @Override
    public ItemCommentDto getItem(Long userId, Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Вещь с id = " + id + " не найдена"));

        ItemCommentDto itemCommentDto = itemCommentMapper.toDto(item);

        itemCommentDto.setComments(commentRepository.findByItemId(id));

        if (item.getOwner().equals(userId)) {
            Booking booking = bookingRepository.findFirstByItem_IdAndStatusAndStartBeforeOrderByStartDesc(
                    id,
                    Status.APPROVED,
                    LocalDateTime.now()).orElse(null);
            if (booking != null) {
                itemCommentDto.setLastBooking(booking.getEnd());
            }

            booking = bookingRepository.findFirstByItem_IdAndStatusAndStartAfterOrderByStartAsc(
                    id,
                    Status.APPROVED,
                    LocalDateTime.now()).orElse(null);
            if (booking != null) {
                itemCommentDto.setNextBooking(booking.getStart());
            }
        }
        return itemCommentDto;
    }

    @Transactional
    @Override
    public ItemDto addNewItem(Long userId, ItemDto itemDto) {
        if (userRepository.findById(userId).isEmpty()) {
            throw new NotFoundException("Пользователь с id = " + userId + " не найден");
        }
        Item item = itemMapper.toEntity(itemDto);
        item.setOwner(userId);
        return itemMapper.toDto(itemRepository.save(item));
    }

    @Transactional
    @Override
    public CommentDto addNewComment(Long userId, Long itemId, CommentDto commentDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        if (!bookingRepository.existsByBooker_idAndItem_idAndStatusAndStartBefore(
                userId,
                itemId,
                Status.APPROVED,
                LocalDateTime.now())) {
            throw new ValidationException("Пользователь с id = " + userId + " не арендовал вещь с id = " +
                    itemId + " или срок аренды еще не завершен");
        }
        Comment comment = commentMapper.toEntity(commentDto);
        comment.setAuthor(user);
        comment.setItemId(itemId);
        comment.setText(commentDto.getText());

        return commentMapper.toDto(commentRepository.save(comment));
    }

    @Override
    public void deleteItem(Long userId, Long id) {
        itemRepository.deleteById(id);
    }

    @Override
    public List<ItemDto> search(String text) {
        if (text == null || text.isBlank()) {
            return new ArrayList<>();
        }
        return itemMapper.toDtoList(itemRepository.searchByText(text));
    }

    @Transactional
    @Override
    public ItemDto update(Long userId, Long id, ItemDtoForUpdate itemDtoForUpdate) {
        if (userRepository.findById(userId).isEmpty()) {
            throw new NotFoundException("Пользователь с id = " + userId + " не найден");
        }
        Item item = itemRepository.findByOwner(userId).stream().filter(i -> i.getId().equals(id)).findFirst()
                .orElseThrow(() -> new NotFoundException("Вещь с id = " + id + " у пользователя с id = " + userId + " не найдена"));

        if (itemDtoForUpdate.getName() != null) {
            item.setName(itemDtoForUpdate.getName());
        }
        if (itemDtoForUpdate.getDescription() != null) {
            item.setDescription(itemDtoForUpdate.getDescription());
        }
        if (itemDtoForUpdate.getAvailable() != null) {
            item.setAvailable(itemDtoForUpdate.getAvailable());
        }
        item.setOwner(userId);
        item.setId(id);
        return itemMapper.toDto(itemRepository.save(item));
    }

}
