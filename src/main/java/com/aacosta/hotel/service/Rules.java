package com.aacosta.hotel.service;

import com.aacosta.hotel.model.Guest;
import com.aacosta.hotel.model.Room;
import java.time.LocalDate;
import java.util.List;

/** Validation that needs no database. */
final class Rules {

    private Rules() { }

    static void check(boolean valid, String message, Object... args) {
        if (!valid) {
            throw new ValidationException(message, args);
        }
    }

    static void email(String email) {
        check(email != null && email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"), "Enter a valid email address.");
    }

    static void password(String password) {
        check(password != null && password.length() >= 8, "The password needs at least 8 characters.");
        check(password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72, "The password is too long.");
    }

    static void guest(Guest guest, LocalDate today) {
        check(!guest.name().isBlank() && !guest.address().isBlank(), "Name and address are required.");
        check(guest.phone().matches("\\d{10}"), "The phone number must have 10 digits.");
        check(guest.birthDate() != null && guest.birthDate().isBefore(today), "The birth date must be in the past.");
    }

    static void capacity(List<Room> rooms, int people) {
        check(people > 0, "Enter how many people are staying.");
        int capacity = rooms.stream().mapToInt(r -> r.type().capacity()).sum();
        check(capacity >= people, "The selected rooms hold %d people, but %d are staying.", capacity, people);
    }
}
