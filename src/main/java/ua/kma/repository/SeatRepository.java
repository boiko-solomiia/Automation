package ua.kma.repository;

import ua.kma.model.Seat;

import java.util.List;

public interface SeatRepository {

    boolean areSeatsAvailable(Long eventId, List<String> seatNumbers);

    void reserveSeats(Long eventId, List<String> seatNumbers);

    List<Seat> findAvailableSeats(Long eventId);
}