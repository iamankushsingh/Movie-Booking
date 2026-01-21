export interface Movie {
  id: number;
  movieName: string;
  theatreName: string;
  totalTickets: number;
  ticketStatus: string;
  bookedTickets: number;
}

export interface BookTicketRequest {
  movieName: string;
  theatreName: string;
  numberOfTickets: number;
  seatNumbers: string;
  userId?: number;
}

export interface Ticket {
  id: number;
  movie: Movie;
  numberOfTickets: number;
  seatNumbers: string;
  userId?: number;
}
