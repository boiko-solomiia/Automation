package ua.kma.model;

import java.math.BigDecimal;
import java.util.List;

public record BookingRequest(Long eventId, List<String> seatNumbers, String customerEmail, String cardToken,
                             BigDecimal totalAmount) {

}