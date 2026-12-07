package com.aacosta.hotel.model;

import java.math.BigDecimal;

public record Reservation(int id, String guestName, String rooms, Stay stay, int people,
                          BigDecimal total, ReservationStatus status) { }
