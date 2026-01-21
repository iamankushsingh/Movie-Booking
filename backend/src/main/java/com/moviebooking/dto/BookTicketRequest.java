package com.moviebooking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class BookTicketRequest {

    @NotBlank(message = "Movie name is mandatory")
    private String movieName;

    @NotBlank(message = "Theatre name is mandatory")
    private String theatreName;

    @NotNull(message = "Number of tickets is mandatory")
    @Positive(message = "Number of tickets must be positive")
    private Integer numberOfTickets;

    @NotBlank(message = "Seat numbers are mandatory")
    private String seatNumbers;

    private Long userId;

    public BookTicketRequest() {
    }

    public BookTicketRequest(String movieName, String theatreName, Integer numberOfTickets, String seatNumbers, Long userId) {
        this.movieName = movieName;
        this.theatreName = theatreName;
        this.numberOfTickets = numberOfTickets;
        this.seatNumbers = seatNumbers;
        this.userId = userId;
    }

    public String getMovieName() {
        return movieName;
    }

    public void setMovieName(String movieName) {
        this.movieName = movieName;
    }

    public String getTheatreName() {
        return theatreName;
    }

    public void setTheatreName(String theatreName) {
        this.theatreName = theatreName;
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
