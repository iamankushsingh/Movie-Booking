package com.moviebooking.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

@Entity
@Table(name = "movies")
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Movie name is mandatory")
    @Column(name = "movie_name", nullable = false)
    private String movieName;

    @NotBlank(message = "Theatre name is mandatory")
    @Column(name = "theatre_name", nullable = false)
    private String theatreName;

    @NotNull(message = "Total tickets is mandatory")
    @Positive(message = "Total tickets must be positive")
    @Column(name = "total_tickets", nullable = false)
    private Integer totalTickets;

    @Column(name = "ticket_status")
    private String ticketStatus = "BOOK ASAP";

    @Column(name = "booked_tickets")
    private Integer bookedTickets = 0;

    @JsonIgnore
    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Ticket> tickets;

    public Movie() {
    }

    public Movie(Long id, String movieName, String theatreName, Integer totalTickets, String ticketStatus, Integer bookedTickets) {
        this.id = id;
        this.movieName = movieName;
        this.theatreName = theatreName;
        this.totalTickets = totalTickets;
        this.ticketStatus = ticketStatus;
        this.bookedTickets = bookedTickets;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Integer getTotalTickets() {
        return totalTickets;
    }

    public void setTotalTickets(Integer totalTickets) {
        this.totalTickets = totalTickets;
    }

    public String getTicketStatus() {
        return ticketStatus;
    }

    public void setTicketStatus(String ticketStatus) {
        this.ticketStatus = ticketStatus;
    }

    public Integer getBookedTickets() {
        return bookedTickets;
    }

    public void setBookedTickets(Integer bookedTickets) {
        this.bookedTickets = bookedTickets;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    public void setTickets(List<Ticket> tickets) {
        this.tickets = tickets;
    }
}
