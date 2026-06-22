package ua.kma.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BookingDiscountWeakMutationTest {

    private final BookingDiscountService discountService =
            new BookingDiscountService();

    @Test
    void shouldApplyTenPercentDiscount_whenMoreThanFiveTicketsAreBooked() {
        int discount = discountService.calculateDiscountPercent(6, false);

        assertThat(discount).isEqualTo(10);
    }
}