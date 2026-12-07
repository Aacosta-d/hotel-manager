package com.aacosta.hotel.model;

/** What happens with a room on a given night: Available, Reserved, Occupied or Maintenance. */
public record RoomDay(Room room, String state) { }
