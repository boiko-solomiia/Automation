package ua.kma.integration;

import java.math.BigDecimal;

public interface PaymentGateway {

    boolean processPayment(BigDecimal amount, String cardToken);
}