package ua.kma.repository;

import ua.kma.model.BookingRequest;

public interface BookingRepository {

    Long save(BookingRequest request);
}