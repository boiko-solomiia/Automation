package ua.kma.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.assertj.core.api.SoftAssertions;
import ua.kma.integration.EmailNotifier;
import ua.kma.integration.PaymentGateway;
import ua.kma.model.BookingRequest;
import ua.kma.model.BookingResult;
import ua.kma.model.BookingStatus;
import ua.kma.repository.BookingRepository;
import ua.kma.repository.SeatRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private PaymentGateway paymentGateway;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private EmailNotifier emailNotifier;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void shouldCreateBookingAndNotifyCustomer_whenSeatsAreAvailableAndPaymentIsSuccessful() {
        BookingRequest request = new BookingRequest(1L, List.of("A1", "A2"), "student@example.com",
                "card-token-123", new BigDecimal("500.00"));

        when(seatRepository.areSeatsAvailable(request.eventId(), request.seatNumbers())).thenReturn(true);
        when(paymentGateway.processPayment(request.totalAmount(), request.cardToken())).thenReturn(true);
        when(bookingRepository.save(request)).thenReturn(100L);

        BookingResult result = bookingService.createBooking(request);

        assertEquals(BookingStatus.CONFIRMED, result.status());
        assertEquals("Booking confirmed successfully", result.message());
        assertEquals(100L, result.bookingId());
        assertEquals(request.totalAmount(), result.totalAmount());

        verify(seatRepository, times(1)).reserveSeats(request.eventId(), request.seatNumbers());
        verify(emailNotifier).sendBookingConfirmation(request.customerEmail(), 100L);


    }

    @Test
    void shouldReturnSeatsUnavailable_whenAtLeastOneSeatIsNotAvailable() {
        BookingRequest request = new BookingRequest(1L, List.of("A1", "A2"), "student@example.com",
                "card-token-123", new BigDecimal("500.00"));

        when(seatRepository.areSeatsAvailable(request.eventId(), request.seatNumbers())).thenReturn(false);

        BookingResult result = bookingService.createBooking(request);

        assertEquals(BookingStatus.SEATS_UNAVAILABLE, result.status());
        assertEquals("Selected seats are unavailable", result.message());
        assertNull(result.bookingId());
        assertEquals(BigDecimal.ZERO, result.totalAmount());

        verify(paymentGateway, never()).processPayment(request.totalAmount(), request.cardToken());
        verify(bookingRepository, never()).save(request);
        verify(seatRepository, never()).reserveSeats(request.eventId(), request.seatNumbers());
        verify(emailNotifier, never()).sendBookingConfirmation(request.customerEmail(), null);
    }

    @Test
    void shouldReturnPaymentFailed_whenSeatsAreAvailableButPaymentIsRejected() {
        BookingRequest request = new BookingRequest(1L, List.of("A1", "A2"), "student@example.com",
                "card-token-123", new BigDecimal("500.00"));

        when(seatRepository.areSeatsAvailable(request.eventId(), request.seatNumbers())).thenReturn(true);
        when(paymentGateway.processPayment(request.totalAmount(), request.cardToken())).thenReturn(false);

        BookingResult result = bookingService.createBooking(request);

        assertEquals(BookingStatus.PAYMENT_FAILED, result.status());
        assertEquals("Payment was not successful", result.message());
        assertNull(result.bookingId());
        assertEquals(BigDecimal.ZERO, result.totalAmount());

        verify(paymentGateway).processPayment(request.totalAmount(), request.cardToken());
        verify(bookingRepository, never()).save(request);
        verify(seatRepository, never()).reserveSeats(request.eventId(), request.seatNumbers());
        verify(emailNotifier, never()).sendBookingConfirmation(anyString(), anyLong());
    }

    @Test
    void shouldReturnCorrectBookingResult_whenBookingIsSuccessful() {
        BookingRequest request = new BookingRequest(2L, List.of("B1", "B2", "B3"),
                "anna@example.com", "card-token-456", new BigDecimal("750.00"));

        when(seatRepository.areSeatsAvailable(request.eventId(), request.seatNumbers())).thenReturn(true);

        when(paymentGateway.processPayment(request.totalAmount(), request.cardToken())).thenReturn(true);

        when(bookingRepository.save(request)).thenReturn(200L);

        BookingResult result = bookingService.createBooking(request);

        SoftAssertions softly = new SoftAssertions();

        softly.assertThat(result.status()).isEqualTo(BookingStatus.CONFIRMED);
        softly.assertThat(result.message()).isEqualTo("Booking confirmed successfully");
        softly.assertThat(result.bookingId()).isEqualTo(200L);
        softly.assertThat(result.totalAmount()).isEqualByComparingTo(new BigDecimal("750.00"));

        softly.assertAll();
    }
}