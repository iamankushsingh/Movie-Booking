package com.moviebooking.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("User Entity Tests")
class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
    }

    @Test
    @DisplayName("Should set and get id")
    void testId() {
        Long id = 1L;
        user.setId(id);
        assertEquals(id, user.getId());
    }

    @Test
    @DisplayName("Should set and get loginId")
    void testLoginId() {
        String loginId = "testuser";
        user.setLoginId(loginId);
        assertEquals(loginId, user.getLoginId());
    }

    @Test
    @DisplayName("Should set and get email")
    void testEmail() {
        String email = "test@example.com";
        user.setEmail(email);
        assertEquals(email, user.getEmail());
    }

    @Test
    @DisplayName("Should set and get password")
    void testPassword() {
        String password = "hashedpassword";
        user.setPassword(password);
        assertEquals(password, user.getPassword());
    }

    @Test
    @DisplayName("Should set and get firstName")
    void testFirstName() {
        String firstName = "John";
        user.setFirstName(firstName);
        assertEquals(firstName, user.getFirstName());
    }

    @Test
    @DisplayName("Should set and get lastName")
    void testLastName() {
        String lastName = "Doe";
        user.setLastName(lastName);
        assertEquals(lastName, user.getLastName());
    }

    @Test
    @DisplayName("Should set and get contactNumber")
    void testContactNumber() {
        String contactNumber = "1234567890";
        user.setContactNumber(contactNumber);
        assertEquals(contactNumber, user.getContactNumber());
    }

    @Test
    @DisplayName("Should set and get role")
    void testRole() {
        String role = "USER";
        user.setRole(role);
        assertEquals(role, user.getRole());
    }

    @Test
    @DisplayName("Should create complete user")
    void testCompleteUser() {
        User u = new User();
        u.setId(1L);
        u.setLoginId("john_doe");
        u.setEmail("john@example.com");
        u.setPassword("hashedpass");
        u.setFirstName("John");
        u.setLastName("Doe");
        u.setContactNumber("9876543210");
        u.setRole("USER");
        
        assertEquals(1L, u.getId());
        assertEquals("john_doe", u.getLoginId());
        assertEquals("john@example.com", u.getEmail());
        assertEquals("hashedpass", u.getPassword());
        assertEquals("John", u.getFirstName());
        assertEquals("Doe", u.getLastName());
        assertEquals("9876543210", u.getContactNumber());
        assertEquals("USER", u.getRole());
    }
}

@DisplayName("Movie Entity Tests")
class MovieTest {

    private Movie movie;

    @BeforeEach
    void setUp() {
        movie = new Movie();
    }

    @Test
    @DisplayName("Should set and get id")
    void testId() {
        Long id = 1L;
        movie.setId(id);
        assertEquals(id, movie.getId());
    }

    @Test
    @DisplayName("Should set and get movieName")
    void testMovieName() {
        String movieName = "Inception";
        movie.setMovieName(movieName);
        assertEquals(movieName, movie.getMovieName());
    }

    @Test
    @DisplayName("Should set and get theatreName")
    void testTheatreName() {
        String theatreName = "PVR Cinema";
        movie.setTheatreName(theatreName);
        assertEquals(theatreName, movie.getTheatreName());
    }

    @Test
    @DisplayName("Should set and get totalTickets")
    void testTotalTickets() {
        Integer totalTickets = 100;
        movie.setTotalTickets(totalTickets);
        assertEquals(totalTickets, movie.getTotalTickets());
    }

    @Test
    @DisplayName("Should set and get bookedTickets")
    void testBookedTickets() {
        Integer bookedTickets = 50;
        movie.setBookedTickets(bookedTickets);
        assertEquals(bookedTickets, movie.getBookedTickets());
    }

    @Test
    @DisplayName("Should set and get ticketStatus")
    void testTicketStatus() {
        String ticketStatus = "AVAILABLE";
        movie.setTicketStatus(ticketStatus);
        assertEquals(ticketStatus, movie.getTicketStatus());
    }

    @Test
    @DisplayName("Should create complete movie")
    void testCompleteMovie() {
        Movie m = new Movie();
        m.setId(1L);
        m.setMovieName("Interstellar");
        m.setTheatreName("IMAX Theater");
        m.setTotalTickets(150);
        m.setBookedTickets(75);
        m.setTicketStatus("AVAILABLE");
        
        assertEquals(1L, m.getId());
        assertEquals("Interstellar", m.getMovieName());
        assertEquals("IMAX Theater", m.getTheatreName());
        assertEquals(150, m.getTotalTickets());
        assertEquals(75, m.getBookedTickets());
        assertEquals("AVAILABLE", m.getTicketStatus());
    }
}

@DisplayName("Ticket Entity Tests")
class TicketTest {

    private Ticket ticket;

    @BeforeEach
    void setUp() {
        ticket = new Ticket();
    }

    @Test
    @DisplayName("Should set and get id")
    void testId() {
        Long id = 1L;
        ticket.setId(id);
        assertEquals(id, ticket.getId());
    }

    @Test
    @DisplayName("Should set and get movie")
    void testMovie() {
        Movie movie = new Movie();
        movie.setId(1L);
        ticket.setMovie(movie);
        assertEquals(movie, ticket.getMovie());
    }

    @Test
    @DisplayName("Should set and get numberOfTickets")
    void testNumberOfTickets() {
        Integer numberOfTickets = 3;
        ticket.setNumberOfTickets(numberOfTickets);
        assertEquals(numberOfTickets, ticket.getNumberOfTickets());
    }

    @Test
    @DisplayName("Should set and get seatNumbers")
    void testSeatNumbers() {
        String seatNumbers = "A1,A2,A3";
        ticket.setSeatNumbers(seatNumbers);
        assertEquals(seatNumbers, ticket.getSeatNumbers());
    }

    @Test
    @DisplayName("Should set and get userId")
    void testUserId() {
        Long userId = 5L;
        ticket.setUserId(userId);
        assertEquals(userId, ticket.getUserId());
    }

    @Test
    @DisplayName("Should create complete ticket")
    void testCompleteTicket() {
        Movie movie = new Movie();
        movie.setId(1L);
        movie.setMovieName("Avatar");
        
        Ticket t = new Ticket();
        t.setId(1L);
        t.setMovie(movie);
        t.setNumberOfTickets(2);
        t.setSeatNumbers("B5,B6");
        t.setUserId(10L);
        
        assertEquals(1L, t.getId());
        assertEquals(movie, t.getMovie());
        assertEquals(2, t.getNumberOfTickets());
        assertEquals("B5,B6", t.getSeatNumbers());
        assertEquals(10L, t.getUserId());
    }

    @Test
    @DisplayName("Should handle null movie")
    void testNullMovie() {
        ticket.setMovie(null);
        assertNull(ticket.getMovie());
    }
}
