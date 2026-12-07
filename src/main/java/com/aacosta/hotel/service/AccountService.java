package com.aacosta.hotel.service;

import com.aacosta.hotel.db.Database;
import com.aacosta.hotel.model.Guest;
import com.aacosta.hotel.model.Role;
import com.aacosta.hotel.model.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

/** Login, sign-up and account administration. Passwords are only stored as BCrypt hashes. */
public final class AccountService {

    private record Login(User user, String hash) { }

    private final Database db;

    public AccountService(Database db) {
        this.db = db;
    }

    public User logIn(String email, String password) throws SQLException {
        List<Login> found = db.query("SELECT * FROM users WHERE email = ?",
                row -> new Login(user(row), row.getString("password_hash")), email.trim());
        // Same message for both cases, so the form does not reveal which emails exist.
        Rules.check(!found.isEmpty() && BCrypt.checkpw(password, found.get(0).hash()), "Wrong email or password.");
        User user = found.get(0).user();
        Rules.check(user.active(), "This account is inactive. Contact the administrator.");
        return user;
    }

    public void register(String email, String password, Guest guest) throws SQLException {
        Rules.email(email.trim());
        Rules.password(password);
        Rules.guest(guest, LocalDate.now());
        db.transaction(c -> {
            int userId = Database.insert(c, "INSERT INTO users (email, password_hash, role) VALUES (?, ?, 'GUEST')",
                    email.trim(), hash(password));
            return GuestService.insert(c, guest, userId);
        });
    }

    public List<User> all() throws SQLException {
        return db.query("SELECT * FROM users ORDER BY email", AccountService::user);
    }

    /** Guests create their own account, because it needs their personal details. */
    public void createStaff(String email, String password, Role role) throws SQLException {
        Rules.email(email.trim());
        Rules.password(password);
        Rules.check(role != Role.GUEST, "Guests sign up from the login screen.");
        db.update("INSERT INTO users (email, password_hash, role) VALUES (?, ?, ?)", email.trim(), hash(password), role);
    }

    public void setActive(User user, boolean active, User admin) throws SQLException {
        Rules.check(user.id() != admin.id(), "You cannot deactivate your own account.");
        db.update("UPDATE users SET active = ? WHERE id = ?", active, user.id());
    }

    public void resetPassword(User user, String password) throws SQLException {
        Rules.password(password);
        db.update("UPDATE users SET password_hash = ? WHERE id = ?", hash(password), user.id());
    }

    private static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    private static User user(ResultSet row) throws SQLException {
        return new User(row.getInt("id"), row.getString("email"), Role.valueOf(row.getString("role")), row.getBoolean("active"));
    }
}
