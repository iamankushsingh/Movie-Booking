package com.moviebooking.repository;

import com.moviebooking.entity.Movie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@DisplayName("MovieRepository Custom Methods Tests")
class MovieRepositoryCustomTest {

    @Autowired
    private MovieRepository movieRepository;

    private Movie testMovie;

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();
        testMovie = new Movie();
        testMovie.setMovieName("Inception");
        testMovie.setTheatreName("PVR Cinemas");
        testMovie.setTotalTickets(100);
        testMovie.setBookedTickets(50);
        movieRepository.save(testMovie);
    }

    @Test
    @DisplayName("Should find movie by name and theatre name")
    void testFindByMovieNameAndTheatreName() {
        Optional<Movie> result = movieRepository.findByMovieNameAndTheatreName("Inception", "PVR Cinemas");
        
        assertTrue(result.isPresent());
        assertEquals("Inception", result.get().getMovieName());
        assertEquals("PVR Cinemas", result.get().getTheatreName());
    }

    @Test
    @DisplayName("Should return empty when movie not found by name and theatre")
    void testFindByMovieNameAndTheatreNameNotFound() {
        Optional<Movie> result = movieRepository.findByMovieNameAndTheatreName("Avatar", "INOX");
        
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Should find movies by name containing ignore case")
    void testFindByMovieNameContainingIgnoreCase() {
        List<Movie> result = movieRepository.findByMovieNameContainingIgnoreCase("incep");
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("Should return empty list for no matching movies")
    void testFindByMovieNameContainingIgnoreCaseNoMatch() {
        List<Movie> result = movieRepository.findByMovieNameContainingIgnoreCase("xyz123");
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should find movies case-insensitively")
    void testFindByMovieNameContainingIgnoreCaseUpperCase() {
        List<Movie> result = movieRepository.findByMovieNameContainingIgnoreCase("INCEPTION");
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("Should find multiple movies with similar names")
    void testFindMultipleMoviesSimilarNames() {
        Movie movie2 = new Movie();
        movie2.setMovieName("Inception 2");
        movie2.setTheatreName("IMAX");
        movie2.setTotalTickets(150);
        movieRepository.save(movie2);

        List<Movie> result = movieRepository.findByMovieNameContainingIgnoreCase("inception");
        
        assertEquals(2, result.size());
    }
}
