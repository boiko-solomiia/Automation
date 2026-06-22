package ua.kma.integration;

public interface EmailNotifier {

    void sendBookingConfirmation(String customerEmail, Long bookingId);
}