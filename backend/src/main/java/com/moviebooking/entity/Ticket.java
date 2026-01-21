package com.moviebooking.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Movie is mandatory")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @NotNull(message = "Number of tickets is mandatory")
    @Positive(message = "Number of tickets must be positive")
    @Column(name = "number_of_tickets", nullable = false)
    private Integer numberOfTickets;

    @NotBlank(message = "Seat numbers are mandatory")
    @Column(name = "seat_numbers", nullable = false, length = 500)
    private String seatNumbers;

    @Column(name = "user_id")
    private Long userId;

    public Ticket() {
    }

    public Ticket(Long id, Movie movie, Integer numberOfTickets, String seatNumbers, Long userId) {
        this.id = id;
        this.movie = movie;
        this.numberOfTickets = numberOfTickets;
        this.seatNumbers = seatNumbers;
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public Integer getNumberOfTickets() {
        return numberOfTickets;
    }

    public void setNumberOfTickets(Integer numberOfTickets) {
        this.numberOfTickets = numberOfTickets;
    }

    public String getSeatNumbers() {
        return seatNumbers;
    }

    public void setSeatNumbers(String seatNumbers) {
        this.seatNumbers = seatNumbers;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
