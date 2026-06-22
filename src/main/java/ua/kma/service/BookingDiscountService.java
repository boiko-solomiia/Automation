package ua.kma.service;

public class BookingDiscountService {

    public int calculateDiscountPercent(int ticketsCount, boolean student) {
        if (ticketsCount <= 0) {
            return -1;
        } else if (ticketsCount >= 5 && student) {
            return 20;
        } else if (ticketsCount >= 5) {
            return 10;
        } else if (student) {
            return 5;
        } else {
            return 0;
        }
    }
}