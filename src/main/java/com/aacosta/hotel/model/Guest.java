package com.aacosta.hotel.model;

import java.time.LocalDate;

/** A person who stays at the hotel. An id of 0 means "not saved yet". */
public record Guest(int id, String name, String phone, String address, Gender gender, LocalDate birthDate) { }
