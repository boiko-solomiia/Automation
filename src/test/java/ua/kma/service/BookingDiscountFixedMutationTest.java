package ua.kma.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BookingDiscountFixedMutationTest {

    private final BookingDiscountService discountService =
            new BookingDiscountService();

    @Test
    void shouldReturnInvalidResult_whenTicketsCountIsZeroEvenForStudent() {
        int discount = discountService.calculateDiscountPercent(0, true);

        assertThat(discount).isEqualTo(-1);
    }

    @Test
    void shouldApplyTwentyPercentDiscount_whenExactlyFiveStudentTicketsAreBooked() {
        int discount = discountService.calculateDiscountPercent(5, true);

        assertThat(discount).isEqualTo(20);
    }

    @Test
    void shouldApplyTenPercentDiscount_whenExactlyFiveNonStudentTicketsAreBooked() {
        int discount = discountService.calculateDiscountPercent(5, false);

        assertThat(discount).isEqualTo(10);
    }

    @Test
    void shouldApplyFivePercentDiscount_whenStudentBooksLessThanFiveTickets() {
        int discount = discountService.calculateDiscountPercent(1, true);

        assertThat(discount).isEqualTo(5);
    }

    @Test
    void shouldApplyNoDiscount_whenNonStudentBooksLessThanFiveTickets() {
        int discount = discountService.calculateDiscountPercent(1, false);

        assertThat(discount).isEqualTo(0);
    }
}