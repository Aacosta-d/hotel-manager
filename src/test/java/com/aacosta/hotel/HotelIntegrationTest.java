package com.aacosta.hotel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aacosta.hotel.db.Database;
import com.aacosta.hotel.model.Gender;
import com.aacosta.hotel.model.Guest;
import com.aacosta.hotel.model.Occupancy;
import com.aacosta.hotel.model.Reservation;
import com.aacosta.hotel.model.Role;
import com.aacosta.hotel.model.Room;
import com.aacosta.hotel.model.RoomType;
import com.aacosta.hotel.model.Stay;
import com.aacosta.hotel.model.User;
import com.aacosta.hotel.service.AccountService;
import com.aacosta.hotel.service.GuestService;
import com.aacosta.hotel.service.ReservationService;
import com.aacosta.hotel.service.RoomService;
import com.aacosta.hotel.service.ValidationException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/** Runs against a real MySQL. Each test creates its own room and guest, so order does not matter. */
@EnabledIfEnvironmentVariable(named = "HOTEL_IT", matches = "true")
class HotelIntegrationTest {

    private final Database db = Database.fromEnvironment();
    private final AccountService accounts = new AccountService(db);
    private final GuestService guests = new GuestService(db);
    private final RoomService rooms = new RoomService(db);
    private final ReservationService reservations = new ReservationService(db);
    private final LocalDate today = LocalDate.now();

    private String tag;
    private Room room;
    private Guest guest;

    @BeforeEach
    void createRoomAndGuest() throws SQLException {
        tag = UUID.randomUUID().toString().substring(0, 8);
        rooms.saveType(new RoomType(0, tag, 2, new BigDecimal("100.00"), ""));
        RoomType type = rooms.types().stream().filter(t -> t.name().equals(tag)).findFirst().orElseThrow();
        rooms.saveRoom(0, tag, type);
        room = rooms.all().stream().filter(r -> r.number().equals(tag)).findFirst().orElseThrow();
        guests.save(person(tag));
        guest = guests.search(tag).get(0);
    }

    private static Guest person(String name) {
        return new Guest(0, name, "5550100199", "1 Test Street", Gender.OTHER, LocalDate.of(1990, 1, 1));
    }

    private Stay days(int from, int to) {
        return new Stay(today.plusDays(from), today.plusDays(to));
    }

    private boolean free(Stay stay) throws SQLException {
        return rooms.available(stay).contains(room);
    }

    private Occupancy.State stateToday() throws SQLException {
        return rooms.occupancy(days(0, 1)).stream().filter(o -> o.roomId() == room.id()).findFirst().orElseThrow().state();
    }

    @Test
    void bookedRoomIsFreeAgainOnCheckOutDay() throws SQLException {
        reservations.book(guest, days(10, 12), 2, Set.of(room.id()));
        assertFalse(free(days(11, 13)));
        assertTrue(free(days(12, 14)));
        assertTrue(free(days(8, 10)));
        assertEquals(new BigDecimal("200.00"), reservations.forGuest(guest).get(0).total());
    }

    @Test
    void onlyOneOfEightSimultaneousBookingsWins() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        int won = 0;
        try (var pool = Executors.newFixedThreadPool(8)) {
            List<Future<Integer>> attempts = new ArrayList<>();
            for (int i = 0; i < 8; i++) {
                attempts.add(pool.submit(() -> {
                    start.await();
                    return reservations.book(guest, days(1, 3), 1, Set.of(room.id()));
                }));
            }
            start.countDown();
            for (Future<Integer> attempt : attempts) {
                try {
                    attempt.get();
                    won++;
                } catch (ExecutionException e) {
                    assertEquals(ValidationException.class, e.getCause().getClass());
                }
            }
        }
        assertEquals(1, won);
        assertEquals(1, reservations.forGuest(guest).size());
    }

    @Test
    void rejectsTooManyPeopleAndPastDates() {
        assertThrows(ValidationException.class, () -> reservations.book(guest, days(1, 2), 3, Set.of(room.id())));
        assertThrows(ValidationException.class, () -> reservations.book(guest, days(-1, 2), 1, Set.of(room.id())));
    }

    @Test
    void checkInOnlyWorksOnArrivalDay() throws SQLException {
        reservations.book(guest, days(0, 1), 1, Set.of(room.id()));
        reservations.book(guest, days(5, 6), 1, Set.of(room.id()));
        List<Reservation> list = reservations.forGuest(guest);
        assertEquals(Occupancy.State.RESERVED, stateToday());
        assertThrows(ValidationException.class, () -> reservations.checkIn(list.get(0)));
        reservations.checkIn(list.get(1));
        assertEquals(Occupancy.State.OCCUPIED, stateToday());
        assertThrows(ValidationException.class, () -> reservations.cancel(list.get(1)));
    }

    @Test
    void cancellingFreesTheRoom() throws SQLException {
        reservations.book(guest, days(1, 3), 1, Set.of(room.id()));
        reservations.cancel(reservations.forGuest(guest).get(0));
        assertTrue(free(days(1, 3)));
    }

    @Test
    void maintenanceBlocksBookingsAndRespectsExistingOnes() throws SQLException {
        rooms.scheduleMaintenance(room, days(0, 2), "Paint");
        assertEquals(Occupancy.State.MAINTENANCE, stateToday());
        assertThrows(ValidationException.class, () -> reservations.book(guest, days(1, 3), 1, Set.of(room.id())));
        reservations.book(guest, days(2, 4), 1, Set.of(room.id()));
        assertThrows(ValidationException.class, () -> rooms.scheduleMaintenance(room, days(3, 5), "Paint"));
    }

    @Test
    void accountsUseHashedPasswordsAndCanBeDeactivated() throws SQLException {
        String email = tag + "@hotel.test";
        accounts.register(email, "long-enough", person("New " + tag));
        User user = accounts.logIn(email, "long-enough");
        assertEquals(Role.GUEST, user.role());
        assertEquals("New " + tag, guests.forUser(user).name());
        assertTrue(db.query("SELECT password_hash FROM users WHERE id = ?", r -> r.getString(1), user.id()).get(0).startsWith("$2a$"));
        assertThrows(ValidationException.class, () -> accounts.logIn(email, "wrong-password"));
        User admin = accounts.logIn("admin@hotel.test", "demo1234");
        assertThrows(ValidationException.class, () -> accounts.setActive(admin, false, admin));
        accounts.setActive(user, false, admin);
        assertThrows(ValidationException.class, () -> accounts.logIn(email, "long-enough"));
    }

    @Test
    void failedSignUpLeavesNoAccountBehind() throws SQLException {
        String email = tag + "@hotel.test";
        assertThrows(SQLException.class, () -> accounts.register(email, "long-enough", person("x".repeat(200))));
        assertTrue(accounts.all().stream().noneMatch(u -> u.email().equals(email)));
    }
}
