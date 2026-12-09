package ru.practicum.shareit.booking.dto;

import jakarta.validation.constraints.Future;
import lombok.Data;
import ru.practicum.shareit.booking.Status;
import jakarta.validation.constraints.NotNull;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;

@Data
public class BookingDto {

    private Long id;

    private Item item;

    private User booker;

    @Future(message = "Дата начала бронирования не может быть в прошлом")
    @NotNull(message = "Дата начала бронирования не может быть null")
    private LocalDateTime start;

    @Future(message = "Дата конца бронирования не может быть в прошлом")
    @NotNull(message = "Дата начала бронирования не может быть null")
    private LocalDateTime end;

    @NotNull(message = "Статус не может быть пустым")
    private Status status = Status.WAITING;

}
