package com.moviebooking.service;

import com.moviebooking.dto.BookTicketRequest;
import com.moviebooking.entity.Movie;
import com.moviebooking.entity.Ticket;
import com.moviebooking.repository.MovieRepository;
import com.moviebooking.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Ticket Service Tests")
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private TicketService ticketService;

    private Movie testMovie;
    private Ticket testTicket;
    private BookTicketRequest bookTicketRequest;

    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setMovieName("Inception");
        testMovie.setTheatreName("PVR Cinemas");
        testMovie.setTotalTickets(100);
        testMovie.setBookedTickets(0);
        testMovie.setTicketStatus("AVAILABLE");

        testTicket = new Ticket();
        testTicket.setId(1L);
        testTicket.setMovie(testMovie);
        testTicket.setNumberOfTickets(2);
        testTicket.setSeatNumbers("A1,A2");
        testTicket.setUserId(1L);

        bookTicketRequest = new BookTicketRequest("Inception", "PVR Cinemas", 2, "B1,B2", 1L);
    }

    @Test
    @DisplayName("Should book ticket successfully with new seats")
    void testBookTicketSuccess() {
        when(movieRepository.findByMovieNameAndTheatreName("Inception", "PVR Cinemas"))
                .thenReturn(Optional.of(testMovie));
        when(ticketRepository.findByMovieId(1L)).thenReturn(new ArrayList<>());
        when(ticketRepository.save(any(Ticket.class))).thenReturn(testTicket);

        Ticket result = ticketService.bookTicket(bookTicketRequest);

        assertNotNull(result);
        assertEquals(2, result.getNumberOfTickets());
        verify(ticketRepository, times(1)).save(any(Ticket.class));
    }

    @Test
    @DisplayName("Should throw exception when movie not found")
    void testBookTicketMovieNotFound() {
        when(movieRepository.findByMovieNameAndTheatreName("NonExistent", "PVR Cinemas"))
                .thenReturn(Optional.empty());

        BookTicketRequest request = new BookTicketRequest("NonExistent", "PVR Cinemas", 2, "A1,A2", 1L);
        
        assertThrows(IllegalArgumentException.class, () -> ticketService.bookTicket(request));
    }

    @Test
    @DisplayName("Should throw exception when seat count mismatch")
    void testBookTicketSeatCountMismatch() {
        when(movieRepository.findByMovieNameAndTheatreName("Inception", "PVR Cinemas"))
                .thenReturn(Optional.of(testMovie));

        BookTicketRequest request = new BookTicketRequest("Inception", "PVR Cinemas", 3, "A1,A2", 1L);
        
        assertThrows(IllegalArgumentException.class, () -> ticketService.bookTicket(request));
    }

    @Test
    @DisplayName("Should throw exception when seat already booked")
    void testBookTicketSeatAlreadyBooked() {
        when(movieRepository.findByMovieNameAndTheatreName("Inception", "PVR Cinemas"))
                .thenReturn(Optional.of(testMovie));
        
        // Existing ticket with A1 booked
        Ticket existingTicket = new Ticket();
        existingTicket.setSeatNumbers("A1,A2");
        when(ticketRepository.findByMovieId(1L)).thenReturn(Arrays.asList(existingTicket));

        BookTicketRequest request = new BookTicketRequest("Inception", "PVR Cinemas", 2, "A1,B1", 1L);
        
        assertThrows(IllegalArgumentException.class, () -> ticketService.bookTicket(request));
    }

    @Test
    @DisplayName("Should get tickets by movie successfully")
    void testGetTicketsByMovieSuccess() {
        List<Ticket> expectedTickets = Arrays.asList(testTicket);
        when(ticketRepository.findByMovieId(1L)).thenReturn(expectedTickets);

        List<Ticket> result = ticketService.getTicketsByMovie(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("A1,A2", result.get(0).getSeatNumbers());
    }

    @Test
    @DisplayName("Should get booked tickets count")
    void testGetBookedTicketsCount() {
        when(ticketRepository.countByMovieId(1L)).thenReturn(5);

        Integer count = ticketService.getBookedTicketsCount(1L);

        assertEquals(5, count);
        verify(ticketRepository, times(1)).countByMovieId(1L);
    }

    @Test
    @DisplayName("Should get tickets by user")
    void testGetTicketsByUser() {
        List<Ticket> userTickets = Arrays.asList(testTicket);
        when(ticketRepository.findByUserId(1L)).thenReturn(userTickets);

        List<Ticket> result = ticketService.getTicketsByUser(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getUserId());
    }

    @Test
    @DisplayName("Should get all tickets")
    void testGetAllTickets() {
        List<Ticket> allTickets = Arrays.asList(testTicket);
        when(ticketRepository.findAll()).thenReturn(allTickets);

        List<Ticket> result = ticketService.getAllTickets();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("Should book multiple tickets for same user")
    void testBookMultipleTickets() {
        when(movieRepository.findByMovieNameAndTheatreName("Inception", "PVR Cinemas"))
                .thenReturn(Optional.of(testMovie));
        when(ticketRepository.findByMovieId(1L)).thenReturn(new ArrayList<>());
        when(ticketRepository.save(any(Ticket.class))).thenReturn(testTicket);

        BookTicketRequest req1 = new BookTicketRequest("Inception", "PVR Cinemas", 2, "A1,A2", 1L);
        BookTicketRequest req2 = new BookTicketRequest("Inception", "PVR Cinemas", 3, "B1,B2,B3", 2L);

        Ticket result1 = ticketService.bookTicket(req1);
        assertNotNull(result1);
        
        // For second booking, we need updated mock
        when(ticketRepository.findByMovieId(1L)).thenReturn(Arrays.asList(result1));
        
        Ticket result2 = ticketService.bookTicket(req2);
        assertNotNull(result2);
    }

    @Test
    @DisplayName("Should handle empty ticket list")
    void testGetEmptyTicketList() {
        when(ticketRepository.findByMovieId(1L)).thenReturn(new ArrayList<>());

        List<Ticket> result = ticketService.getTicketsByMovie(1L);

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    @DisplayName("Should book ticket with single seat")
    void testBookSingleTicket() {
        Ticket singleTicket = new Ticket();
        singleTicket.setId(2L);
        singleTicket.setNumberOfTickets(1);
        singleTicket.setSeatNumbers("C1");
        singleTicket.setUserId(3L);

        when(movieRepository.findByMovieNameAndTheatreName("Inception", "PVR Cinemas"))
                .thenReturn(Optional.of(testMovie));
        when(ticketRepository.findByMovieId(1L)).thenReturn(new ArrayList<>());
        when(ticketRepository.save(any(Ticket.class))).thenReturn(singleTicket);

        BookTicketRequest request = new BookTicketRequest("Inception", "PVR Cinemas", 1, "C1", 3L);
        Ticket result = ticketService.bookTicket(request);

        assertNotNull(result);
        assertEquals(1, result.getNumberOfTickets());
    }

    @Test
    @DisplayName("Should handle seat numbers with spaces")
    void testBookTicketWithSpacesInSeats() {
        when(movieRepository.findByMovieNameAndTheatreName("Inception", "PVR Cinemas"))
                .thenReturn(Optional.of(testMovie));
        when(ticketRepository.findByMovieId(1L)).thenReturn(new ArrayList<>());
        when(ticketRepository.save(any(Ticket.class))).thenReturn(testTicket);

        BookTicketRequest request = new BookTicketRequest("Inception", "PVR Cinemas", 2, " A1 , A2 ", 1L);
        Ticket result = ticketService.bookTicket(request);

        assertNotNull(result);
    }

    @Test
    @DisplayName("Should get booked tickets count for empty movie")
    void testGetBookedTicketsCountZero() {
        when(ticketRepository.countByMovieId(2L)).thenReturn(0);

        Integer count = ticketService.getBookedTicketsCount(2L);

        assertEquals(0, count);
    }
}
