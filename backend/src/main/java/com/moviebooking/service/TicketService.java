package com.moviebooking.service;

import com.moviebooking.dto.BookTicketRequest;
import com.moviebooking.entity.Movie;
import com.moviebooking.entity.Ticket;
import com.moviebooking.repository.MovieRepository;
import com.moviebooking.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final MovieRepository movieRepository;

    public TicketService(TicketRepository ticketRepository, MovieRepository movieRepository) {
        this.ticketRepository = ticketRepository;
        this.movieRepository = movieRepository;
    }

    @Transactional
    public Ticket bookTicket(BookTicketRequest request) {
        // Find the movie
        Movie movie = movieRepository.findByMovieNameAndTheatreName(request.getMovieName(), request.getTheatreName())
                .orElseThrow(() -> new IllegalArgumentException("Movie not found: " + request.getMovieName() + " at " + request.getTheatreName()));

        // Validate seat numbers format and parse them
        String[] seatArray = request.getSeatNumbers().split(",");
        Set<String> requestedSeats = Arrays.stream(seatArray)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());

        if (requestedSeats.size() != request.getNumberOfTickets()) {
            throw new IllegalArgumentException("Number of seat numbers must match the number of tickets");
        }

        // Check if seats are already booked
        List<Ticket> existingTickets = ticketRepository.findByMovieId(movie.getId());
        Set<String> bookedSeats = new HashSet<>();
        for (Ticket ticket : existingTickets) {
            String[] bookedSeatArray = ticket.getSeatNumbers().split(",");
            for (String seat : bookedSeatArray) {
                bookedSeats.add(seat.trim());
            }
        }

        // Check for seat conflicts
        for (String seat : requestedSeats) {
            if (bookedSeats.contains(seat)) {
                throw new IllegalArgumentException("Seat " + seat + " is already booked");
            }
        }

        // Check if enough tickets are available
        int totalBooked = existingTickets.stream()
                .mapToInt(Ticket::getNumberOfTickets)
                .sum();
        
        int availableTickets = movie.getTotalTickets() - totalBooked;
        
        if (availableTickets < request.getNumberOfTickets()) {
            throw new IllegalArgumentException("Only " + availableTickets + " tickets available. Cannot book " + request.getNumberOfTickets() + " tickets.");
        }

        // Create and save ticket
        Ticket ticket = new Ticket();
        ticket.setMovie(movie);
        ticket.setNumberOfTickets(request.getNumberOfTickets());
        ticket.setSeatNumbers(String.join(",", requestedSeats));
        ticket.setUserId(request.getUserId());
        
        // Update movie status
        int newTotalBooked = totalBooked + request.getNumberOfTickets();
        if (movie.getTotalTickets() - newTotalBooked <= 0) {
            movie.setTicketStatus("SOLD OUT");
        } else {
            movie.setTicketStatus("BOOK ASAP");
        }
        movie.setBookedTickets(newTotalBooked);
        movieRepository.save(movie);

        return ticketRepository.save(ticket);
    }

    public List<Ticket> getTicketsByMovie(Long movieId) {
        return ticketRepository.findByMovieId(movieId);
    }

    public Integer getBookedTicketsCount(Long movieId) {
        return ticketRepository.countByMovieId(movieId);
    }

    public List<Ticket> getTicketsByUser(Long userId) {
        return ticketRepository.findByUserId(userId);
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }
}
