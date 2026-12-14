package ru.practicum.shareit.booking.dto;

//import jakarta.validation.constraints.Future;
//import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookingDtoCreation {

    private Long itemId;

//    @NotNull(message = "Дата начала бронирования не может быть null")
    private LocalDateTime start;

//    @Future(message = "Дата конца бронирования не может быть в прошлом")
//    @NotNull(message = "Дата начала бронирования не может быть null")
    private LocalDateTime end;

}
