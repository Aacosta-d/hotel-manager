package com.aacosta.hotel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aacosta.hotel.model.Room;
import com.aacosta.hotel.model.RoomType;
import com.aacosta.hotel.model.Stay;
import com.aacosta.hotel.service.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class StayTest {

    private static final LocalDate DAY = LocalDate.of(2027, 2, 27);

    @Test
    void countsNightsAcrossMonths() {
        assertEquals(3, new Stay(DAY, LocalDate.of(2027, 3, 2)).nights());
    }

    @Test
    void chargesEveryRoomForEveryNight() {
        Room standard = new Room(1, "101", new RoomType(1, "Standard", 2, new BigDecimal("850.50"), ""));
        Room suite = new Room(2, "301", new RoomType(2, "Suite", 4, new BigDecimal("2400.00"), ""));
        assertEquals(new BigDecimal("6501.00"), new Stay(DAY, DAY.plusDays(2)).priceFor(List.of(standard, suite)));
    }

    @Test
    void rejectsStaysWithoutNights() {
        assertThrows(ValidationException.class, () -> new Stay(DAY, DAY));
        assertThrows(ValidationException.class, () -> new Stay(DAY, null));
    }
}
