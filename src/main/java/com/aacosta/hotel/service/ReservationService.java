package com.aacosta.hotel.service;

import com.aacosta.hotel.db.Database;
import com.aacosta.hotel.model.Guest;
import com.aacosta.hotel.model.Reservation;
import com.aacosta.hotel.model.ReservationStatus;
import com.aacosta.hotel.model.Room;
import com.aacosta.hotel.model.Stay;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public final class ReservationService {

    private static final String SELECT = """
            SELECT b.*, g.name AS guest, GROUP_CONCAT(r.number ORDER BY r.number SEPARATOR ', ') AS rooms
            FROM reservations b
            JOIN guests g ON g.id = b.guest_id
            JOIN reservation_rooms rr ON rr.reservation_id = b.id
            JOIN rooms r ON r.id = rr.room_id
            """;
    private static final String GROUP = " GROUP BY b.id, g.name ORDER BY b.check_in DESC, b.id DESC";

    private final Database db;

    public ReservationService(Database db) {
        this.db = db;
    }

    /** Availability is checked again after locking the rooms, because the list on screen may be out of date. */
    public int book(Guest guest, Stay stay, int people, Set<Integer> roomIds) throws SQLException {
        Rules.check(!stay.checkIn().isBefore(LocalDate.now()), "Check-in cannot be in the past.");
        Rules.check(!roomIds.isEmpty(), "Select at least one room.");
        return db.transaction(c -> {
            RoomService.lock(c, new TreeSet<>(roomIds));
            List<Room> rooms = RoomService.available(c, stay).stream().filter(r -> roomIds.contains(r.id())).toList();
            Rules.check(rooms.size() == roomIds.size(), "One of those rooms was just taken. Search again.");
            Rules.capacity(rooms, people);
            int id = Database.insert(c, "INSERT INTO reservations (guest_id, check_in, check_out, people, total) VALUES (?, ?, ?, ?, ?)",
                    guest.id(), stay.checkIn(), stay.checkOut(), people, stay.priceFor(rooms));
            for (Room room : rooms) {
                Database.update(c, "INSERT INTO reservation_rooms (reservation_id, room_id) VALUES (?, ?)", id, room.id());
            }
            return id;
        });
    }

    public List<Reservation> all() throws SQLException {
        return db.query(SELECT + GROUP, ReservationService::reservation);
    }

    public List<Reservation> forGuest(Guest guest) throws SQLException {
        return db.query(SELECT + "WHERE b.guest_id = ?" + GROUP, ReservationService::reservation, guest.id());
    }

    public List<Reservation> arrivalsToday() throws SQLException {
        return db.query(SELECT + "WHERE b.check_in = ? AND b.status <> 'CANCELLED'" + GROUP,
                ReservationService::reservation, LocalDate.now());
    }

    public void checkIn(Reservation reservation) throws SQLException {
        int changed = db.update("UPDATE reservations SET status = 'CHECKED_IN' WHERE id = ? AND status = 'PENDING' AND check_in = ?",
                reservation.id(), LocalDate.now());
        Rules.check(changed == 1, "Only pending reservations that start today can be checked in.");
    }

    public void cancel(Reservation reservation) throws SQLException {
        int changed = db.update("UPDATE reservations SET status = 'CANCELLED' WHERE id = ? AND status = 'PENDING'", reservation.id());
        Rules.check(changed == 1, "Only pending reservations can be cancelled.");
    }

    private static Reservation reservation(ResultSet row) throws SQLException {
        return new Reservation(row.getInt("id"), row.getString("guest"), row.getString("rooms"),
                new Stay(row.getObject("check_in", LocalDate.class), row.getObject("check_out", LocalDate.class)),
                row.getInt("people"), row.getBigDecimal("total"), ReservationStatus.valueOf(row.getString("status")));
    }
}
