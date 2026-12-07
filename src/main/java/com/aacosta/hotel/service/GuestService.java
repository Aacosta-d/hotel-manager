package com.aacosta.hotel.service;

import com.aacosta.hotel.db.Database;
import com.aacosta.hotel.model.Gender;
import com.aacosta.hotel.model.Guest;
import com.aacosta.hotel.model.User;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public final class GuestService {

    private final Database db;

    public GuestService(Database db) {
        this.db = db;
    }

    /** Finds guests by part of their name or phone. Empty text returns everyone. */
    public List<Guest> search(String text) throws SQLException {
        return db.query("SELECT * FROM guests WHERE INSTR(name, ?) > 0 OR INSTR(phone, ?) > 0 ORDER BY name",
                GuestService::guest, text.trim(), text.trim());
    }

    public Guest forUser(User user) throws SQLException {
        return db.query("SELECT * FROM guests WHERE user_id = ?", GuestService::guest, user.id()).stream().findFirst()
                .orElseThrow(() -> new ValidationException("This account has no guest profile."));
    }

    public void save(Guest guest) throws SQLException {
        Rules.guest(guest, LocalDate.now());
        db.transaction(c -> guest.id() == 0
                ? insert(c, guest, null)
                : Database.update(c, "UPDATE guests SET name = ?, phone = ?, address = ?, gender = ?, birth_date = ? WHERE id = ?",
                        guest.name(), guest.phone(), guest.address(), guest.gender(), guest.birthDate(), guest.id()));
    }

    static int insert(Connection c, Guest guest, Integer userId) throws SQLException {
        return Database.insert(c, "INSERT INTO guests (user_id, name, phone, address, gender, birth_date) VALUES (?, ?, ?, ?, ?, ?)",
                userId, guest.name(), guest.phone(), guest.address(), guest.gender(), guest.birthDate());
    }

    private static Guest guest(ResultSet row) throws SQLException {
        return new Guest(row.getInt("id"), row.getString("name"), row.getString("phone"), row.getString("address"),
                Gender.valueOf(row.getString("gender")), row.getObject("birth_date", LocalDate.class));
    }
}
