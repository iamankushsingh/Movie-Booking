package com.moviebooking.service;

import com.moviebooking.entity.Movie;
import com.moviebooking.repository.MovieRepository;
import com.moviebooking.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final TicketRepository ticketRepository;

    public MovieService(MovieRepository movieRepository, TicketRepository ticketRepository) {
        this.movieRepository = movieRepository;
        this.ticketRepository = ticketRepository;
    }

    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    public List<Movie> searchMoviesByName(String movieName) {
        return movieRepository.findByMovieNameContainingIgnoreCase(movieName);
    }

    public Optional<Movie> getMovieByNameAndTheatre(String movieName, String theatreName) {
        return movieRepository.findByMovieNameAndTheatreName(movieName, theatreName);
    }

    @Transactional
    public Movie updateTicketStatus(String movieName) {
        Optional<Movie> movieOptional = movieRepository.findByMovieNameAndTheatreName(movieName, "");
        
        if (movieOptional.isEmpty()) {
            // Try to find by movie name only (assuming unique movie names)
            List<Movie> movies = movieRepository.findByMovieNameContainingIgnoreCase(movieName);
            if (movies.isEmpty()) {
                throw new IllegalArgumentException("Movie not found: " + movieName);
            }
            movieOptional = Optional.of(movies.get(0));
        }

        Movie movie = movieOptional.get();
        
        // Calculate booked tickets for this movie
        List<com.moviebooking.entity.Ticket> tickets = ticketRepository.findByMovieId(movie.getId());
        int totalBooked = tickets.stream()
                .mapToInt(com.moviebooking.entity.Ticket::getNumberOfTickets)
                .sum();
        
        movie.setBookedTickets(totalBooked);
        
        // Update ticket status
        int availableTickets = movie.getTotalTickets() - totalBooked;
        if (availableTickets <= 0) {
            movie.setTicketStatus("SOLD OUT");
        } else {
            movie.setTicketStatus("BOOK ASAP");
        }
        
        return movieRepository.save(movie);
    }

    @Transactional
    public void deleteMovie(String movieName, Long id) {
        // Delete all tickets associated with this movie first
        List<com.moviebooking.entity.Ticket> tickets = ticketRepository.findByMovieId(id);
        ticketRepository.deleteAll(tickets);
        
        // Then delete the movie
        movieRepository.deleteById(id);
    }

    public Movie getMovieById(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found with id: " + id));
    }

    @Transactional
    public Movie addMovie(Movie movie) {
        if (movie.getTotalTickets() == null || movie.getTotalTickets() <= 0) {
            throw new IllegalArgumentException("Total tickets must be greater than 0");
        }
        if (movie.getMovieName() == null || movie.getMovieName().trim().isEmpty()) {
            throw new IllegalArgumentException("Movie name is required");
        }
        if (movie.getTheatreName() == null || movie.getTheatreName().trim().isEmpty()) {
            throw new IllegalArgumentException("Theatre name is required");
        }
        
        if (movie.getTicketStatus() == null) {
            movie.setTicketStatus("BOOK ASAP");
        }
        if (movie.getBookedTickets() == null) {
            movie.setBookedTickets(0);
        }
        
        return movieRepository.save(movie);
    }

    @Transactional
    public Movie updateMovie(Long id, Movie movieDetails) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found with id: " + id));
        
        if (movieDetails.getMovieName() != null && !movieDetails.getMovieName().trim().isEmpty()) {
            movie.setMovieName(movieDetails.getMovieName());
        }
        
        if (movieDetails.getTheatreName() != null && !movieDetails.getTheatreName().trim().isEmpty()) {
            movie.setTheatreName(movieDetails.getTheatreName());
        }
        
        if (movieDetails.getTotalTickets() != null && movieDetails.getTotalTickets() > 0) {
            movie.setTotalTickets(movieDetails.getTotalTickets());
        }
        
        if (movieDetails.getTicketStatus() != null && !movieDetails.getTicketStatus().trim().isEmpty()) {
            movie.setTicketStatus(movieDetails.getTicketStatus());
        }
        
        return movieRepository.save(movie);
    }

    public List<com.moviebooking.entity.Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public List<com.moviebooking.entity.Ticket> getTicketsByMovie(Long movieId) {
        return ticketRepository.findByMovieId(movieId);
    }
}
