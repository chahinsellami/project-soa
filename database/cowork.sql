-- Coworking Space Booking: MySQL 8 schema + test data
-- Run:  mysql -u root -p < database/cowork.sql

DROP DATABASE IF EXISTS cowork;
CREATE DATABASE cowork CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cowork;

CREATE TABLE member (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(60)  NOT NULL,
    email     VARCHAR(100) NOT NULL UNIQUE,
    phone     CHAR(8),
    plan      VARCHAR(20)  NOT NULL,
    CONSTRAINT chk_member_plan  CHECK (plan IN ('PAY_AS_YOU_GO', 'MONTHLY', 'STUDENT')),
    CONSTRAINT chk_member_phone CHECK (phone IS NULL OR phone REGEXP '^[2-9][0-9]{7}$')
) ENGINE = InnoDB;

CREATE TABLE space (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(60)  NOT NULL UNIQUE,
    kind        VARCHAR(20)  NOT NULL,
    capacity    INT          NOT NULL,
    hourly_rate DECIMAL(7,3) NOT NULL,
    CONSTRAINT chk_space_kind     CHECK (kind IN ('DESK', 'MEETING_ROOM', 'PRIVATE_OFFICE', 'EVENT_HALL')),
    CONSTRAINT chk_space_capacity CHECK (capacity BETWEEN 1 AND 100),
    CONSTRAINT chk_space_rate     CHECK (hourly_rate > 0)
) ENGINE = InnoDB;

CREATE TABLE reservation (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id      BIGINT      NOT NULL,
    space_id       BIGINT      NOT NULL,
    start_time     DATETIME(6) NOT NULL,
    end_time       DATETIME(6) NOT NULL,
    attendees      INT         NOT NULL DEFAULT 1,
    status         VARCHAR(20) NOT NULL,
    invoice_number VARCHAR(20),
    CONSTRAINT fk_reservation_member FOREIGN KEY (member_id) REFERENCES member (id) ON DELETE RESTRICT,
    CONSTRAINT fk_reservation_space  FOREIGN KEY (space_id)  REFERENCES space (id)  ON DELETE RESTRICT,
    CONSTRAINT chk_reservation_period    CHECK (end_time > start_time),
    CONSTRAINT chk_reservation_attendees CHECK (attendees >= 1),
    CONSTRAINT chk_reservation_status    CHECK (status IN ('CONFIRMED', 'CANCELLED', 'COMPLETED')),
    INDEX idx_reservation_space_time (space_id, start_time, end_time)
) ENGINE = InnoDB;

-- ===== Test data (same people and spaces as xml/coworking.xml) =====

INSERT INTO space (name, kind, capacity, hourly_rate) VALUES
    ('Open Desk A',           'DESK',           1,  3.500),
    ('Meeting Room Olive',    'MEETING_ROOM',   8, 25.000),
    ('Private Office Medina', 'PRIVATE_OFFICE', 4, 15.000),
    ('Event Hall Kerkennah',  'EVENT_HALL',    60, 80.000);

INSERT INTO member (full_name, email, phone, plan) VALUES
    ('Amira Ben Salah',  'amira.bensalah@example.tn',  '98123456', 'MONTHLY'),
    ('Youssef Trabelsi', 'youssef.trabelsi@example.tn', NULL,      'STUDENT'),
    ('Ines Kammoun',     'ines.kammoun@example.tn',    '22654321', 'PAY_AS_YOU_GO');

INSERT INTO reservation (member_id, space_id, start_time, end_time, attendees, status) VALUES
    (1, 2, '2026-12-10 09:00:00', '2026-12-10 11:00:00',  6, 'CONFIRMED'),
    (2, 1, '2026-12-10 08:00:00', '2026-12-10 17:00:00',  1, 'COMPLETED'),
    (3, 4, '2026-12-15 14:00:00', '2026-12-15 18:00:00', 45, 'CONFIRMED'),
    (1, 3, '2026-12-12 10:00:00', '2026-12-12 12:00:00',  3, 'CANCELLED');
