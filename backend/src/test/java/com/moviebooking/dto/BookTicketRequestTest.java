package com.moviebooking.dto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Book Ticket Request DTO Tests")
class BookTicketRequestTest {

    private BookTicketRequest bookTicketRequest;

    @BeforeEach
    void setUp() {
        bookTicketRequest = new BookTicketRequest();
    }

    @Test
    @DisplayName("Should set and get movieName")
    void testMovieName() {
        String movieName = "Inception";
        bookTicketRequest.setMovieName(movieName);
        assertEquals(movieName, bookTicketRequest.getMovieName());
    }

    @Test
    @DisplayName("Should set and get theatreName")
    void testTheatreName() {
        String theatreName = "PVR Cinema";
        bookTicketRequest.setTheatreName(theatreName);
        assertEquals(theatreName, bookTicketRequest.getTheatreName());
    }

    @Test
    @DisplayName("Should set and get numberOfTickets")
    void testNumberOfTickets() {
        Integer numberOfTickets = 3;
        bookTicketRequest.setNumberOfTickets(numberOfTickets);
        assertEquals(numberOfTickets, bookTicketRequest.getNumberOfTickets());
    }

    @Test
    @DisplayName("Should set and get seatNumbers as string")
    void testSeatNumbersString() {
        String seatNumbers = "A1,A2,A3";
        bookTicketRequest.setSeatNumbers(seatNumbers);
        assertEquals(seatNumbers, bookTicketRequest.getSeatNumbers());
    }

    @Test
    @DisplayName("Should set and get userId")
    void testUserId() {
        Long userId = 5L;
        bookTicketRequest.setUserId(userId);
        assertEquals(userId, bookTicketRequest.getUserId());
    }

    @Test
    @DisplayName("Should create complete booking request")
    void testCompleteBookingRequest() {
        BookTicketRequest req = new BookTicketRequest();
        req.setMovieName("Avatar");
        req.setTheatreName("IMAX Theater");
        req.setNumberOfTickets(2);
        req.setSeatNumbers("B5,B6");
        req.setUserId(10L);
        
        assertEquals("Avatar", req.getMovieName());
        assertEquals("IMAX Theater", req.getTheatreName());
        assertEquals(2, req.getNumberOfTickets());
        assertEquals("B5,B6", req.getSeatNumbers());
        assertEquals(10L, req.getUserId());
    }

    @Test
    @DisplayName("Should create with constructor")
    void testConstructor() {
        BookTicketRequest req = new BookTicketRequest("Interstellar", "Cinepolis", 3, "C1,C2,C3", 8L);
        
        assertEquals("Interstellar", req.getMovieName());
        assertEquals("Cinepolis", req.getTheatreName());
        assertEquals(3, req.getNumberOfTickets());
        assertEquals("C1,C2,C3", req.getSeatNumbers());
        assertEquals(8L, req.getUserId());
    }

    @Test
    @DisplayName("Should handle single seat booking")
    void testSingleSeatBooking() {
        BookTicketRequest req = new BookTicketRequest("Titanic", "Showcase Cinema", 1, "D10", 3L);
        
        assertEquals(1, req.getNumberOfTickets());
        assertEquals("D10", req.getSeatNumbers());
    }

    @Test
    @DisplayName("Should handle multiple seats booking")
    void testMultipleSeatsBooking() {
        String seats = "E1,E2,E3,E4,E5";
        BookTicketRequest req = new BookTicketRequest("Matrix", "PVR Gold", 5, seats, 7L);
        
        assertEquals(5, req.getNumberOfTickets());
        assertEquals(seats, req.getSeatNumbers());
    }

    @Test
    @DisplayName("Should initialize empty request")
    void testEmptyRequest() {
        BookTicketRequest req = new BookTicketRequest();
        
        assertNull(req.getMovieName());
        assertNull(req.getTheatreName());
        assertNull(req.getNumberOfTickets());
        assertNull(req.getSeatNumbers());
        assertNull(req.getUserId());
    }

    @Test
    @DisplayName("Should handle seat numbers with various formats")
    void testVariousSeatFormats() {
        BookTicketRequest req = new BookTicketRequest();
        req.setSeatNumbers("A1,B10,C99,Z1");
        
        assertTrue(req.getSeatNumbers().contains("A1"));
        assertTrue(req.getSeatNumbers().contains("B10"));
        assertTrue(req.getSeatNumbers().contains("C99"));
        assertTrue(req.getSeatNumbers().contains("Z1"));
    }

    @Test
    @DisplayName("Should update all fields")
    void testUpdateAllFields() {
        BookTicketRequest req = new BookTicketRequest("Movie1", "Theatre1", 2, "A1,A2", 1L);
        
        req.setMovieName("Movie2");
        req.setTheatreName("Theatre2");
        req.setNumberOfTickets(3);
        req.setSeatNumbers("B1,B2,B3");
        req.setUserId(2L);
        
        assertEquals("Movie2", req.getMovieName());
        assertEquals("Theatre2", req.getTheatreName());
        assertEquals(3, req.getNumberOfTickets());
        assertEquals("B1,B2,B3", req.getSeatNumbers());
        assertEquals(2L, req.getUserId());
    }
}
