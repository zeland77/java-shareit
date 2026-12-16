package ru.practicum.shareit.booking.dto;

import jakarta.validation.constraints.Future;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ru.practicum.shareit.booking.Status;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.dto.UserDto;

import java.time.LocalDateTime;

@Data
public class BookingDto {

    private Long id;

    private ItemDto item;

    private UserDto booker;

    @Future(message = "Дата начала бронирования не может быть в прошлом")
    @NotNull(message = "Дата начала бронирования не может быть null")
    private LocalDateTime start;

    @Future(message = "Дата конца бронирования не может быть в прошлом")
    @NotNull(message = "Дата начала бронирования не может быть null")
    private LocalDateTime end;

    @NotNull(message = "Статус не может быть пустым")
    private Status status = Status.WAITING;

}
