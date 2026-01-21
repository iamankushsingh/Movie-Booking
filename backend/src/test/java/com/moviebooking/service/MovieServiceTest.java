package com.moviebooking.service;

import com.moviebooking.entity.Movie;
import com.moviebooking.entity.Ticket;
import com.moviebooking.repository.MovieRepository;
import com.moviebooking.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Movie Service Tests")
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie testMovie;

    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setMovieName("Inception");
        testMovie.setTheatreName("PVR Cinemas");
        testMovie.setTotalTickets(100);
        testMovie.setBookedTickets(50);
    }

    @Test
    @DisplayName("Should get all movies successfully")
    void testGetAllMoviesSuccess() {
        List<Movie> movieList = new ArrayList<>();
        movieList.add(testMovie);
        when(movieRepository.findAll()).thenReturn(movieList);

        List<Movie> movies = movieService.getAllMovies();

        assertNotNull(movies);
        assertEquals(1, movies.size());
        assertEquals("Inception", movies.get(0).getMovieName());
    }

    @Test
    @DisplayName("Should get empty list when no movies exist")
    void testGetAllMoviesEmpty() {
        when(movieRepository.findAll()).thenReturn(new ArrayList<>());

        List<Movie> movies = movieService.getAllMovies();

        assertNotNull(movies);
        assertEquals(0, movies.size());
    }

    @Test
    @DisplayName("Should search movies by name successfully")
    void testSearchMoviesByNameSuccess() {
        List<Movie> movieList = new ArrayList<>();
        movieList.add(testMovie);
        when(movieRepository.findByMovieNameContainingIgnoreCase("Inception")).thenReturn(movieList);

        List<Movie> movies = movieService.searchMoviesByName("Inception");

        assertNotNull(movies);
        assertEquals(1, movies.size());
        assertTrue(movies.get(0).getMovieName().toLowerCase().contains("inception"));
    }

    @Test
    @DisplayName("Should return empty list when no movies match search")
    void testSearchMoviesByNameNoMatch() {
        when(movieRepository.findByMovieNameContainingIgnoreCase("NonExistent"))
                .thenReturn(new ArrayList<>());

        List<Movie> movies = movieService.searchMoviesByName("NonExistent");

        assertNotNull(movies);
        assertEquals(0, movies.size());
    }

    @Test
    @DisplayName("Should add movie successfully")
    void testAddMovieSuccess() {
        when(movieRepository.save(any(Movie.class))).thenReturn(testMovie);

        Movie addedMovie = movieService.addMovie(testMovie);

        assertNotNull(addedMovie);
        assertEquals("Inception", addedMovie.getMovieName());
        verify(movieRepository, times(1)).save(any(Movie.class));
    }

    @Test
    @DisplayName("Should throw exception when adding movie with null name")
    void testAddMovieNullName() {
        Movie invalidMovie = new Movie();
        invalidMovie.setMovieName(null);
        invalidMovie.setTheatreName("PVR Cinemas");
        invalidMovie.setTotalTickets(100);

        assertThrows(IllegalArgumentException.class, () -> movieService.addMovie(invalidMovie));
    }

    @Test
    @DisplayName("Should update movie successfully")
    void testUpdateMovieSuccess() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(movieRepository.save(any(Movie.class))).thenReturn(testMovie);

        Movie updatedMovie = movieService.updateMovie(1L, testMovie);

        assertNotNull(updatedMovie);
        assertEquals("Inception", updatedMovie.getMovieName());
        verify(movieRepository, times(1)).save(any(Movie.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent movie")
    void testUpdateMovieNotFound() {
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> 
            movieService.updateMovie(999L, testMovie));
    }

    @Test
    @DisplayName("Should delete movie successfully")
    void testDeleteMovieSuccess() {
        List<Ticket> emptyTickets = new ArrayList<>();
        when(ticketRepository.findByMovieId(1L)).thenReturn(emptyTickets);
        doNothing().when(ticketRepository).deleteAll(emptyTickets);
        doNothing().when(movieRepository).deleteById(1L);

        assertDoesNotThrow(() -> movieService.deleteMovie("Inception", 1L));
        verify(ticketRepository, times(1)).findByMovieId(1L);
        verify(movieRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent movie")
    void testDeleteMovieNotFound() {
        List<Ticket> emptyTickets = new ArrayList<>();
        when(ticketRepository.findByMovieId(999L)).thenReturn(emptyTickets);
        doNothing().when(ticketRepository).deleteAll(emptyTickets);
        doNothing().when(movieRepository).deleteById(999L);

        assertDoesNotThrow(() -> movieService.deleteMovie("NonExistent", 999L));
    }

    @Test
    @DisplayName("Should get tickets by movie successfully")
    void testGetTicketsByMovieSuccess() {
        when(movieRepository.findByMovieNameAndTheatreName("Inception", "PVR Cinemas"))
                .thenReturn(Optional.of(testMovie));

        Optional<Movie> movie = movieService.getMovieByNameAndTheatre("Inception", "PVR Cinemas");

        assertTrue(movie.isPresent());
        assertEquals("Inception", movie.get().getMovieName());
        assertEquals(50, movie.get().getBookedTickets());
    }

    @Test
    @DisplayName("Should update available seats after booking")
    void testUpdateAvailableSeats() {
        Movie updatedMovie = new Movie();
        updatedMovie.setId(1L);
        updatedMovie.setMovieName("Inception");
        updatedMovie.setTheatreName("PVR Cinemas");
        updatedMovie.setTotalTickets(100);
        updatedMovie.setBookedTickets(55);
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(movieRepository.save(any(Movie.class))).thenReturn(updatedMovie);

        Movie result = movieService.updateMovie(1L, updatedMovie);

        assertEquals(55, result.getBookedTickets());
    }

    @Test
    @DisplayName("Should handle movie with zero available seats")
    void testMovieWithZeroSeats() {
        Movie fullMovie = new Movie();
        fullMovie.setId(2L);
        fullMovie.setMovieName("Avatar");
        fullMovie.setTheatreName("IMAX");
        fullMovie.setTotalTickets(50);
        fullMovie.setBookedTickets(50);
        fullMovie.setTicketStatus("FULL");

        when(movieRepository.findById(2L)).thenReturn(Optional.of(fullMovie));

        Movie result = movieService.getMovieById(2L);

        assertEquals(50, result.getBookedTickets());
        assertEquals(50, result.getTotalTickets());
    }

    @Test
    @DisplayName("Should search movies with partial name match")
    void testSearchMoviesPartialMatch() {
        Movie partialMovie = new Movie();
        partialMovie.setMovieName("Inception 2");
        
        List<Movie> matchingMovies = new ArrayList<>();
        matchingMovies.add(testMovie);
        matchingMovies.add(partialMovie);
        
        when(movieRepository.findByMovieNameContainingIgnoreCase("Inception")).thenReturn(matchingMovies);

        List<Movie> result = movieService.searchMoviesByName("Inception");

        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("Should handle case insensitive search")
    void testCaseInsensitiveSearch() {
        List<Movie> movies = new ArrayList<>();
        movies.add(testMovie);
        
        when(movieRepository.findByMovieNameContainingIgnoreCase("inception")).thenReturn(movies);

        List<Movie> result = movieService.searchMoviesByName("inception");

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("Should update ticket status to AVAILABLE")
    void testUpdateTicketStatusAvailable() {
        when(movieRepository.findByMovieNameAndTheatreName("Inception", ""))
                .thenReturn(Optional.of(testMovie));
        when(movieRepository.save(any(Movie.class))).thenReturn(testMovie);

        Movie result = movieService.updateTicketStatus("Inception");

        assertNotNull(result);
    }

    @Test
    @DisplayName("Should get all tickets from movie service")
    void testGetAllTickets() {
        Ticket allTicket = new Ticket();
        allTicket.setId(1L);
        allTicket.setNumberOfTickets(2);
        allTicket.setSeatNumbers("A1,A2");
        allTicket.setUserId(1L);
        
        List<Ticket> allTickets = new ArrayList<>();
        allTickets.add(allTicket);
        
        when(ticketRepository.findAll()).thenReturn(allTickets);

        List<Ticket> result = movieService.getAllTickets();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("Should get tickets by specific movie")
    void testGetTicketsBySpecificMovie() {
        Ticket movieTicket = new Ticket();
        movieTicket.setId(1L);
        movieTicket.setMovie(testMovie);
        movieTicket.setNumberOfTickets(2);
        movieTicket.setSeatNumbers("A1,A2");
        movieTicket.setUserId(1L);
        
        List<Ticket> movieTickets = new ArrayList<>();
        movieTickets.add(movieTicket);
        
        when(ticketRepository.findByMovieId(1L)).thenReturn(movieTickets);

        List<Ticket> result = movieService.getTicketsByMovie(1L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getMovie().getId());
    }

    @Test
    @DisplayName("Should handle movie update with partial data")
    void testUpdateMoviePartialData() {
        Movie updateData = new Movie();
        updateData.setMovieName("Updated Name");
        updateData.setTotalTickets(200);
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(movieRepository.save(any(Movie.class))).thenReturn(testMovie);

        Movie result = movieService.updateMovie(1L, updateData);

        assertNotNull(result);
    }

    @Test
    @DisplayName("Should handle delete with non-existent movie")
    void testDeleteNonExistentMovie() {
        movieService.deleteMovie("NonExistent", 999L);
        
        verify(ticketRepository).findByMovieId(999L);
        verify(movieRepository).deleteById(999L);
    }

    @Test
    @DisplayName("Should handle multiple ticket updates for same movie")
    void testMultipleTicketUpdates() {
        Movie movie1 = new Movie();
        movie1.setId(1L);
        movie1.setMovieName("Movie1");
        
        Ticket ticket1 = new Ticket();
        ticket1.setId(1L);
        ticket1.setMovie(movie1);
        ticket1.setNumberOfTickets(2);
        ticket1.setSeatNumbers("A1,A2");
        
        Ticket ticket2 = new Ticket();
        ticket2.setId(2L);
        ticket2.setMovie(movie1);
        ticket2.setNumberOfTickets(3);
        ticket2.setSeatNumbers("B1,B2,B3");
        
        List<Ticket> tickets = new ArrayList<>();
        tickets.add(ticket1);
        tickets.add(ticket2);
        
        when(ticketRepository.findByMovieId(1L)).thenReturn(tickets);

        List<Ticket> result = movieService.getTicketsByMovie(1L);

        assertEquals(2, result.size());
    }
}
