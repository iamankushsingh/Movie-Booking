package com.moviebooking.controller;

import com.moviebooking.dto.ApiResponse;
import com.moviebooking.entity.Movie;
import com.moviebooking.service.MovieService;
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
@DisplayName("Movie Controller Tests")
class MovieControllerTest {

    @Mock
    private MovieService movieService;

    @InjectMocks
    private MovieController movieController;

    private Movie testMovie;
    private List<Movie> movieList;

    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setMovieName("Inception");
        testMovie.setTheatreName("PVR Cinemas");
        testMovie.setTotalTickets(100);
        testMovie.setBookedTickets(50);
        testMovie.setTicketStatus("BOOK ASAP");

        movieList = new ArrayList<>();
        movieList.add(testMovie);
    }

    @Test
    @DisplayName("Should get all movies successfully")
    void testGetAllMoviesSuccess() {
        when(movieService.getAllMovies()).thenReturn(movieList);

        ResponseEntity<ApiResponse> response = movieController.getAllMovies();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Movies retrieved successfully", response.getBody().getMessage());
        verify(movieService, times(1)).getAllMovies();
    }

    @Test
    @DisplayName("Should handle error when getting all movies")
    void testGetAllMoviesError() {
        when(movieService.getAllMovies()).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<ApiResponse> response = movieController.getAllMovies();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should search movies by name successfully")
    void testSearchMoviesSuccess() {
        when(movieService.searchMoviesByName("Inception")).thenReturn(movieList);

        ResponseEntity<ApiResponse> response = movieController.searchMovies("Inception");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Movies found", response.getBody().getMessage());
    }

    @Test
    @DisplayName("Should handle search with no results")
    void testSearchMoviesNoResults() {
        when(movieService.searchMoviesByName("NonExistent")).thenReturn(new ArrayList<>());

        ResponseEntity<ApiResponse> response = movieController.searchMovies("NonExistent");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should handle error during search")
    void testSearchMoviesError() {
        when(movieService.searchMoviesByName(anyString())).thenThrow(new RuntimeException("Search error"));

        ResponseEntity<ApiResponse> response = movieController.searchMovies("Inception");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should add movie successfully")
    void testAddMovieSuccess() {
        when(movieService.addMovie(any(Movie.class))).thenReturn(testMovie);

        ResponseEntity<ApiResponse> response = movieController.addMovie(testMovie);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Movie added successfully", response.getBody().getMessage());
    }

    @Test
    @DisplayName("Should handle add movie with invalid data")
    void testAddMovieInvalidData() {
        when(movieService.addMovie(any(Movie.class)))
                .thenThrow(new IllegalArgumentException("Invalid movie data"));

        ResponseEntity<ApiResponse> response = movieController.addMovie(testMovie);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should update movie successfully")
    void testUpdateMovieSuccess() {
        when(movieService.updateMovie(1L, testMovie)).thenReturn(testMovie);

        ResponseEntity<ApiResponse> response = movieController.updateMovie(1L, testMovie);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Movie updated successfully", response.getBody().getMessage());
    }

    @Test
    @DisplayName("Should handle update movie not found")
    void testUpdateMovieNotFound() {
        when(movieService.updateMovie(999L, testMovie))
                .thenThrow(new IllegalArgumentException("Movie not found"));

        ResponseEntity<ApiResponse> response = movieController.updateMovie(999L, testMovie);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should update ticket status successfully")
    void testUpdateTicketStatusSuccess() {
        when(movieService.updateTicketStatus("Inception")).thenReturn(testMovie);

        ResponseEntity<ApiResponse> response = movieController.updateTicketStatus("Inception", "ticket");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should delete movie successfully")
    void testDeleteMovieSuccess() {
        doNothing().when(movieService).deleteMovie("Inception", 1L);

        ResponseEntity<ApiResponse> response = movieController.deleteMovie("Inception", 1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Movie deleted successfully", response.getBody().getMessage());
    }

    @Test
    @DisplayName("Should handle delete movie error")
    void testDeleteMovieError() {
        doThrow(new RuntimeException("Delete error")).when(movieService).deleteMovie("Inception", 1L);

        ResponseEntity<ApiResponse> response = movieController.deleteMovie("Inception", 1L);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    @DisplayName("Should search movies with partial name")
    void testSearchMoviesPartialName() {
        List<Movie> movieList = new ArrayList<>();
        movieList.add(testMovie);
        when(movieService.searchMoviesByName("Incep")).thenReturn(movieList);

        ResponseEntity<ApiResponse> response = movieController.searchMovies("Incep");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
    }
}
