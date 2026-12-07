package com.aacosta.hotel.model;

import com.aacosta.hotel.service.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** A range of nights. The check-out day is not included, so another guest can arrive that day. */
public record Stay(LocalDate checkIn, LocalDate checkOut) {

    public Stay {
        if (checkIn == null || checkOut == null) {
            throw new ValidationException("Choose both dates.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new ValidationException("The end date must be after the start date.");
        }
    }

    public long nights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public BigDecimal priceFor(List<Room> rooms) {
        BigDecimal perNight = rooms.stream().map(r -> r.type().nightlyRate()).reduce(BigDecimal.ZERO, BigDecimal::add);
        return perNight.multiply(BigDecimal.valueOf(nights()));
    }
}
