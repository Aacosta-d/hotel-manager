package com.aacosta.hotel.service;

import com.aacosta.hotel.db.Database;
import com.aacosta.hotel.model.Maintenance;
import com.aacosta.hotel.model.Occupancy;
import com.aacosta.hotel.model.Room;
import com.aacosta.hotel.model.RoomType;
import com.aacosta.hotel.model.Stay;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/** Rooms, room types, maintenance and availability. */
public final class RoomService {

    private static final String ROOMS = """
            SELECT r.id, r.number, t.id AS type_id, t.name, t.capacity, t.nightly_rate, t.description
            FROM rooms r JOIN room_types t ON t.id = r.room_type_id
            """;

    /** Two ranges overlap when each one starts before the other ends. */
    private static final String FREE = """
            NOT EXISTS (SELECT 1 FROM reservation_rooms rr JOIN reservations b ON b.id = rr.reservation_id
                        WHERE rr.room_id = r.id AND b.status <> 'CANCELLED' AND b.check_in < ? AND b.check_out > ?)
            AND NOT EXISTS (SELECT 1 FROM room_maintenance m
                            WHERE m.room_id = r.id AND m.start_date < ? AND m.end_date > ?)
            """;

    private final Database db;

    public RoomService(Database db) {
        this.db = db;
    }

    public List<Room> all() throws SQLException {
        return db.query(ROOMS + "ORDER BY r.number", RoomService::room);
    }

    public List<Room> available(Stay stay) throws SQLException {
        return db.transaction(c -> available(c, stay));
    }

    static List<Room> available(Connection c, Stay stay) throws SQLException {
        return Database.query(c, ROOMS + "WHERE " + FREE + " ORDER BY r.number", RoomService::room,
                stay.checkOut(), stay.checkIn(), stay.checkOut(), stay.checkIn());
    }

    /**
     * Locks the rooms until the transaction ends, so two bookings of the same room wait for each other.
     * Locking in id order avoids deadlocks between bookings with several rooms.
     */
    static void lock(Connection c, Collection<Integer> roomIds) throws SQLException {
        String marks = String.join(", ", Collections.nCopies(roomIds.size(), "?"));
        Database.query(c, "SELECT id FROM rooms WHERE id IN (" + marks + ") ORDER BY id FOR UPDATE",
                row -> row.getInt("id"), roomIds.toArray());
    }

    /** Everything that occupies a room during the period: reservations and maintenance. */
    public List<Occupancy> occupancy(Stay period) throws SQLException {
        return db.query("""
                SELECT rr.room_id, b.check_in AS start_date, b.check_out AS end_date, g.name AS label,
                       IF(b.status = 'CHECKED_IN', 'OCCUPIED', 'RESERVED') AS state
                FROM reservations b
                JOIN reservation_rooms rr ON rr.reservation_id = b.id
                JOIN guests g ON g.id = b.guest_id
                WHERE b.status <> 'CANCELLED' AND b.check_in < ? AND b.check_out >= ?
                UNION ALL
                SELECT room_id, start_date, end_date, reason, 'MAINTENANCE'
                FROM room_maintenance WHERE start_date < ? AND end_date >= ?
                """, row -> new Occupancy(row.getInt("room_id"),
                new Stay(row.getObject("start_date", LocalDate.class), row.getObject("end_date", LocalDate.class)),
                row.getString("label"), Occupancy.State.valueOf(row.getString("state"))),
                period.checkOut(), period.checkIn(), period.checkOut(), period.checkIn());
    }

    public void saveRoom(int id, String number, RoomType type) throws SQLException {
        Rules.check(!number.isBlank() && type != null, "Room number and type are required.");
        if (id == 0) {
            db.update("INSERT INTO rooms (number, room_type_id) VALUES (?, ?)", number.trim(), type.id());
        } else {
            db.update("UPDATE rooms SET number = ?, room_type_id = ? WHERE id = ?", number.trim(), type.id(), id);
        }
    }

    public List<RoomType> types() throws SQLException {
        return db.query("SELECT * FROM room_types ORDER BY nightly_rate", row -> type(row, "id"));
    }

    public void saveType(RoomType type) throws SQLException {
        Rules.check(!type.name().isBlank(), "The name is required.");
        Rules.check(type.capacity() > 0 && type.nightlyRate().signum() > 0, "Capacity and rate must be greater than zero.");
        if (type.id() == 0) {
            db.update("INSERT INTO room_types (name, capacity, nightly_rate, description) VALUES (?, ?, ?, ?)",
                    type.name(), type.capacity(), type.nightlyRate(), type.description());
        } else {
            db.update("UPDATE room_types SET name = ?, capacity = ?, nightly_rate = ?, description = ? WHERE id = ?",
                    type.name(), type.capacity(), type.nightlyRate(), type.description(), type.id());
        }
    }

    public List<Maintenance> maintenance() throws SQLException {
        return db.query("""
                SELECT m.*, r.number FROM room_maintenance m JOIN rooms r ON r.id = m.room_id
                WHERE m.end_date > ? ORDER BY m.start_date, r.number
                """, row -> new Maintenance(row.getInt("id"), row.getString("number"),
                new Stay(row.getObject("start_date", LocalDate.class), row.getObject("end_date", LocalDate.class)),
                row.getString("reason")), LocalDate.now());
    }

    public void scheduleMaintenance(Room room, Stay dates, String reason) throws SQLException {
        Rules.check(room != null && !reason.isBlank(), "Room and reason are required.");
        db.transaction(c -> {
            lock(c, List.of(room.id()));
            Rules.check(available(c, dates).stream().anyMatch(r -> r.id() == room.id()),
                    "Room %s is already booked or under maintenance on those dates.", room.number());
            return Database.update(c, "INSERT INTO room_maintenance (room_id, start_date, end_date, reason) VALUES (?, ?, ?, ?)",
                    room.id(), dates.checkIn(), dates.checkOut(), reason.trim());
        });
    }

    public void removeMaintenance(Maintenance item) throws SQLException {
        db.update("DELETE FROM room_maintenance WHERE id = ?", item.id());
    }

    private static Room room(ResultSet row) throws SQLException {
        return new Room(row.getInt("id"), row.getString("number"), type(row, "type_id"));
    }

    private static RoomType type(ResultSet row, String idColumn) throws SQLException {
        return new RoomType(row.getInt(idColumn), row.getString("name"), row.getInt("capacity"),
                row.getBigDecimal("nightly_rate"), row.getString("description"));
    }
}
