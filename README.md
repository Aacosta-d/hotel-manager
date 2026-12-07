# Hotel Manager

**English** · [Español](README.es.md)

[![CI](https://github.com/Aacosta-d/Gestor-de-habitaciones/actions/workflows/ci.yml/badge.svg)](https://github.com/Aacosta-d/Gestor-de-habitaciones/actions/workflows/ci.yml)

Desktop app to run a small hotel: rooms, guests, reservations and arrivals. Built with **Java 21, Swing, JDBC and MySQL**, with an interface in English and Spanish.

![Front desk with two weeks of occupancy](docs/desk-occupancy-en.png)

## What it does

| Role | Can do |
|---|---|
| **Guest** | Sign up, search free rooms by date, book one or several, cancel pending reservations |
| **Receptionist** | See two weeks of occupancy at a glance, check in today's arrivals, manage guests and book for them |
| **Admin** | All of the above, plus rooms, room types, maintenance and staff accounts |

## Screenshots

### Guest

| Book a stay | My reservations |
|---|---|
| ![Book a stay](docs/guest-booking-en.png) | ![My reservations](docs/guest-reservations-en.png) |

### Receptionist

| Two weeks of occupancy | Guests |
|---|---|
| ![Two weeks of occupancy](docs/desk-occupancy-en.png) | ![Guests](docs/desk-guests-en.png) |

### Administrator

| Reservations | Rooms |
|---|---|
| ![Reservations](docs/admin-reservations-en.png) | ![Rooms](docs/admin-rooms-en.png) |

| Room types | Maintenance |
|---|---|
| ![Room types](docs/admin-room-types-en.png) | ![Maintenance](docs/admin-maintenance-en.png) |

| Accounts | Login (all roles) |
|---|---|
| ![Accounts](docs/admin-accounts-en.png) | ![Login (all roles)](docs/login-en.png) |

## Run it

You need Java 21, Maven and Docker.

```bash
docker compose up -d --wait
mvn compile exec:java
```

Demo accounts, all with the password `demo1234`: `admin@hotel.test`, `desk@hotel.test` and `guest@hotel.test`.

To use another database, load `db/01-schema.sql` and set `HOTEL_DB_URL`, `HOTEL_DB_USER` and `HOTEL_DB_PASSWORD`.

## Worth a look

- **A room cannot be booked twice.** [`ReservationService.book`](src/main/java/com/aacosta/hotel/service/ReservationService.java) locks the rooms and checks availability again inside one transaction. A test fires 8 bookings at the same room and exactly one wins; without the lock, 6 got it in one run.
- **Availability is calculated, not stored.** It comes from reservations and maintenance, so there is no second copy to keep in sync. The check-out day is free for the next guest.
- **Passwords are stored as BCrypt hashes**, and every query is parameterized.
- **The window does not freeze.** Database work runs in the background with `SwingWorker`.

```
ui       Swing screens, no SQL
service  business rules and queries
model    immutable records
db       connections and transactions
```

## Tests

```bash
HOTEL_IT=true mvn verify
```

12 tests cover prices, dates, translations, and the booking, check-in, maintenance and account flows against a real MySQL. Without `HOTEL_IT`, the database tests are skipped. They add their own records, so run `docker compose down -v` to get clean demo data back.

## Limits

The app connects straight to MySQL, so roles are enforced by the interface and not by the database. It suits a trusted local network; opening it to the internet would need an API in between.

## History

First version in 2025. In December 2026 it was restructured into layers, with a new interface, a versioned schema, tests and a Spanish translation.

The interface uses [Source Sans](src/main/resources/fonts/OFL.txt) (SIL Open Font License).
