SET NAMES utf8mb4;

CREATE TABLE users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    email         VARCHAR(120) NOT NULL UNIQUE,
    password_hash CHAR(60)     NOT NULL,
    role          ENUM('GUEST', 'RECEPTIONIST', 'ADMIN') NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE
);

-- user_id is null for guests registered at the front desk, who have no login.
CREATE TABLE guests (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT NULL UNIQUE,
    name       VARCHAR(120) NOT NULL,
    phone      CHAR(10)     NOT NULL,
    address    VARCHAR(200) NOT NULL,
    gender     ENUM('FEMALE', 'MALE', 'OTHER') NOT NULL,
    birth_date DATE         NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE room_types (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(60)    NOT NULL UNIQUE,
    capacity     INT            NOT NULL CHECK (capacity > 0),
    nightly_rate DECIMAL(10, 2) NOT NULL CHECK (nightly_rate > 0),
    description  VARCHAR(255)   NOT NULL DEFAULT ''
);

CREATE TABLE rooms (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    number       VARCHAR(10) NOT NULL UNIQUE,
    room_type_id INT         NOT NULL,
    FOREIGN KEY (room_type_id) REFERENCES room_types (id)
);

-- Date ranges are half-open: the check_out / end_date day is free again.
CREATE TABLE reservations (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    guest_id   INT            NOT NULL,
    check_in   DATE           NOT NULL,
    check_out  DATE           NOT NULL,
    people     INT            NOT NULL CHECK (people > 0),
    total      DECIMAL(10, 2) NOT NULL,
    status     ENUM('PENDING', 'CHECKED_IN', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (check_out > check_in),
    INDEX (check_in, check_out),
    FOREIGN KEY (guest_id) REFERENCES guests (id)
);

CREATE TABLE reservation_rooms (
    reservation_id INT NOT NULL,
    room_id        INT NOT NULL,
    PRIMARY KEY (reservation_id, room_id),
    FOREIGN KEY (reservation_id) REFERENCES reservations (id),
    FOREIGN KEY (room_id) REFERENCES rooms (id)
);

CREATE TABLE room_maintenance (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    room_id    INT          NOT NULL,
    start_date DATE         NOT NULL,
    end_date   DATE         NOT NULL,
    reason     VARCHAR(160) NOT NULL,
    CHECK (end_date > start_date),
    FOREIGN KEY (room_id) REFERENCES rooms (id)
);
