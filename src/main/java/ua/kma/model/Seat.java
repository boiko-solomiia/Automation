package ua.kma.model;

import java.math.BigDecimal;

public record Seat(String number, String sector, BigDecimal price, boolean available) {

}