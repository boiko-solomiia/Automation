package ua.kma.service;

import ua.kma.model.Seat;
import ua.kma.repository.SeatRepository;

import java.util.List;

public class SeatCatalogService {

    private final SeatRepository seatRepository;

    public SeatCatalogService(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    public List<Seat> getAvailableSeats(Long eventId) {
        return seatRepository.findAvailableSeats(eventId);
    }

    public List<Seat> getAvailableSeatsBySector(Long eventId, String sector) {
        return seatRepository.findAvailableSeats(eventId).stream().filter(seat ->
                seat.sector().equalsIgnoreCase(sector)).toList();
    }
}