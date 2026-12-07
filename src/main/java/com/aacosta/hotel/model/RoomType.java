package com.aacosta.hotel.model;

import java.math.BigDecimal;

public record RoomType(int id, String name, int capacity, BigDecimal nightlyRate, String description) {
    @Override
    public String toString() {
        return name;
    }
}
