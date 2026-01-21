package com.moviebooking.controller;

import com.moviebooking.dto.ApiResponse;
import com.moviebooking.entity.Movie;
import com.moviebooking.service.MovieService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1.0/moviebooking")
public class MovieController {

    private static final Logger logger = LoggerFactory.getLogger(MovieController.class);
    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllMovies() {
        try {
            logger.info("Fetching all movies");
            List<Movie> movies = movieService.getAllMovies();
            logger.info("Retrieved {} movies", movies.size());
            return ResponseEntity.ok(ApiResponse.success("Movies retrieved successfully", movies));
        } catch (Exception e) {
            logger.error("Error fetching all movies", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Error fetching movies: " + e.getMessage()));
        }
    }

    @GetMapping("/movies/search/{moviename}")
    public ResponseEntity<ApiResponse> searchMovies(@PathVariable String moviename) {
        try {
            logger.info("Searching for movies with name: {}", moviename);
            List<Movie> movies = movieService.searchMoviesByName(moviename);
            logger.info("Found {} movies matching: {}", movies.size(), moviename);
            return ResponseEntity.ok(ApiResponse.success("Movies found", movies));
        } catch (Exception e) {
            logger.error("Error searching movies", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Error searching movies: " + e.getMessage()));
        }
    }

    @PutMapping("/{moviename}/update/{ticket}")
    public ResponseEntity<ApiResponse> updateTicketStatus(@PathVariable String moviename, @PathVariable String ticket) {
        try {
            logger.info("Updating ticket status for movie: {}", moviename);
            Movie movie = movieService.updateTicketStatus(moviename);
            logger.info("Ticket status updated for movie: {}", moviename);
            return ResponseEntity.ok(ApiResponse.success("Ticket status updated successfully", movie));
        } catch (IllegalArgumentException e) {
            logger.error("Update ticket status failed: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            logger.error("Unexpected error updating ticket status", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Error updating ticket status: " + e.getMessage()));
        }
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse> addMovie(@RequestBody Movie movie) {
        try {
            logger.info("Adding new movie: {}", movie.getMovieName());
            Movie addedMovie = movieService.addMovie(movie);
            logger.info("Movie added successfully with id: {}", addedMovie.getId());
            return ResponseEntity.status(201)
                    .body(ApiResponse.success("Movie added successfully", addedMovie));
        } catch (IllegalArgumentException e) {
            logger.error("Add movie failed: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            logger.error("Unexpected error adding movie", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Error adding movie: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}/update")
    public ResponseEntity<ApiResponse> updateMovie(@PathVariable Long id, @RequestBody Movie movieDetails) {
        try {
            logger.info("Updating movie with id: {}", id);
            Movie updatedMovie = movieService.updateMovie(id, movieDetails);
            logger.info("Movie updated successfully with id: {}", id);
            return ResponseEntity.ok(ApiResponse.success("Movie updated successfully", updatedMovie));
        } catch (IllegalArgumentException e) {
            logger.error("Update movie failed: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            logger.error("Unexpected error updating movie", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Error updating movie: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{moviename}/delete/{id}")
    public ResponseEntity<ApiResponse> deleteMovie(@PathVariable String moviename, @PathVariable Long id) {
        try {
            logger.info("Deleting movie: {} with id: {}", moviename, id);
            movieService.deleteMovie(moviename, id);
            logger.info("Movie deleted: {}", moviename);
            return ResponseEntity.ok(ApiResponse.success("Movie deleted successfully"));
        } catch (Exception e) {
            logger.error("Error deleting movie", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
