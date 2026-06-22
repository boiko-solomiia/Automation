package ua.kma.model;

import java.math.BigDecimal;

public record BookingResult(BookingStatus status, String message, Long bookingId, BigDecimal totalAmount) {

}