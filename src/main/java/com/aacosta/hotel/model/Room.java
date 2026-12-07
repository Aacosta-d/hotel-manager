package com.aacosta.hotel.model;

public record Room(int id, String number, RoomType type) {
    @Override
    public String toString() {
        return number + " · " + type.name();
    }
}
