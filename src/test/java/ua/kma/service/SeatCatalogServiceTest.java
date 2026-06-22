package ua.kma.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.kma.model.Seat;
import ua.kma.repository.SeatRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SeatCatalogServiceTest {

    @Mock
    private SeatRepository seatRepository;

    @InjectMocks
    private SeatCatalogService seatCatalogService;

    @Test
    void shouldReturnSeatsInExpectedOrder() {
        List<Seat> availableSeats = List.of(
                new Seat("A1", "VIP", new BigDecimal("450.00"), true),
                new Seat("A2", "VIP", new BigDecimal("450.00"), true),
                new Seat("B1", "STANDARD", new BigDecimal("300.00"), true)
        );

        when(seatRepository.findAvailableSeats(1L)).thenReturn(availableSeats);

        List<Seat> result = seatCatalogService.getAvailableSeats(1L);

        assertThat(result).hasSize(3).extracting(Seat::number).containsExactly("A1", "A2", "B1");
    }

    @Test
    void shouldContainAllExpectedSeats_regardlessOfOrder() {
        List<Seat> availableSeats = List.of(
                new Seat("B1", "STANDARD", new BigDecimal("300.00"), true),
                new Seat("A1", "VIP", new BigDecimal("450.00"), true),
                new Seat("A2", "VIP", new BigDecimal("450.00"), true)
        );

        when(seatRepository.findAvailableSeats(1L)).thenReturn(availableSeats);

        List<Seat> result = seatCatalogService.getAvailableSeats(1L);

        assertThat(result).extracting(Seat::number).containsExactlyInAnyOrder("A1", "A2", "B1");
    }

    @Test
    void shouldReturnOnlyRequestedSectorSeats() {
        List<Seat> availableSeats = List.of(
                new Seat("A1", "VIP", new BigDecimal("450.00"), true),
                new Seat("A2", "VIP", new BigDecimal("450.00"), true),
                new Seat("B1", "STANDARD", new BigDecimal("300.00"), true),
                new Seat("B2", "STANDARD", new BigDecimal("300.00"), true)
        );

        when(seatRepository.findAvailableSeats(1L)).thenReturn(availableSeats);

        List<Seat> result = seatCatalogService.getAvailableSeatsBySector(1L, "vip");

        assertThat(result).hasSize(2).extracting(Seat::number, Seat::sector)
                .containsExactly(tuple("A1", "VIP"), tuple("A2", "VIP"));
    }
}