package com.aacosta.hotel.model;

/** A room in use for some nights. The label is the guest's name or the reason for maintenance. */
public record Occupancy(int roomId, Stay dates, String label, State state) {
    public enum State { RESERVED, OCCUPIED, MAINTENANCE }
}
