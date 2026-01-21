package com.moviebooking.controller;

import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.BookTicketRequest;
import com.moviebooking.entity.Ticket;
import com.moviebooking.entity.Movie;
import com.moviebooking.service.TicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Ticket Controller Tests")
class TicketControllerTest {

    @Mock
    private TicketService ticketService;

    @InjectMocks
    private TicketController ticketController;

    private Ticket testTicket;
    private BookTicketRequest bookTicketRequest;
    private Movie testMovie;

    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setMovieName("Inception");
        testMovie.setTheatreName("PVR Cinemas");
        testMovie.setTotalTickets(100);
        testMovie.setBookedTickets(50);

        testTicket = new Ticket();
        testTicket.setId(1L);
        testTicket.setMovie(testMovie);
        testTicket.setNumberOfTickets(2);
        testTicket.setSeatNumbers("A1,A2");
        testTicket.setUserId(1L);

        bookTicketRequest = new BookTicketRequest("Inception", "PVR Cinemas", 2, "A1,A2", 1L);
    }

    @Test
    @DisplayName("Should book ticket successfully")
    void testBookTicketSuccess() {
        when(ticketService.bookTicket(any(BookTicketRequest.class))).thenReturn(testTicket);

        ResponseEntity<ApiResponse> response = ticketController.bookTicket("Inception", bookTicketRequest);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Ticket booked successfully", response.getBody().getMessage());
    }

    @Test
    @DisplayName("Should handle book ticket with movie not found")
    void testBookTicketMovieNotFound() {
        when(ticketService.bookTicket(any(BookTicketRequest.class)))
                .thenThrow(new IllegalArgumentException("Movie not found: Inception"));

        ResponseEntity<ApiResponse> response = ticketController.bookTicket("Inception", bookTicketRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should handle book ticket with invalid seat numbers")
    void testBookTicketInvalidSeats() {
        when(ticketService.bookTicket(any(BookTicketRequest.class)))
                .thenThrow(new IllegalArgumentException("Seat A1 is already booked"));

        ResponseEntity<ApiResponse> response = ticketController.bookTicket("Inception", bookTicketRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should handle book ticket with not enough seats")
    void testBookTicketNotEnoughSeats() {
        when(ticketService.bookTicket(any(BookTicketRequest.class)))
                .thenThrow(new IllegalArgumentException("Only 5 tickets available. Cannot book 10 tickets."));

        ResponseEntity<ApiResponse> response = ticketController.bookTicket("Inception", bookTicketRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should handle unexpected error during booking")
    void testBookTicketUnexpectedError() {
        when(ticketService.bookTicket(any(BookTicketRequest.class)))
                .thenThrow(new RuntimeException("Database error"));

        ResponseEntity<ApiResponse> response = ticketController.bookTicket("Inception", bookTicketRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should get tickets by movie successfully")
    void testGetTicketsByMovieSuccess() {
        List<Ticket> ticketList = new ArrayList<>();
        ticketList.add(testTicket);
        when(ticketService.getTicketsByMovie(1L)).thenReturn(ticketList);

        ResponseEntity<ApiResponse> response = ticketController.getTicketsByMovie(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Tickets retrieved successfully", response.getBody().getMessage());
    }

    @Test
    @DisplayName("Should get empty list when no tickets for movie")
    void testGetTicketsByMovieEmpty() {
        when(ticketService.getTicketsByMovie(999L)).thenReturn(new ArrayList<>());

        ResponseEntity<ApiResponse> response = ticketController.getTicketsByMovie(999L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should handle error when getting tickets by movie")
    void testGetTicketsByMovieError() {
        when(ticketService.getTicketsByMovie(1L)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<ApiResponse> response = ticketController.getTicketsByMovie(1L);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should get tickets by user successfully")
    void testGetTicketsByUserSuccess() {
        List<Ticket> ticketList = new ArrayList<>();
        ticketList.add(testTicket);
        when(ticketService.getTicketsByUser(1L)).thenReturn(ticketList);

        ResponseEntity<ApiResponse> response = ticketController.getTicketsByUser(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Tickets retrieved successfully", response.getBody().getMessage());
    }

    @Test
    @DisplayName("Should get empty list when user has no tickets")
    void testGetTicketsByUserEmpty() {
        when(ticketService.getTicketsByUser(999L)).thenReturn(new ArrayList<>());

        ResponseEntity<ApiResponse> response = ticketController.getTicketsByUser(999L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should handle error when getting tickets by user")
    void testGetTicketsByUserError() {
        when(ticketService.getTicketsByUser(1L)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<ApiResponse> response = ticketController.getTicketsByUser(1L);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }
}
