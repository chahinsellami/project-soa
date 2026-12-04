-- Coworking Space Booking: MySQL 8 schema + test data
-- Run:  mysql -u root -p < database/cowork.sql
--
-- 2 tables: space (what you can book) and reservation (who booked which space, and when).
-- The member who books is stored directly on the reservation (name, email, plan).

DROP DATABASE IF EXISTS cowork;
CREATE DATABASE cowork CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cowork;

CREATE TABLE space (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(60)  NOT NULL UNIQUE,              -- two spaces cannot have the same name
    kind        VARCHAR(20)  NOT NULL,
    capacity    INT          NOT NULL,
    hourly_rate DECIMAL(7,3) NOT NULL,                     -- TND, 3 decimals (millimes)
    CONSTRAINT chk_space_kind     CHECK (kind IN ('DESK', 'MEETING_ROOM', 'PRIVATE_OFFICE', 'EVENT_HALL')),
    CONSTRAINT chk_space_capacity CHECK (capacity BETWEEN 1 AND 100),
    CONSTRAINT chk_space_rate     CHECK (hourly_rate > 0)
) ENGINE = InnoDB;

CREATE TABLE reservation (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_name    VARCHAR(60)  NOT NULL,
    member_email   VARCHAR(100) NOT NULL,
    plan           VARCHAR(20)  NOT NULL,
    space_id       BIGINT       NOT NULL,
    start_time     DATETIME(6)  NOT NULL,
    end_time       DATETIME(6)  NOT NULL,
    attendees      INT          NOT NULL DEFAULT 1,
    status         VARCHAR(20)  NOT NULL,
    invoice_number VARCHAR(20),                            -- filled by the SOAP billing service
    -- the space must exist, and a space with reservations cannot be deleted
    CONSTRAINT fk_reservation_space FOREIGN KEY (space_id) REFERENCES space (id) ON DELETE RESTRICT,
    CONSTRAINT chk_reservation_plan      CHECK (plan IN ('PAY_AS_YOU_GO', 'MONTHLY', 'STUDENT')),
    CONSTRAINT chk_reservation_period    CHECK (end_time > start_time),
    CONSTRAINT chk_reservation_attendees CHECK (attendees >= 1),
    CONSTRAINT chk_reservation_status    CHECK (status IN ('CONFIRMED', 'CANCELLED', 'COMPLETED'))
) ENGINE = InnoDB;

-- ===== Test data (same people and spaces as xml/coworking.xml) =====

INSERT INTO space (name, kind, capacity, hourly_rate) VALUES
    ('Open Desk A',           'DESK',           1,  3.500),
    ('Meeting Room Olive',    'MEETING_ROOM',   8, 25.000),
    ('Private Office Medina', 'PRIVATE_OFFICE', 4, 15.000),
    ('Event Hall Kerkennah',  'EVENT_HALL',    60, 80.000);

INSERT INTO reservation (member_name, member_email, plan, space_id, start_time, end_time, attendees, status) VALUES
    ('Amira Ben Salah',  'amira.bensalah@example.tn',   'MONTHLY',       2, '2026-12-10 09:00:00', '2026-12-10 11:00:00',  6, 'CONFIRMED'),
    ('Youssef Trabelsi', 'youssef.trabelsi@example.tn', 'STUDENT',       1, '2026-12-10 08:00:00', '2026-12-10 17:00:00',  1, 'COMPLETED'),
    ('Ines Kammoun',     'ines.kammoun@example.tn',     'PAY_AS_YOU_GO', 4, '2026-12-15 14:00:00', '2026-12-15 18:00:00', 45, 'CONFIRMED'),
    ('Amira Ben Salah',  'amira.bensalah@example.tn',   'MONTHLY',       3, '2026-12-12 10:00:00', '2026-12-12 12:00:00',  3, 'CANCELLED');
