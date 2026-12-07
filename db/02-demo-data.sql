-- Demo data only. Every account uses the password: demo1234
SET NAMES utf8mb4;

INSERT INTO users (id, email, password_hash, role) VALUES
    (1, 'admin@hotel.test', '$2a$10$4aHl8KoPuxakSdtLw7T0Eu7Iojbs/5ijHvfI5E5FIEaVNKM199eZO', 'ADMIN'),
    (2, 'desk@hotel.test',  '$2a$10$4aHl8KoPuxakSdtLw7T0Eu7Iojbs/5ijHvfI5E5FIEaVNKM199eZO', 'RECEPTIONIST'),
    (3, 'guest@hotel.test', '$2a$10$4aHl8KoPuxakSdtLw7T0Eu7Iojbs/5ijHvfI5E5FIEaVNKM199eZO', 'GUEST');

INSERT INTO guests (id, user_id, name, phone, address, gender, birth_date) VALUES
    (1, 3,    'Laura Mendez', '5550100101', '12 Harbor Street',  'FEMALE', '1992-04-18'),
    (2, NULL, 'Daniel Brooks', '5550100102', '48 Palm Avenue',   'MALE',   '1985-11-02'),
    (3, NULL, 'Sofia Rivera', '5550100103', '7 Lighthouse Road', 'FEMALE', '1998-07-25');

INSERT INTO room_types (id, name, capacity, nightly_rate, description) VALUES
    (1, 'Standard', 2,  850.00, 'One queen bed'),
    (2, 'Double',   4, 1250.00, 'Two double beds'),
    (3, 'Suite',    4, 2400.00, 'King bed, living area and sea view');

INSERT INTO rooms (id, number, room_type_id) VALUES
    (1, '101', 1), (2, '102', 1), (3, '103', 1), (4, '201', 2),
    (5, '202', 2), (6, '203', 2), (7, '301', 3), (8, '302', 3);

INSERT INTO reservations (id, guest_id, check_in, check_out, people, total, status) VALUES
    (1, 2, CURDATE(), CURDATE() + INTERVAL 2 DAY, 2, 1700.00, 'PENDING'),
    (2, 3, CURDATE() - INTERVAL 1 DAY, CURDATE() + INTERVAL 2 DAY, 3, 7200.00, 'CHECKED_IN'),
    (3, 1, CURDATE() + INTERVAL 7 DAY, CURDATE() + INTERVAL 10 DAY, 4, 3750.00, 'PENDING');

INSERT INTO reservation_rooms VALUES (1, 1), (2, 7), (3, 4);

INSERT INTO room_maintenance (room_id, start_date, end_date, reason) VALUES
    (6, CURDATE(), CURDATE() + INTERVAL 3 DAY, 'Air conditioning repair');
