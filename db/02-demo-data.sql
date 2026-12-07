-- Demo data only. Every account uses the password: demo1234
SET NAMES utf8mb4;

INSERT INTO users (id, email, password_hash, role) VALUES
    (1, 'admin@hotel.test', '$2a$10$4aHl8KoPuxakSdtLw7T0Eu7Iojbs/5ijHvfI5E5FIEaVNKM199eZO', 'ADMIN'),
    (2, 'desk@hotel.test',  '$2a$10$4aHl8KoPuxakSdtLw7T0Eu7Iojbs/5ijHvfI5E5FIEaVNKM199eZO', 'RECEPTIONIST'),
    (3, 'guest@hotel.test', '$2a$10$4aHl8KoPuxakSdtLw7T0Eu7Iojbs/5ijHvfI5E5FIEaVNKM199eZO', 'GUEST');

INSERT INTO guests (id, user_id, name, phone, address, gender, birth_date) VALUES
    (1, 3, 'Laura Mendez', '5550100101', '12 Harbor Street', 'FEMALE', '1980-01-10'),
    (2, NULL, 'Daniel Brooks', '5550100102', '21 Palm Avenue', 'MALE', '1982-02-11'),
    (3, NULL, 'Sofia Rivera', '5550100103', '30 Lighthouse Road', 'FEMALE', '1984-03-12'),
    (4, NULL, 'Emma Clarke', '5550100104', '39 Harbor Street', 'FEMALE', '1986-04-13'),
    (5, NULL, 'Mateo Vargas', '5550100105', '48 Palm Avenue', 'MALE', '1988-05-14'),
    (6, NULL, 'Olivia Bennett', '5550100106', '57 Lighthouse Road', 'FEMALE', '1990-06-15'),
    (7, NULL, 'Lucas Herrera', '5550100107', '66 Harbor Street', 'MALE', '1992-07-16'),
    (8, NULL, 'Hannah Price', '5550100108', '75 Palm Avenue', 'FEMALE', '1994-08-17'),
    (9, NULL, 'Diego Salas', '5550100109', '84 Lighthouse Road', 'MALE', '1996-09-18'),
    (10, NULL, 'Grace Turner', '5550100110', '93 Harbor Street', 'FEMALE', '1998-01-19');

INSERT INTO room_types (id, name, capacity, nightly_rate, description) VALUES
    (1, 'Standard', 2,  850.00, 'One queen bed'),
    (2, 'Double',   4, 1250.00, 'Two double beds'),
    (3, 'Suite',    4, 2400.00, 'King bed, living area and sea view');

INSERT INTO rooms (id, number, room_type_id) VALUES
    (1, '101', 1), (2, '102', 1), (3, '103', 1), (4, '104', 1), (5, '201', 2), (6, '202', 2), (7, '203', 2), (8, '204', 2), (9, '301', 3), (10, '302', 3);

INSERT INTO reservations (id, guest_id, check_in, check_out, people, total, status) VALUES
    (1, 2, CURDATE(), CURDATE() + INTERVAL 2 DAY, 2, 1700.00, 'PENDING'),
    (2, 3, CURDATE() - INTERVAL 1 DAY, CURDATE() + INTERVAL 2 DAY, 3, 7200.00, 'CHECKED_IN'),
    (3, 1, CURDATE() + INTERVAL 7 DAY, CURDATE() + INTERVAL 10 DAY, 4, 3750.00, 'PENDING'),
    (4, 4, CURDATE() - INTERVAL 1 DAY, CURDATE() + INTERVAL 3 DAY, 2, 3400.00, 'CHECKED_IN'),
    (5, 5, CURDATE() - INTERVAL 3 DAY, CURDATE() + INTERVAL 1 DAY, 4, 5000.00, 'CHECKED_IN'),
    (6, 6, CURDATE() + INTERVAL 1 DAY, CURDATE() + INTERVAL 5 DAY, 3, 5000.00, 'PENDING'),
    (7, 7, CURDATE(), CURDATE() + INTERVAL 4 DAY, 7, 10000.00, 'PENDING'),
    (8, 8, CURDATE() + INTERVAL 2 DAY, CURDATE() + INTERVAL 6 DAY, 1, 3400.00, 'PENDING'),
    (9, 9, CURDATE() + INTERVAL 4 DAY, CURDATE() + INTERVAL 9 DAY, 2, 12000.00, 'PENDING'),
    (10, 10, CURDATE() + INTERVAL 4 DAY, CURDATE() + INTERVAL 8 DAY, 2, 3400.00, 'PENDING'),
    (11, 3, CURDATE() + INTERVAL 6 DAY, CURDATE() + INTERVAL 11 DAY, 2, 4250.00, 'PENDING'),
    (12, 8, CURDATE() + INTERVAL 3 DAY, CURDATE() + INTERVAL 5 DAY, 4, 4800.00, 'CANCELLED'),
    (13, 1, CURDATE() - INTERVAL 12 DAY, CURDATE() - INTERVAL 9 DAY, 2, 2550.00, 'CHECKED_IN');

INSERT INTO reservation_rooms VALUES
    (1, 1), (2, 9), (3, 5), (4, 2), (5, 6), (6, 6), (7, 7), (7, 8), (8, 3), (9, 10), (10, 1), (11, 2), (12, 9), (13, 4);

INSERT INTO room_maintenance (room_id, start_date, end_date, reason) VALUES
    (4, CURDATE(), CURDATE() + INTERVAL 3 DAY, 'Air conditioning repair'),
    (8, CURDATE() + INTERVAL 6 DAY, CURDATE() + INTERVAL 8 DAY, 'Painting');
