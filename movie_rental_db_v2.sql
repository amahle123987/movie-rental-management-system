-- ============================================================
-- Movie Rental Management System - Database Schema (v2)
-- Corrections applied:
--   [FIX 1] director_t: added director_id PK
--   [FIX 2] supporter_t: removed duplicate staff_id column
--   [FIX 3] payment_t: amount widened to DECIMAL(6,2)
--   [FIX 4] order_t: membership_id widened to VARCHAR(10) to match FK parent
--   [FIX 5] new_rental procedure: now actually inserts into rental_t
--   [FIX 6] movie_t <-> director_t: many-to-many via movie_director_t junction table
--   [FIX 7] customer_t: added dob column
--   [FIX 8] order_t: added price column
-- ============================================================

CREATE TABLE movie_t(
	title VARCHAR(50) NOT NULL,
	genre VARCHAR(15) CHECK(genre IN('Action', 'Comedy', 'Drama', 'Horror', 'Sci-Fi', 'Romance', 'Thriller', 'Documentary', 'Animation', 'Fantasy')),
	release_year YEAR,
	rating VARCHAR(10) DEFAULT 'PG' CHECK(rating IN ('Family', 'PG', 'PG-13', 'PG-16', 'R-18')),
	duration INT CHECK(duration BETWEEN 1 AND 240),
	PRIMARY KEY(title)
);
DESCRIBE movie_t;

-- [FIX 1] director_t now has its own PK and no longer holds a direct FK to movie_t
-- (the M:N relationship with movies is handled by movie_director_t below)
CREATE TABLE director_t(
	director_id VARCHAR(8) NOT NULL,
	director_name VARCHAR(50) NOT NULL,
	director_surname VARCHAR(50) NOT NULL,
	country_of_birth VARCHAR(50) DEFAULT 'United States of America',
	dob DATE,
	PRIMARY KEY(director_id)
);
DESCRIBE director_t;

-- [FIX 6] Junction table implementing the many-to-many relationship
-- between movies and directors
CREATE TABLE movie_director_t(
	title VARCHAR(50) NOT NULL,
	director_id VARCHAR(8) NOT NULL,
	PRIMARY KEY(title, director_id),
	FOREIGN KEY(title) REFERENCES movie_t(title) ON DELETE CASCADE,
	FOREIGN KEY(director_id) REFERENCES director_t(director_id) ON DELETE CASCADE
);
DESCRIBE movie_director_t;

-- [FIX 7] Added dob to match business scenario narrative
CREATE TABLE customer_t(
	customer_id VARCHAR(8) NOT NULL,
	customer_name VARCHAR(25) NOT NULL,
	customer_surname VARCHAR(25) NOT NULL,
	customer_id_number VARCHAR(13) UNIQUE,
	customer_gender VARCHAR(6) CHECK(customer_gender IN ('Male', 'Female')),
	customer_email VARCHAR(50) UNIQUE CHECK(customer_email LIKE '%@%.%'),
	dob DATE,
	PRIMARY KEY(customer_id)	
);
DESCRIBE customer_t;

CREATE TABLE membership_t(
	membership_id VARCHAR(10) NOT NULL,
	customer_id VARCHAR(8) NOT NULL,
	date_of_membership DATE DEFAULT (CURRENT_DATE),
	time_of_membership TIME DEFAULT (CURRENT_TIME),
	PRIMARY KEY(membership_id),
	FOREIGN KEY(customer_id) REFERENCES customer_t(customer_id) ON DELETE CASCADE
);
DESCRIBE membership_t;

-- [FIX 4] membership_id widened to VARCHAR(10) to match membership_t
-- [FIX 8] Added price column per business scenario narrative
CREATE TABLE order_t(
	order_id VARCHAR(10) NOT NULL,
	date_of_order DATE DEFAULT (CURRENT_DATE),
	time_of_order TIME DEFAULT (CURRENT_TIME),
	title VARCHAR(50) NOT NULL,
	membership_id VARCHAR(10) NOT NULL,
	quantity INT NOT NULL DEFAULT 1,
	price DECIMAL(6,2) CHECK(price >= 0),
	order_status VARCHAR(15) DEFAULT 'Pending' CHECK(order_status IN ('Pending', 'Completed', 'Cancelled')),
	PRIMARY KEY(order_id),
	FOREIGN KEY(title) REFERENCES movie_t(title),
	FOREIGN KEY(membership_id) REFERENCES membership_t(membership_id) ON DELETE CASCADE
);
DESCRIBE order_t;

-- [FIX 10] Added staff_id so reports can track which staff member handled each rental
CREATE TABLE rental_t(
	rental_id VARCHAR(5) NOT NULL,
	date_of_rental DATE DEFAULT (CURRENT_DATE),
	time_of_rental TIME DEFAULT (CURRENT_TIME),
	order_id VARCHAR(10) NOT NULL,
	due_date DATE NOT NULL,
	title VARCHAR(50) NOT NULL,
	rental_status VARCHAR(15) DEFAULT 'Active' CHECK(rental_status IN ('Active', 'Returned', 'Overdue')),
	staff_id VARCHAR(8),
	PRIMARY KEY(rental_id),
	FOREIGN KEY(order_id) REFERENCES order_t(order_id) ON DELETE CASCADE,
	FOREIGN KEY(title) REFERENCES movie_t(title),
	FOREIGN KEY(staff_id) REFERENCES staff_t(staff_id)
);
DESCRIBE rental_t;

-- [FIX 3] amount widened to DECIMAL(6,2) — was DECIMAL(3,2), capped at 9.99
CREATE TABLE payment_t(
	payment_id VARCHAR(8) NOT NULL,
	date_of_payment DATE DEFAULT (CURRENT_DATE),
	time_of_payment TIME DEFAULT (CURRENT_TIME),
	amount DECIMAL(6, 2) CHECK(amount > 0),
	payment_method VARCHAR(15) CHECK(payment_method IN ('Credit Card', 'Debit Card', 'Cash')),
	payment_status VARCHAR(15) DEFAULT 'Pending' CHECK(payment_status IN ('Pending', 'Completed', 'Insufficient Funds', 'Refunded')),
	rental_id VARCHAR(5) NOT NULL,
	PRIMARY KEY(payment_id),
	FOREIGN KEY(rental_id) REFERENCES rental_t(rental_id) ON DELETE CASCADE
);
DESCRIBE payment_t;

#FORMAT SUPERTYPE
CREATE TABLE format_t(
	format_id VARCHAR(8) NOT NULL,
	format_type VARCHAR(10) CHECK(format_type IN ('Physical', 'Digital')),
	avaliability_status BOOL DEFAULT TRUE,
	title VARCHAR(50) NOT NULL,
	CONSTRAINT format_t_pk PRIMARY KEY(format_id),
	FOREIGN KEY(title) REFERENCES movie_t(title)
);
DESCRIBE format_t;

#FORMAT SUBTYPE
CREATE TABLE physical_t(
    format_id VARCHAR(8) NOT NULL,
    Height DECIMAL(5,2),
    Length DECIMAL(5,2),
    Capacity VARCHAR(20),
    CONSTRAINT physical_t_pk PRIMARY KEY(format_id),
    CONSTRAINT format_t_fk1 FOREIGN KEY(format_id) REFERENCES format_t(format_id) ON DELETE CASCADE
);
DESCRIBE physical_t;

#FORMAT SUBTYPE
CREATE TABLE digital_t(
	format_id VARCHAR(8) NOT NULL,
    ResolutionType VARCHAR(20) NOT NULL DEFAULT '1080p',
    CONSTRAINT digital_t_pk PRIMARY KEY(format_id),
    CONSTRAINT format_t_fk2 FOREIGN KEY(format_id) REFERENCES format_t(format_id) ON DELETE CASCADE
);
DESCRIBE digital_t;

#STAFF SUPERTYPE
CREATE TABLE staff_t(
	staff_id VARCHAR(8) NOT NULL,
	staff_name VARCHAR(25),
	staff_surname VARCHAR(25),
	role VARCHAR(20) CHECK(role IN ('Manager', 'Cashier', 'Supporter')),
	hire_date DATE DEFAULT (CURRENT_DATE),
	CONSTRAINT staff_t_pk PRIMARY KEY(staff_id)
);
DESCRIBE staff_t;

CREATE TABLE cashier_t(
	staff_id VARCHAR(8) NOT NULL,
	cashier_number INT NOT NULL,
	CONSTRAINT cashier_t_pk PRIMARY KEY(staff_id),
	CONSTRAINT staff_t_fk1 FOREIGN KEY(staff_id) REFERENCES staff_t(staff_id) ON DELETE CASCADE
);
DESCRIBE cashier_t;

#STAFF SUBTYPE
CREATE TABLE manager_t(
	staff_id VARCHAR(8) NOT NULL,
	manager_id VARCHAR(5) NOT NULL,
	department VARCHAR(50) NOT NULL,
	CONSTRAINT manager_t_pk PRIMARY KEY(staff_id),
	CONSTRAINT staff_t_fk2 FOREIGN KEY(staff_id) REFERENCES staff_t(staff_id) ON DELETE CASCADE
);
DESCRIBE manager_t;

-- [FIX 2] removed duplicate staff_id column declaration
#STAFF SUBTYPE
CREATE TABLE supporter_t(
	staff_id VARCHAR(8) NOT NULL,
	avaliability BOOL DEFAULT TRUE,
	CONSTRAINT supporter_t_pk PRIMARY KEY(staff_id),
	CONSTRAINT staff_t_fk3 FOREIGN KEY(staff_id) REFERENCES staff_t(staff_id) ON DELETE CASCADE
);
DESCRIBE supporter_t;

CREATE TABLE supplier_t(
	supplier_id VARCHAR(8) NOT NULL,
	supplier_name VARCHAR(25),
	supplier_surname VARCHAR(25),
	supplier_contact_number VARCHAR(10) CHECK(LENGTH(supplier_contact_number) >= 10),
	supplier_email VARCHAR(50) CHECK(supplier_email LIKE '%@%.%'),
	PRIMARY KEY(supplier_id)
);
DESCRIBE supplier_t;

CREATE TABLE collection_t(
	collection_id VARCHAR(8) NOT NULL,
	collection_name VARCHAR(25),
	collection_date_created DATE DEFAULT (CURRENT_DATE),
	collection_time_created TIME DEFAULT (CURRENT_TIME),
	customer_id VARCHAR(8) NOT NULL,
	PRIMARY KEY(collection_id),
	FOREIGN KEY(customer_id) REFERENCES customer_t(customer_id) ON DELETE CASCADE
);
DESCRIBE collection_t;

-- [FIX 12] Junction table implementing the many-to-many relationship
-- between collections and movies (was missing entirely — collection_t had
-- no way to record which movies it contains)
CREATE TABLE collection_movie_t(
	collection_id VARCHAR(8) NOT NULL,
	title VARCHAR(50) NOT NULL,
	PRIMARY KEY(collection_id, title),
	FOREIGN KEY(collection_id) REFERENCES collection_t(collection_id) ON DELETE CASCADE,
	FOREIGN KEY(title) REFERENCES movie_t(title)
);
DESCRIBE collection_movie_t;

CREATE TABLE return_t(
	return_id VARCHAR(8) NOT NULL,
	return_date DATE DEFAULT (CURRENT_DATE),
	return_time TIME DEFAULT (CURRENT_TIME),
	description VARCHAR(100),
	rental_id VARCHAR(5) NOT NULL,
	return_condition VARCHAR(10) DEFAULT 'Good' CHECK(return_condition IN ('Good', 'Fair', 'Poor')),
	PRIMARY KEY(return_id),
	FOREIGN KEY(rental_id) REFERENCES rental_t(rental_id) ON DELETE CASCADE
);
DESCRIBE return_t;

CREATE TABLE review_t(
	review_id VARCHAR(8) NOT NULL,
	review_date DATE DEFAULT (CURRENT_DATE),
	review_time TIME DEFAULT (CURRENT_TIME),
	rating INT NOT NULL CHECK(rating BETWEEN 1 AND 5),
	return_id VARCHAR(8) NOT NULL,
	PRIMARY KEY(review_id),
	FOREIGN KEY(return_id) REFERENCES return_t(return_id) ON DELETE CASCADE
);
DESCRIBE review_t;

CREATE TABLE promotion_t(
	promotion_id VARCHAR(8) NOT NULL,
	date_started DATE DEFAULT (CURRENT_DATE),
	date_ended DATE,
	discount_percentage DECIMAL(3, 2) CHECK(discount_percentage BETWEEN 0 AND 1),
	discount_price DECIMAL(6, 2) CHECK(discount_price >= 0),
	PRIMARY KEY(promotion_id),
	CONSTRAINT chk_promotion_dates CHECK (date_ended > date_started)
);
DESCRIBE promotion_t;

#FINE SUPERTYPE
CREATE TABLE fine_t(
	fine_id VARCHAR(8) NOT NULL,
	fine_date DATE DEFAULT (CURRENT_DATE),
	fine_time TIME DEFAULT (CURRENT_TIME),
	description VARCHAR(100),
	amount DECIMAL(6, 2) NOT NULL CHECK(amount > 0),
	rental_id VARCHAR(5),
	CONSTRAINT fine_t_pk PRIMARY KEY(fine_id),
	FOREIGN KEY(rental_id) REFERENCES rental_t(rental_id) ON DELETE CASCADE
);
DESCRIBE fine_t;

#FINE SUBTYPE
CREATE TABLE late_return_fee_t (
    late_fee_id VARCHAR(8) NOT NULL,
    fine_id VARCHAR(8) NOT NULL,
    days_overdue INT NOT NULL,
    CONSTRAINT late_return_fee_t_pk PRIMARY KEY(fine_id),
    CONSTRAINT fine_t_fk1 FOREIGN KEY(fine_id) REFERENCES fine_t(fine_id) ON DELETE CASCADE
);
DESCRIBE late_return_fee_t;

#FINE SUBTYPE
CREATE TABLE damage_fee_t (
    damage_fee_id VARCHAR(8) NOT NULL,
    fine_id VARCHAR(8) NOT NULL,
    repair_amount DECIMAL(10,2) NOT NULL,
    CONSTRAINT damage_fee_t_pk PRIMARY KEY(fine_id),
    CONSTRAINT fine_t_fk2 FOREIGN KEY (fine_id) REFERENCES fine_t(fine_id) ON DELETE CASCADE
);
DESCRIBE damage_fee_t;

#FINE SUBTYPE
CREATE TABLE lost_movie_fee_t (
    lost_movie_fee_id VARCHAR(8) NOT NULL,
    fine_id VARCHAR(8) NOT NULL,
    title VARCHAR(50) NOT NULL,
    date_lost DATE NOT NULL DEFAULT (CURRENT_DATE),
    cost_of_replacement DECIMAL(10,2) NOT NULL,
    CONSTRAINT lost_movie_fee_t_pk PRIMARY KEY(fine_id),
    CONSTRAINT fine_t_fk3 FOREIGN KEY (fine_id) REFERENCES fine_t(fine_id) ON DELETE CASCADE,
    FOREIGN KEY (title) REFERENCES movie_t(title)
);
DESCRIBE lost_movie_fee_t;

-- ============================================================
-- STORED PROCEDURES
-- ============================================================

#1. PROCEDURE TO ADD A MOVIE
DELIMITER //
CREATE PROCEDURE add_movie_procedure(
    IN p_title VARCHAR(50),
    IN p_genre VARCHAR(15),
    IN p_release_year YEAR
)
BEGIN
    INSERT INTO movie_t (title, genre, release_year)
    VALUES (p_title, p_genre, p_release_year);
END //
DELIMITER ;

-- [FIX 5] Procedure now actually creates the rental record and returns the
-- generated due date. rental_id is passed in from Java (matches the pattern
-- used for all other IDs in this schema, which are not auto-increment).
#2. PROCESSING A MOVIE RENTAL
DELIMITER //
CREATE PROCEDURE new_rental(
	IN p_order_id VARCHAR(10),
	IN p_title VARCHAR(50),
	IN p_membership_id VARCHAR(10),
	IN p_quantity INT,
	IN p_price DECIMAL(6,2),
	IN p_rental_id VARCHAR(5),
	IN p_staff_id VARCHAR(8)
)
BEGIN
	DECLARE v_due_date DATE;
	SET v_due_date = DATE_ADD((CURRENT_DATE), INTERVAL 7 DAY);

	INSERT INTO order_t (order_id, title, membership_id, quantity, price)
	VALUES (p_order_id, p_title, p_membership_id, p_quantity, p_price);

	INSERT INTO rental_t (rental_id, order_id, due_date, title, staff_id)
	VALUES (p_rental_id, p_order_id, v_due_date, p_title, p_staff_id);

	SELECT CONCAT('Rental ', p_rental_id, ' successfully processed!') AS message;
END //
DELIMITER ;

-- ============================================================
-- TRIGGERS
-- ============================================================

#1. TRIGGER TO UPDATE RENTAL STATUS WHEN RETURN IS MADE
DELIMITER //
CREATE TRIGGER update_rental_status
AFTER INSERT ON return_t
FOR EACH ROW
BEGIN
	UPDATE rental_t
	SET rental_status = 'Returned'
	WHERE rental_id = NEW.rental_id;

	UPDATE format_t
	SET avaliability_status = TRUE
	WHERE title = (SELECT title FROM rental_t WHERE rental_id = NEW.rental_id);
END //
DELIMITER ;

#2. TRIGGER TO FINE LATE RETURNS
CREATE TABLE auto_late_fine_log(
	log_id INT AUTO_INCREMENT PRIMARY KEY,
	return_id VARCHAR(8),
	late_fine_date DATE DEFAULT (CURRENT_DATE),
	late_fine_time TIME DEFAULT (CURRENT_TIME)
);

-- [FIX 11] Trigger now also inserts into late_return_fee_t so the fine's
-- days_overdue subtype data actually exists (previously only fine_t was
-- populated, leaving late_return_fee_t empty and breaking any report that
-- joins through it).
DELIMITER //
CREATE TRIGGER late_return_fee_insert
AFTER INSERT ON return_t
FOR EACH ROW
BEGIN
	DECLARE rental_date DATE;
	DECLARE v_fine_id VARCHAR(8);
	DECLARE v_days_overdue INT;

	SELECT date_of_rental INTO rental_date FROM rental_t WHERE rental_id = NEW.rental_id;
	SET v_days_overdue = DATEDIFF(NEW.return_date, rental_date);

	IF v_days_overdue > 7 THEN
		SET v_fine_id = CONCAT('F', LPAD(FLOOR(RAND()*10000000), 7, '0'));

		INSERT INTO fine_t(fine_id, fine_date, fine_time, description, amount, rental_id)
		VALUES(v_fine_id, CURDATE(), CURTIME(),
		       CONCAT('LATE RETURN FOR RENTAL ', NEW.rental_id), 50.00, NEW.rental_id);

		INSERT INTO late_return_fee_t(late_fee_id, fine_id, days_overdue)
		VALUES(CONCAT('L', LPAD(FLOOR(RAND()*10000000), 7, '0')), v_fine_id, v_days_overdue);

		INSERT INTO auto_late_fine_log(return_id) VALUES(NEW.return_id);
	END IF;
END //
DELIMITER ;