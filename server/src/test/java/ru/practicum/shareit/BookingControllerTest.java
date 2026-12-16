package ru.practicum.shareit;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.booking.BookingController;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingDtoCreation;
import ru.practicum.shareit.booking.State;
import ru.practicum.shareit.booking.Status;
import ru.practicum.shareit.booking.BookingService;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @MockBean
    private BookingService bookingService;

    private BookingDto bookingDto;
    private BookingDtoCreation bookingDtoCreation;

    @BeforeEach
    void setUp() {
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = LocalDateTime.now().plusDays(2);

        bookingDto = new BookingDto();
        bookingDto.setId(1L);
        bookingDto.setStart(start);
        bookingDto.setEnd(end);
        bookingDto.setStatus(Status.WAITING);

        bookingDtoCreation = new BookingDtoCreation();
        bookingDtoCreation.setItemId(1L);
        bookingDtoCreation.setStart(start);
        bookingDtoCreation.setEnd(end);
    }

    @Test
    void getAllBooking_shouldReturnUserBookings() throws Exception {
        when(bookingService.getAllBooking(1L, State.ALL)).thenReturn(List.of(bookingDto));

        mvc.perform(get("/bookings")
                        .header("X-Sharer-User-Id", 1L)
                        .param("state", "ALL")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(1L), Long.class))
                .andExpect(jsonPath("$[0].status", is("WAITING")));

        verify(bookingService, times(1)).getAllBooking(1L, State.ALL);
    }

    @Test
    void getAllBookingByOwner_shouldReturnOwnerBookings() throws Exception {
        when(bookingService.getAllBookingByOwner(1L, State.FUTURE)).thenReturn(List.of(bookingDto));

        mvc.perform(get("/bookings/owner")
                        .header("X-Sharer-User-Id", 1L)
                        .param("state", "FUTURE")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(1L), Long.class))
                .andExpect(jsonPath("$[0].status", is("WAITING")));

        verify(bookingService, times(1)).getAllBookingByOwner(1L, State.FUTURE);
    }

    @Test
    void getBooking_shouldReturnBookingById() throws Exception {
        when(bookingService.getBooking(1L, 1L)).thenReturn(bookingDto);

        mvc.perform(get("/bookings/1")
                        .header("X-Sharer-User-Id", 1L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1L), Long.class))
                .andExpect(jsonPath("$.status", is("WAITING")));

        verify(bookingService, times(1)).getBooking(1L, 1L);
    }

    @Test
    void addBooking_shouldCreateAndReturnBooking() throws Exception {
        when(bookingService.addBooking(eq(1L), any(BookingDtoCreation.class))).thenReturn(bookingDto);

        mvc.perform(post("/bookings")
                        .header("X-Sharer-User-Id", 1L)
                        .content(mapper.writeValueAsString(bookingDtoCreation))
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1L), Long.class))
                .andExpect(jsonPath("$.status", is("WAITING")));

        verify(bookingService, times(1)).addBooking(eq(1L), any(BookingDtoCreation.class));
    }

    @Test
    void updateBooking_shouldApproveAndReturnBooking() throws Exception {
        BookingDto approvedBooking = new BookingDto();
        approvedBooking.setId(1L);
        approvedBooking.setStart(bookingDto.getStart());
        approvedBooking.setEnd(bookingDto.getEnd());
        approvedBooking.setStatus(Status.APPROVED);

        when(bookingService.updateBooking(1L, 1L, true)).thenReturn(approvedBooking);

        mvc.perform(patch("/bookings/1")
                        .header("X-Sharer-User-Id", 1L)
                        .param("approved", "true")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1L), Long.class))
                .andExpect(jsonPath("$.status", is("APPROVED")));

        verify(bookingService, times(1)).updateBooking(1L, 1L, true);
    }

    @Test
    void deleteBooking_shouldReturnOk() throws Exception {
        doNothing().when(bookingService).deleteBooking(1L, 1L);

        mvc.perform(delete("/bookings/1")
                        .header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk());

        verify(bookingService, times(1)).deleteBooking(1L, 1L);
    }
}
