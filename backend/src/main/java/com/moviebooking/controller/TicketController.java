package com.moviebooking.controller;

import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.BookTicketRequest;
import com.moviebooking.entity.Ticket;
import com.moviebooking.service.TicketService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1.0/moviebooking")
public class TicketController {

    private static final Logger logger = LoggerFactory.getLogger(TicketController.class);
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/{moviename}/add")
    public ResponseEntity<ApiResponse> bookTicket(@PathVariable String moviename, @Valid @RequestBody BookTicketRequest request) {
        try {
            logger.info("Booking ticket for movie: {} for user: {}", moviename, request.getUserId());
            // Ensure moviename matches the request
            request.setMovieName(moviename);
            
            Ticket ticket = ticketService.bookTicket(request);
            logger.info("Ticket booked successfully for movie: {} with ID: {}", moviename, ticket.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Ticket booked successfully", ticket));
        } catch (IllegalArgumentException e) {
            logger.error("Ticket booking failed for movie {}: {}", moviename, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            logger.error("Unexpected error booking ticket", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error booking ticket: " + e.getMessage()));
        }
    }

    @GetMapping("/tickets/movie/{movieId}")
    public ResponseEntity<ApiResponse> getTicketsByMovie(@PathVariable Long movieId) {
        try {
            logger.info("Fetching tickets for movie: {}", movieId);
            List<Ticket> tickets = ticketService.getTicketsByMovie(movieId);
            logger.info("Retrieved {} tickets for movie: {}", tickets.size(), movieId);
            return ResponseEntity.ok(ApiResponse.success("Tickets retrieved successfully", tickets));
        } catch (Exception e) {
            logger.error("Error fetching tickets for movie", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Error fetching tickets: " + e.getMessage()));
        }
    }

    @GetMapping("/tickets/user/{userId}")
    public ResponseEntity<ApiResponse> getTicketsByUser(@PathVariable Long userId) {
        try {
            logger.info("Fetching tickets for user: {}", userId);
            List<Ticket> tickets = ticketService.getTicketsByUser(userId);
            logger.info("Retrieved {} tickets for user: {}", tickets.size(), userId);
            return ResponseEntity.ok(ApiResponse.success("Tickets retrieved successfully", tickets));
        } catch (Exception e) {
            logger.error("Error fetching tickets for user", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Error fetching tickets: " + e.getMessage()));
        }
    }

    @GetMapping("/tickets/all")
    public ResponseEntity<ApiResponse> getAllTickets() {
        try {
            logger.info("Fetching all booked tickets");
            List<Ticket> tickets = ticketService.getAllTickets();
            logger.info("Retrieved {} tickets in total", tickets.size());
            return ResponseEntity.ok(ApiResponse.success("All tickets retrieved successfully", tickets));
        } catch (Exception e) {
            logger.error("Error fetching all tickets", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Error fetching tickets: " + e.getMessage()));
        }
    }
}
