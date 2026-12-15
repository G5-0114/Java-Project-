CREATE DATABASE IF NOT EXISTS nestlink_database;
USE nestlink_database;

CREATE TABLE IF NOT EXISTS residents (
    resident_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    house_number VARCHAR(20) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL UNIQUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS user_accounts (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    resident_id INT NOT NULL UNIQUE,
    mobile VARCHAR(15) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login_at DATETIME,
    CONSTRAINT fk_user_accounts_resident
        FOREIGN KEY (resident_id) REFERENCES residents(resident_id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS notices (
    notice_id INT AUTO_INCREMENT PRIMARY KEY,
    created_by INT,
    title VARCHAR(150) NOT NULL,
    body TEXT NOT NULL,
    category VARCHAR(40) NOT NULL,
    published_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at DATETIME,
    status ENUM('ACTIVE', 'ARCHIVED') NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT fk_notices_resident
        FOREIGN KEY (created_by) REFERENCES residents(resident_id)
        ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS maintenance_requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    resident_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    category ENUM('PLUMBING', 'ELECTRICAL', 'GENERAL') NOT NULL DEFAULT 'GENERAL',
    priority ENUM('LOW', 'NORMAL', 'HIGH', 'URGENT') NOT NULL DEFAULT 'NORMAL',
    status ENUM('OPEN', 'ASSIGNED', 'IN_PROGRESS', 'COMPLETED') NOT NULL DEFAULT 'OPEN',
    location VARCHAR(150) NOT NULL,
    assigned_team VARCHAR(100),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_maintenance_resident
        FOREIGN KEY (resident_id) REFERENCES residents(resident_id)
        ON DELETE RESTRICT,
    INDEX idx_maintenance_status (status),
    INDEX idx_maintenance_priority (priority)
);

CREATE TABLE IF NOT EXISTS events (
    event_id INT AUTO_INCREMENT PRIMARY KEY,
    created_by INT,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(150) NOT NULL,
    starts_at DATETIME NOT NULL,
    ends_at DATETIME,
    capacity INT,
    status ENUM('SCHEDULED', 'CANCELLED', 'COMPLETED') NOT NULL DEFAULT 'SCHEDULED',
    CONSTRAINT fk_events_resident
        FOREIGN KEY (created_by) REFERENCES residents(resident_id)
        ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS event_attendees (
    event_id INT NOT NULL,
    resident_id INT NOT NULL,
    rsvp_status ENUM('GOING', 'MAYBE', 'NOT_GOING') NOT NULL DEFAULT 'GOING',
    responded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (event_id, resident_id),
    CONSTRAINT fk_event_attendees_event
        FOREIGN KEY (event_id) REFERENCES events(event_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_event_attendees_resident
        FOREIGN KEY (resident_id) REFERENCES residents(resident_id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS polls (
    poll_id INT AUTO_INCREMENT PRIMARY KEY,
    created_by INT,
    question VARCHAR(250) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    closes_at DATETIME,
    status ENUM('OPEN', 'CLOSED') NOT NULL DEFAULT 'OPEN',
    CONSTRAINT fk_polls_resident
        FOREIGN KEY (created_by) REFERENCES residents(resident_id)
        ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS poll_options (
    poll_id INT NOT NULL,
    option_number INT NOT NULL,
    option_text VARCHAR(200) NOT NULL,
    PRIMARY KEY (poll_id, option_number),
    CONSTRAINT fk_poll_options_poll
        FOREIGN KEY (poll_id) REFERENCES polls(poll_id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS poll_votes (
    poll_id INT NOT NULL,
    resident_id INT NOT NULL,
    option_number INT NOT NULL,
    voted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (poll_id, resident_id),
    CONSTRAINT fk_poll_votes_option
        FOREIGN KEY (poll_id, option_number)
        REFERENCES poll_options(poll_id, option_number)
        ON DELETE CASCADE,
    CONSTRAINT fk_poll_votes_resident
        FOREIGN KEY (resident_id) REFERENCES residents(resident_id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS service_providers (
    provider_id INT AUTO_INCREMENT PRIMARY KEY,
    resident_id INT UNIQUE,
    provider_name VARCHAR(120) NOT NULL,
    phone VARCHAR(25) NOT NULL,
    CONSTRAINT fk_service_provider_resident
        FOREIGN KEY (resident_id) REFERENCES residents(resident_id)
        ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS local_services (
    service_id INT AUTO_INCREMENT PRIMARY KEY,
    provider_id INT NOT NULL,
    service_name VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    description TEXT,
    service_area VARCHAR(120),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_local_services_provider
        FOREIGN KEY (provider_id) REFERENCES service_providers(provider_id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS visitors (
    visitor_id INT AUTO_INCREMENT PRIMARY KEY,
    resident_id INT NOT NULL,
    visitor_name VARCHAR(120) NOT NULL,
    purpose VARCHAR(200) NOT NULL,
    expected_at DATETIME NOT NULL,
    checked_in_at DATETIME,
    checked_out_at DATETIME,
    status ENUM('EXPECTED', 'CHECKED_IN', 'CHECKED_OUT', 'CANCELLED') NOT NULL DEFAULT 'EXPECTED',
    CONSTRAINT fk_visitors_resident
        FOREIGN KEY (resident_id) REFERENCES residents(resident_id)
        ON DELETE RESTRICT,
    INDEX idx_visitors_expected_at (expected_at)
);

CREATE TABLE IF NOT EXISTS deliveries (
    delivery_id INT AUTO_INCREMENT PRIMARY KEY,
    resident_id INT NOT NULL,
    courier_name VARCHAR(100) NOT NULL,
    tracking_number VARCHAR(100),
    description VARCHAR(200),
    received_at DATETIME,
    collected_at DATETIME,
    status ENUM('EXPECTED', 'RECEIVED', 'COLLECTED') NOT NULL DEFAULT 'EXPECTED',
    CONSTRAINT fk_deliveries_resident
        FOREIGN KEY (resident_id) REFERENCES residents(resident_id)
        ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS lost_found_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    reported_by INT,
    claimed_by INT,
    item_type ENUM('LOST', 'FOUND') NOT NULL,
    item_name VARCHAR(120) NOT NULL,
    description TEXT,
    location VARCHAR(150) NOT NULL,
    reported_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ENUM('OPEN', 'CLAIMED', 'RETURNED', 'CLOSED') NOT NULL DEFAULT 'OPEN',
    CONSTRAINT fk_lost_found_reporter
        FOREIGN KEY (reported_by) REFERENCES residents(resident_id)
        ON DELETE SET NULL,
    CONSTRAINT fk_lost_found_claimant
        FOREIGN KEY (claimed_by) REFERENCES residents(resident_id)
        ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS marketplace_listings (
    listing_id INT AUTO_INCREMENT PRIMARY KEY,
    seller_id INT,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(60) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    status ENUM('AVAILABLE', 'RESERVED', 'SOLD', 'CANCELLED') NOT NULL DEFAULT 'AVAILABLE',
    posted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_marketplace_seller
        FOREIGN KEY (seller_id) REFERENCES residents(resident_id)
        ON DELETE SET NULL,
    INDEX idx_marketplace_status (status)
);

CREATE TABLE IF NOT EXISTS community_help_requests (
    help_request_id INT AUTO_INCREMENT PRIMARY KEY,
    requester_id INT NOT NULL,
    volunteer_id INT,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(60) NOT NULL,
    needed_by DATETIME,
    status ENUM('OPEN', 'ASSIGNED', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'OPEN',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_help_requester
        FOREIGN KEY (requester_id) REFERENCES residents(resident_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_help_volunteer
        FOREIGN KEY (volunteer_id) REFERENCES residents(resident_id)
        ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS pets (
    pet_id INT AUTO_INCREMENT PRIMARY KEY,
    owner_id INT NOT NULL,
    pet_name VARCHAR(100) NOT NULL,
    species VARCHAR(60) NOT NULL,
    breed VARCHAR(80),
    notes TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pets_owner
        FOREIGN KEY (owner_id) REFERENCES residents(resident_id)
        ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS pet_posts (
    post_id INT AUTO_INCREMENT PRIMARY KEY,
    author_id INT,
    pet_id INT,
    post_text TEXT NOT NULL,
    posted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pet_posts_author
        FOREIGN KEY (author_id) REFERENCES residents(resident_id)
        ON DELETE SET NULL,
    CONSTRAINT fk_pet_posts_pet
        FOREIGN KEY (pet_id) REFERENCES pets(pet_id)
        ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS safety_reports (
    report_id INT AUTO_INCREMENT PRIMARY KEY,
    resident_id INT,
    category VARCHAR(60) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(150) NOT NULL,
    priority ENUM('LOW', 'NORMAL', 'HIGH', 'URGENT') NOT NULL DEFAULT 'NORMAL',
    status ENUM('OPEN', 'INVESTIGATING', 'RESOLVED', 'CLOSED') NOT NULL DEFAULT 'OPEN',
    reported_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at DATETIME,
    CONSTRAINT fk_safety_reports_resident
        FOREIGN KEY (resident_id) REFERENCES residents(resident_id)
        ON DELETE SET NULL,
    INDEX idx_safety_reports_status (status)
);

SELECT COUNT(*) INTO @has_old_unit_column
FROM information_schema.columns
WHERE table_schema = DATABASE() AND table_name = 'residents' AND column_name = 'unit_number';
SET @sql = IF(@has_old_unit_column > 0,
    'ALTER TABLE residents CHANGE COLUMN unit_number house_number VARCHAR(20) NOT NULL',
    'SELECT 1');
PREPARE resident_statement FROM @sql;
EXECUTE resident_statement;
DEALLOCATE PREPARE resident_statement;

SELECT COUNT(*) INTO @has_phone_column
FROM information_schema.columns
WHERE table_schema = DATABASE() AND table_name = 'residents' AND column_name = 'phone';
SET @sql = IF(@has_phone_column = 0,
    'ALTER TABLE residents ADD COLUMN phone VARCHAR(20) NULL',
    'SELECT 1');
PREPARE resident_statement FROM @sql;
EXECUTE resident_statement;
DEALLOCATE PREPARE resident_statement;

SELECT COUNT(*) INTO @has_email_column
FROM information_schema.columns
WHERE table_schema = DATABASE() AND table_name = 'residents' AND column_name = 'email';
SET @sql = IF(@has_email_column > 0,
    'ALTER TABLE residents DROP COLUMN email',
    'SELECT 1');
PREPARE resident_statement FROM @sql;
EXECUTE resident_statement;
DEALLOCATE PREPARE resident_statement;

UPDATE residents
SET phone = CASE house_number
    WHEN 'A-101' THEN '9000000001'
    WHEN 'A-102' THEN '9000000002'
    WHEN 'A-103' THEN '9000000003'
    WHEN 'A-201' THEN '9000000004'
    WHEN 'A-202' THEN '9000000005'
    WHEN 'A-203' THEN '9000000006'
    WHEN 'A-204' THEN '9000000007'
    WHEN 'A-301' THEN '9000000008'
    WHEN 'A-302' THEN '9000000009'
    WHEN 'A-303' THEN '9000000010'
    WHEN 'A-304' THEN '9000000011'
    WHEN 'A-305' THEN '9000000012'
    WHEN 'B-101' THEN '9000000013'
    WHEN 'B-102' THEN '9000000014'
    WHEN 'B-103' THEN '9000000015'
    WHEN 'B-201' THEN '9000000016'
    WHEN 'B-202' THEN '9000000017'
    WHEN 'B-203' THEN '9000000018'
    WHEN 'B-204' THEN '9000000019'
    WHEN 'B-301' THEN '9000000020'
    WHEN 'B-302' THEN '9000000021'
    WHEN 'B-303' THEN '9000000022'
    WHEN 'B-304' THEN '9000000023'
    WHEN 'B-305' THEN '9000000024'
    WHEN 'C-101' THEN '9000000025'
    WHEN 'C-102' THEN '9000000026'
    WHEN 'C-201' THEN '9000000027'
    WHEN 'C-202' THEN '9000000028'
    WHEN 'C-203' THEN '9000000029'
    WHEN 'C-204' THEN '9000000030'
    WHEN 'C-301' THEN '9000000031'
    WHEN 'C-305' THEN '9000000032'
    ELSE CONCAT('999', LPAD(resident_id, 7, '0'))
END
WHERE phone IS NULL OR TRIM(phone) = '' OR phone = 'Not provided';

ALTER TABLE residents MODIFY COLUMN phone VARCHAR(20) NOT NULL;

SELECT COUNT(*) INTO @has_unique_phone
FROM information_schema.statistics
WHERE table_schema = DATABASE() AND table_name = 'residents'
  AND column_name = 'phone' AND non_unique = 0;
SET @sql = IF(@has_unique_phone = 0,
    'ALTER TABLE residents ADD CONSTRAINT uq_residents_phone UNIQUE (phone)',
    'SELECT 1');
PREPARE resident_statement FROM @sql;
EXECUTE resident_statement;
DEALLOCATE PREPARE resident_statement;

SELECT COUNT(*) INTO @has_provider_email
FROM information_schema.columns
WHERE table_schema = DATABASE() AND table_name = 'service_providers' AND column_name = 'email';
SET @sql = IF(@has_provider_email > 0,
    'ALTER TABLE service_providers DROP COLUMN email',
    'SELECT 1');
PREPARE provider_statement FROM @sql;
EXECUTE provider_statement;
DEALLOCATE PREPARE provider_statement;

INSERT INTO residents (full_name, house_number, phone)
SELECT sample.full_name, sample.house_number, sample.phone
FROM (
    SELECT 'Arjun Mehta' AS full_name, 'A-101' AS house_number, '9000000001' AS phone
    UNION ALL SELECT 'Priya Nair', 'B-204', '9000000019'
    UNION ALL SELECT 'Fatima Sheikh', 'C-305', '9000000032'
    UNION ALL SELECT 'Rohan Khanna', 'A-102', '9000000002'
    UNION ALL SELECT 'Meera Iyer', 'A-103', '9000000003'
    UNION ALL SELECT 'Ananya Rao', 'A-201', '9000000004'
    UNION ALL SELECT 'Kabir Kapoor', 'A-202', '9000000005'
    UNION ALL SELECT 'Nisha Menon', 'A-203', '9000000006'
    UNION ALL SELECT 'Vikram Joshi', 'A-204', '9000000007'
    UNION ALL SELECT 'Ishita Das', 'A-301', '9000000008'
    UNION ALL SELECT 'Sameer Shah', 'A-302', '9000000009'
    UNION ALL SELECT 'Leela Thomas', 'A-303', '9000000010'
    UNION ALL SELECT 'Dev Malhotra', 'A-304', '9000000011'
    UNION ALL SELECT 'Kavya Reddy', 'A-305', '9000000012'
    UNION ALL SELECT 'Rahul Bose', 'B-101', '9000000013'
    UNION ALL SELECT 'Sneha Kulkarni', 'B-102', '9000000014'
    UNION ALL SELECT 'Aditya Verma', 'B-103', '9000000015'
    UNION ALL SELECT 'Pooja Sinha', 'B-201', '9000000016'
    UNION ALL SELECT 'Neel Patel', 'B-202', '9000000017'
    UNION ALL SELECT 'Tara Gill', 'B-203', '9000000018'
    UNION ALL SELECT 'Aman Bhat', 'B-301', '9000000020'
    UNION ALL SELECT 'Zoya Khan', 'B-302', '9000000021'
    UNION ALL SELECT 'Karan Rao', 'B-303', '9000000022'
    UNION ALL SELECT 'Maya Fernandes', 'B-304', '9000000023'
    UNION ALL SELECT 'Nikhil Jain', 'B-305', '9000000024'
    UNION ALL SELECT 'Aditi Rao', 'C-101', '9000000025'
    UNION ALL SELECT 'Omar Ali', 'C-102', '9000000026'
    UNION ALL SELECT 'Riya Das', 'C-201', '9000000027'
    UNION ALL SELECT 'Aarav Menon', 'C-202', '9000000028'
    UNION ALL SELECT 'Isha Kapoor', 'C-203', '9000000029'
    UNION ALL SELECT 'Pranav Nair', 'C-204', '9000000030'
    UNION ALL SELECT 'Anika Shah', 'C-301', '9000000031'
) AS sample
LEFT JOIN residents AS existing
    ON existing.house_number = sample.house_number OR existing.phone = sample.phone
WHERE existing.resident_id IS NULL;

INSERT INTO notices (created_by, title, body, category, published_at, expires_at, status)
SELECT r.resident_id, s.title, s.body, s.category, s.published_at, s.expires_at, s.status
FROM residents AS r
JOIN (
    SELECT 'A-101' AS house_number, 'Water supply maintenance' AS title,
        'Water will be shut off in Block B from 10 AM to 1 PM on Saturday for tank cleaning.' AS body,
        'MAINTENANCE' AS category, '2026-11-21 09:00:00' AS published_at,
        '2026-11-28 13:00:00' AS expires_at, 'ACTIVE' AS status
    UNION ALL SELECT 'A-101', 'Diwali cleaning drive',
        'Common areas will be deep-cleaned this week. Please clear balconies of stored items before Friday.',
        'COMMUNITY', '2026-11-19 09:00:00', '2026-11-27 18:00:00', 'ACTIVE'
    UNION ALL SELECT 'A-101', 'New night guard',
        'Mr. Ashok joins the night shift from Monday. Please cooperate during ID checks at the gate.',
        'SECURITY', '2026-11-16 09:00:00', NULL, 'ACTIVE'
) AS s ON s.house_number = r.house_number
LEFT JOIN notices AS existing ON existing.title = s.title
WHERE existing.notice_id IS NULL;

INSERT INTO maintenance_requests (resident_id, title, description, category, priority, status, location, assigned_team)
SELECT r.resident_id, s.title, s.description, s.category, s.priority, s.status, s.location, s.assigned_team
FROM residents AS r
JOIN (
    SELECT 'B-204' AS house_number, 'Lift not working' AS title,
        'Passenger lift is not working; the service lift remains available.' AS description,
        'GENERAL' AS category, 'HIGH' AS priority, 'IN_PROGRESS' AS status,
        'Block B' AS location, 'Vikram - Lift Technician' AS assigned_team
    UNION ALL SELECT 'A-101', 'Water leakage in basement',
        'Water is leaking near the parking area. Please inspect the pipe.',
        'PLUMBING', 'NORMAL', 'OPEN', 'Block A parking', NULL
    UNION ALL SELECT 'C-305', 'Streetlight flickering',
        'Streetlight near Gate 2 flickers after sunset.',
        'ELECTRICAL', 'NORMAL', 'COMPLETED', 'Near Gate 2', 'Ramesh - Electrician'
) AS s ON s.house_number = r.house_number
LEFT JOIN maintenance_requests AS existing ON existing.title = s.title
WHERE existing.request_id IS NULL;

INSERT INTO events (created_by, title, description, location, starts_at, ends_at, capacity, status)
SELECT r.resident_id, s.title, s.description, s.location, s.starts_at, s.ends_at, s.capacity, s.status
FROM residents AS r
JOIN (
    SELECT 'A-101' AS house_number, 'Diwali get-together' AS title,
        'Community celebration on the garden lawn.' AS description, 'Garden lawn' AS location,
        '2026-11-08 18:00:00' AS starts_at, '2026-11-08 21:00:00' AS ends_at,
        120 AS capacity, 'COMPLETED' AS status
    UNION ALL SELECT 'B-204', 'Society AGM',
        'Annual general meeting in the community hall.', 'Community hall',
        '2026-11-15 11:00:00', '2026-11-15 13:00:00', 80, 'COMPLETED'
    UNION ALL SELECT 'C-305', 'Kids'' painting contest',
        'A painting contest for children in the clubhouse.', 'Clubhouse',
        '2026-11-22 16:00:00', '2026-11-22 18:00:00', 40, 'COMPLETED'
) AS s ON s.house_number = r.house_number
LEFT JOIN events AS existing ON existing.title = s.title
WHERE existing.event_id IS NULL;

INSERT INTO event_attendees (event_id, resident_id, rsvp_status)
SELECT e.event_id, r.resident_id, s.rsvp_status
FROM (
    SELECT 'Diwali get-together' AS event_title, 'A-101' AS house_number, 'GOING' AS rsvp_status
    UNION ALL SELECT 'Diwali get-together', 'B-204', 'GOING'
    UNION ALL SELECT 'Diwali get-together', 'C-305', 'GOING'
    UNION ALL SELECT 'Society AGM', 'A-102', 'GOING'
    UNION ALL SELECT 'Society AGM', 'A-103', 'MAYBE'
    UNION ALL SELECT 'Kids'' painting contest', 'A-201', 'GOING'
    UNION ALL SELECT 'Kids'' painting contest', 'A-202', 'GOING'
) AS s
JOIN events AS e ON e.title = s.event_title
JOIN residents AS r ON r.house_number = s.house_number
LEFT JOIN event_attendees AS existing
    ON existing.event_id = e.event_id AND existing.resident_id = r.resident_id
WHERE existing.event_id IS NULL;

INSERT INTO polls (created_by, question, created_at, closes_at, status)
SELECT r.resident_id, 'Where should the new gym equipment go?',
    '2026-11-20 09:00:00', '2026-12-01 23:59:59', 'OPEN'
FROM residents AS r
WHERE r.house_number = 'A-101'
  AND NOT EXISTS (SELECT 1 FROM polls WHERE question = 'Where should the new gym equipment go?');

INSERT INTO poll_options (poll_id, option_number, option_text)
SELECT p.poll_id, s.option_number, s.option_text
FROM polls AS p
JOIN (
    SELECT 1 AS option_number, 'Clubhouse basement' AS option_text
    UNION ALL SELECT 2, 'Terrace'
    UNION ALL SELECT 3, 'Community hall corner'
) AS s
LEFT JOIN poll_options AS existing
    ON existing.poll_id = p.poll_id AND existing.option_number = s.option_number
WHERE p.question = 'Where should the new gym equipment go?'
  AND existing.poll_id IS NULL;

INSERT INTO poll_votes (poll_id, resident_id, option_number)
SELECT p.poll_id, r.resident_id, s.option_number
FROM (
    SELECT 'A-101' AS house_number, 1 AS option_number
    UNION ALL SELECT 'B-204', 1
    UNION ALL SELECT 'C-305', 1
    UNION ALL SELECT 'A-102', 1
    UNION ALL SELECT 'A-103', 1
    UNION ALL SELECT 'A-201', 1
    UNION ALL SELECT 'A-202', 1
    UNION ALL SELECT 'A-203', 1
    UNION ALL SELECT 'A-204', 1
    UNION ALL SELECT 'A-301', 1
    UNION ALL SELECT 'A-302', 1
    UNION ALL SELECT 'A-303', 1
    UNION ALL SELECT 'A-304', 1
    UNION ALL SELECT 'A-305', 1
    UNION ALL SELECT 'B-101', 2
    UNION ALL SELECT 'B-102', 2
    UNION ALL SELECT 'B-103', 2
    UNION ALL SELECT 'B-201', 2
    UNION ALL SELECT 'B-202', 2
    UNION ALL SELECT 'B-203', 2
    UNION ALL SELECT 'B-301', 2
    UNION ALL SELECT 'B-302', 2
    UNION ALL SELECT 'B-303', 2
    UNION ALL SELECT 'B-304', 3
    UNION ALL SELECT 'B-305', 3
    UNION ALL SELECT 'C-101', 3
    UNION ALL SELECT 'C-102', 3
    UNION ALL SELECT 'C-201', 3
) AS s
JOIN residents AS r ON r.house_number = s.house_number
JOIN polls AS p ON p.question = 'Where should the new gym equipment go?'
LEFT JOIN poll_votes AS existing
    ON existing.poll_id = p.poll_id AND existing.resident_id = r.resident_id
WHERE existing.poll_id IS NULL;

INSERT INTO service_providers (provider_name, phone)
SELECT s.provider_name, s.phone
FROM (
    SELECT 'Suresh Yadav' AS provider_name, '9000000101' AS phone
    UNION ALL SELECT 'Ramesh Singh', '9000000102'
    UNION ALL SELECT 'Kamla Devi', '9000000103'
) AS s
LEFT JOIN service_providers AS existing ON existing.provider_name = s.provider_name
WHERE existing.provider_id IS NULL;

INSERT INTO local_services (provider_id, service_name, category, description, service_area)
SELECT p.provider_id, s.service_name, s.category, s.description, s.service_area
FROM (
    SELECT 'Suresh Yadav' AS provider_name, 'Plumber' AS service_name, 'Plumber' AS category,
        'Fixed a resident''s tap in about ten minutes.' AS description, 'Whole society' AS service_area
    UNION ALL SELECT 'Ramesh Singh', 'Electrician', 'Electrician',
        'Reliable local electrician; resident review noted the price was slightly high.', 'Whole society'
    UNION ALL SELECT 'Kamla Devi', 'Maid', 'Maid', 'Resident-recommended household help.', 'Whole society'
) AS s
JOIN service_providers AS p ON p.provider_name = s.provider_name
LEFT JOIN local_services AS existing
    ON existing.provider_id = p.provider_id AND existing.service_name = s.service_name
WHERE existing.service_id IS NULL;

INSERT INTO visitors (resident_id, visitor_name, purpose, expected_at, checked_in_at, checked_out_at, status)
SELECT r.resident_id, s.visitor_name, s.purpose, s.expected_at, s.checked_in_at, s.checked_out_at, s.status
FROM residents AS r
JOIN (
    SELECT 'A-101' AS house_number, 'Swiggy delivery' AS visitor_name, 'Food delivery' AS purpose,
        '2026-11-23 20:42:00' AS expected_at, '2026-11-23 20:42:00' AS checked_in_at,
        '2026-11-23 20:55:00' AS checked_out_at, 'CHECKED_OUT' AS status
    UNION ALL SELECT 'B-204', 'Mr. Kapoor (guest)', 'Family visit',
        '2026-11-23 18:10:00', '2026-11-23 18:10:00', NULL, 'CHECKED_IN'
) AS s ON s.house_number = r.house_number
LEFT JOIN visitors AS existing
    ON existing.resident_id = r.resident_id AND existing.visitor_name = s.visitor_name
WHERE existing.visitor_id IS NULL;

INSERT INTO deliveries (resident_id, courier_name, tracking_number, description, received_at, collected_at, status)
SELECT r.resident_id, s.courier_name, s.tracking_number, s.description, s.received_at, s.collected_at, s.status
FROM residents AS r
JOIN (
    SELECT 'A-101' AS house_number, 'Swiggy' AS courier_name, 'SW-101' AS tracking_number,
        'Food delivery' AS description, '2026-11-23 20:42:00' AS received_at,
        '2026-11-23 20:55:00' AS collected_at, 'COLLECTED' AS status
    UNION ALL SELECT 'B-204', 'Amazon', 'AMZ-204-01', 'Small parcel', '2026-11-23 19:00:00', NULL, 'RECEIVED'
    UNION ALL SELECT 'C-305', 'BlueDart', 'BD-305-02', 'Pet supplies', NULL, NULL, 'EXPECTED'
) AS s ON s.house_number = r.house_number
LEFT JOIN deliveries AS existing ON existing.tracking_number = s.tracking_number
WHERE existing.delivery_id IS NULL;

INSERT INTO lost_found_items (reported_by, claimed_by, item_type, item_name, description, location, reported_at, status)
SELECT r.resident_id, NULL, s.item_type, s.item_name, s.description, s.location, s.reported_at, s.status
FROM residents AS r
JOIN (
    SELECT 'C-305' AS house_number, 'FOUND' AS item_type, 'Keys' AS item_name,
        'A bunch of keys with a red keychain.' AS description, 'Near Block C lift' AS location,
        '2026-11-23 09:00:00' AS reported_at, 'OPEN' AS status
    UNION ALL SELECT 'A-101', 'LOST', 'Mochi the cat', 'Small brown cat, answers to Mochi.',
        'Block A garden', '2026-11-22 09:00:00', 'OPEN'
) AS s ON s.house_number = r.house_number
LEFT JOIN lost_found_items AS existing
    ON existing.item_name = s.item_name AND existing.location = s.location
WHERE existing.item_id IS NULL;

INSERT INTO marketplace_listings (seller_id, title, description, category, price, status, posted_at)
SELECT r.resident_id, s.title, s.description, s.category, s.price, s.status, s.posted_at
FROM residents AS r
JOIN (
    SELECT 'B-204' AS house_number, 'Study table' AS title,
        'Condition: Good. Listed by the resident in B-204.' AS description,
        'Furniture' AS category, 1500.00 AS price, 'AVAILABLE' AS status, '2026-11-21 09:00:00' AS posted_at
    UNION ALL SELECT 'A-101', 'Bookshelf', 'Condition: Fair. Listed by the resident in A-101.',
        'Furniture', 800.00, 'AVAILABLE', '2026-11-18 09:00:00'
) AS s ON s.house_number = r.house_number
LEFT JOIN marketplace_listings AS existing
    ON existing.seller_id = r.resident_id AND existing.title = s.title
WHERE existing.listing_id IS NULL;

INSERT INTO community_help_requests (requester_id, volunteer_id, title, description, category, needed_by, status)
SELECT requester.resident_id, volunteer.resident_id, s.title, s.description, s.category, s.needed_by, s.status
FROM (
    SELECT 'C-305' AS requester_unit, 'A-101' AS volunteer_unit,
        'O+ blood donor needed urgently' AS title,
        'Please contact the family in C-305 if you can donate.' AS description,
        'HEALTH' AS category, '2026-11-24 08:00:00' AS needed_by, 'ASSIGNED' AS status
    UNION ALL SELECT 'B-204', NULL, 'Can someone lend a drill machine?',
        'Looking to borrow a drill for a short household repair.', 'TOOLS', NULL, 'OPEN'
) AS s
JOIN residents AS requester ON requester.house_number = s.requester_unit
LEFT JOIN residents AS volunteer ON volunteer.house_number = s.volunteer_unit
LEFT JOIN community_help_requests AS existing
    ON existing.requester_id = requester.resident_id AND existing.title = s.title
WHERE existing.help_request_id IS NULL;

INSERT INTO pets (owner_id, pet_name, species, breed, notes)
SELECT r.resident_id, s.pet_name, s.species, s.breed, s.notes
FROM residents AS r
JOIN (
    SELECT 'Mochi' AS pet_name, 'Cat' AS species, 'Domestic shorthair' AS breed, 'Small brown cat.' AS notes
    UNION ALL SELECT 'Bruno', 'Dog', 'Labrador', 'Friendly family dog.'
) AS s
LEFT JOIN pets AS existing
    ON existing.owner_id = r.resident_id AND existing.pet_name = s.pet_name
WHERE r.house_number = 'A-101' AND existing.pet_id IS NULL;

INSERT INTO pet_posts (author_id, pet_id, post_text, posted_at)
SELECT author.resident_id, pet.pet_id, s.post_text, s.posted_at
FROM (
    SELECT 'A-101' AS author_unit, 'A-101' AS pet_owner_unit, 'Bruno' AS pet_name,
        'Looking for an evening dog walker. For a friendly Labrador, 6-7 PM daily.' AS post_text,
        '2026-11-20 09:00:00' AS posted_at
    UNION ALL SELECT 'C-305', 'A-101', 'Mochi',
        'Dr. Anand''s clinic is great with nervous pets and is open until 9 PM.', '2026-11-16 09:00:00'
) AS s
JOIN residents AS author ON author.house_number = s.author_unit
JOIN residents AS pet_owner ON pet_owner.house_number = s.pet_owner_unit
JOIN pets AS pet ON pet.owner_id = pet_owner.resident_id AND pet.pet_name = s.pet_name
LEFT JOIN pet_posts AS existing ON existing.post_text = s.post_text
WHERE existing.post_id IS NULL;

INSERT INTO safety_reports (resident_id, category, description, location, priority, status, reported_at, resolved_at)
SELECT r.resident_id, s.category, s.description, s.location, s.priority, s.status, s.reported_at, s.resolved_at
FROM residents AS r
JOIN (
    SELECT 'B-204' AS house_number, 'Lighting' AS category,
        'The light has been out for a week and the stairwell is dark at night.' AS description,
        'Block B stairwell' AS location, 'NORMAL' AS priority, 'OPEN' AS status,
        '2026-11-19 09:00:00' AS reported_at, NULL AS resolved_at
    UNION ALL SELECT 'C-305', 'Road hazard',
        'Open manhole behind Block C; please keep residents away until it is secured.',
        'Behind Block C', 'URGENT', 'INVESTIGATING', '2026-11-21 09:00:00', NULL
) AS s ON s.house_number = r.house_number
LEFT JOIN safety_reports AS existing ON existing.description = s.description
WHERE existing.report_id IS NULL;
