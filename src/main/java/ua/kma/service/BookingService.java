package ua.kma.service;

import ua.kma.integration.EmailNotifier;
import ua.kma.integration.PaymentGateway;
import ua.kma.model.BookingRequest;
import ua.kma.model.BookingResult;
import ua.kma.model.BookingStatus;
import ua.kma.repository.BookingRepository;
import ua.kma.repository.SeatRepository;

import java.math.BigDecimal;

public class BookingService {

    private final SeatRepository seatRepository;
    private final PaymentGateway paymentGateway;
    private final BookingRepository bookingRepository;
    private final EmailNotifier emailNotifier;

    public BookingService(SeatRepository seatRepository, PaymentGateway paymentGateway,
                          BookingRepository bookingRepository, EmailNotifier emailNotifier) {
        this.seatRepository = seatRepository;
        this.paymentGateway = paymentGateway;
        this.bookingRepository = bookingRepository;
        this.emailNotifier = emailNotifier;
    }

    public BookingResult createBooking(BookingRequest request) {
        boolean seatsAvailable = seatRepository.areSeatsAvailable(request.eventId(), request.seatNumbers());

        if (!seatsAvailable) {
            return new BookingResult(BookingStatus.SEATS_UNAVAILABLE, "Selected seats are unavailable",
                    null, BigDecimal.ZERO);
        }

        boolean paymentSuccessful = paymentGateway.processPayment(request.totalAmount(), request.cardToken());

        if (!paymentSuccessful) {
            return new BookingResult(BookingStatus.PAYMENT_FAILED, "Payment was not successful",
                    null, BigDecimal.ZERO);
        }

        Long bookingId = bookingRepository.save(request);

        seatRepository.reserveSeats(request.eventId(), request.seatNumbers());

        emailNotifier.sendBookingConfirmation(request.customerEmail(), bookingId);

        return new BookingResult(BookingStatus.CONFIRMED, "Booking confirmed successfully",
                bookingId, request.totalAmount());
    }
}