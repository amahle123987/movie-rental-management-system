-- ============================================================
-- Seed Data Script — populates tables not yet covered by CRUD screens
-- Run AFTER your schema is up to date (movie_rental_db_v2.sql +
-- the staff_id/collection_movie_t ALTERs).
--
-- This script is fully self-contained — it creates its own test
-- customers, memberships, orders, and rentals rather than depending
-- on IDs already in your database, so you can just run it top to bottom.
-- ============================================================

-- ---------- More movies (adds variety for reports) ----------
INSERT INTO movie_t (title, genre, release_year, rating, duration) VALUES
('The Grand Heist', 'Thriller', 2019, 'PG-13', 128),
('Laugh Out Loud', 'Comedy', 2021, 'PG', 97),
('Silent Echoes', 'Horror', 2020, 'R-18', 105),
('Starbound', 'Sci-Fi', 2022, 'PG-13', 142),
('Love in Autumn', 'Romance', 2018, 'PG', 110),
('Crimson Tide Rising', 'Action', 2023, 'PG-16', 134),
('The Last Frontier', 'Documentary', 2017, 'Family', 89),
('Whispers in the Dark', 'Thriller', 2021, 'R-18', 118),
('Paper Dreams', 'Animation', 2020, 'Family', 95),
('The Enchanted Forest', 'Fantasy', 2019, 'PG', 122);

-- ---------- Directors ----------
INSERT INTO director_t (director_id, director_name, director_surname, country_of_birth, dob) VALUES
('D0000001', 'Marcus', 'Reyes', 'United States of America', '1975-03-14'),
('D0000002', 'Elena', 'Novak', 'Poland', '1980-11-02'),
('D0000003', 'Sipho', 'Dlamini', 'South Africa', '1972-06-25'),
('D0000004', 'Aiko', 'Tanaka', 'Japan', '1985-09-19');

-- ---------- Movie <-> Director (many-to-many) ----------
INSERT INTO movie_director_t (title, director_id) VALUES
('The Grand Heist', 'D0000001'),
('The Grand Heist', 'D0000002'),  -- co-directed, demonstrates the M:N relationship
('Laugh Out Loud', 'D0000003'),
('Silent Echoes', 'D0000004'),
('Starbound', 'D0000001'),
('Love in Autumn', 'D0000002');

-- ---------- Formats + subtypes ----------
INSERT INTO format_t (format_id, format_type, avaliability_status, title) VALUES
('FM000001', 'Physical', TRUE, 'The Grand Heist'),
('FM000002', 'Digital', TRUE, 'The Grand Heist'),
('FM000003', 'Physical', TRUE, 'Laugh Out Loud'),
('FM000004', 'Digital', TRUE, 'Silent Echoes'),
('FM000005', 'Physical', TRUE, 'Starbound'),
('FM000006', 'Digital', TRUE, 'Love in Autumn');

INSERT INTO physical_t (format_id, Height, Length, Capacity) VALUES
('FM000001', 19.00, 13.50, 'Single Disc'),
('FM000003', 19.00, 13.50, 'Single Disc'),
('FM000005', 19.00, 13.50, 'Double Disc');

INSERT INTO digital_t (format_id, ResolutionType) VALUES
('FM000002', '4K'),
('FM000004', '1080p'),
('FM000006', '1080p');

-- ---------- Suppliers ----------
INSERT INTO supplier_t (supplier_id, supplier_name, supplier_surname, supplier_contact_number, supplier_email) VALUES
('SP000001', 'Nomvula', 'Khumalo', '0837654321', 'nomvula.k@moviesupply.co.za'),
('SP000002', 'James', 'Whitfield', '0219876543', 'james.w@filmdist.com'),
('SP000003', 'Priya', 'Naidoo', '0315551234', 'priya.n@cinemasource.co.za');

-- ---------- Additional customers + memberships ----------
-- (raw INSERTs here since seed data bypasses the app's transaction logic —
-- each customer needs its matching membership row inserted manually)
INSERT INTO customer_t (customer_id, customer_name, customer_surname, customer_id_number, customer_gender, customer_email, dob) VALUES
('C0000010', 'Thandiwe', 'Mokoena', '9803015678083', 'Female', 'thandiwe.m@email.com', '1998-03-01'),
('C0000011', 'Ryan', 'Fischer', '9506124567082', 'Male', 'ryan.f@email.com', '1995-06-12'),
('C0000012', 'Aisha', 'Patel', '0002289876081', 'Female', 'aisha.p@email.com', '2000-02-28'),
('C0000013', 'Michael', 'Botha', '9111086543082', 'Male', 'michael.b@email.com', '1991-11-08'),
('C0000014', 'Zanele', 'Ngcobo', '9704226543081', 'Female', 'zanele.n@email.com', '1997-04-22'),
('C0000015', 'David', 'Coetzee', '8807156543080', 'Male', 'david.c@email.com', '1988-07-15');

INSERT INTO membership_t (membership_id, customer_id) VALUES
('M-C0000010', 'C0000010'),
('M-C0000011', 'C0000011'),
('M-C0000012', 'C0000012'),
('M-C0000013', 'C0000013'),
('M-C0000014', 'C0000014'),
('M-C0000015', 'C0000015');

-- ---------- Collections + collection_movie_t ----------
INSERT INTO collection_t (collection_id, collection_name, customer_id) VALUES
('CL000001', 'Weekend Watchlist', 'C0000010'),
('CL000002', 'Date Night Picks', 'C0000011');

INSERT INTO collection_movie_t (collection_id, title) VALUES
('CL000001', 'The Grand Heist'),
('CL000001', 'Starbound'),
('CL000002', 'Love in Autumn'),
('CL000002', 'Laugh Out Loud');

-- ---------- Promotions ----------
INSERT INTO promotion_t (promotion_id, date_started, date_ended, discount_percentage, discount_price) VALUES
('PR000001', '2026-06-01', '2026-06-30', 0.20, 7.99),
('PR000002', '2026-07-01', '2026-07-15', 0.15, 8.49);

-- ---------- Staff (one per subtype, so the hierarchy is represented) ----------
INSERT INTO staff_t (staff_id, staff_name, staff_surname, role, hire_date) VALUES
('SF000010', 'Lindiwe', 'Zulu', 'Cashier', '2023-04-10'),
('SF000011', 'Connor', 'Blake', 'Manager', '2021-01-15'),
('SF000012', 'Naledi', 'Mahlangu', 'Supporter', '2024-02-20'),
('SF000013', 'Kabelo', 'Mokwena', 'Supporter', '2024-05-11'),
('SF000014', 'Chloe', 'van der Merwe', 'Supporter', '2023-09-03'),
('SF000015', 'Sibusiso', 'Ndlovu', 'Cashier', '2022-08-19');

INSERT INTO cashier_t (staff_id, cashier_number) VALUES
('SF000010', 4),
('SF000015', 7);

INSERT INTO manager_t (staff_id, manager_id, department) VALUES
('SF000011', 'MG001', 'Store Operations');

INSERT INTO supporter_t (staff_id, avaliability) VALUES
('SF000012', TRUE),
('SF000013', TRUE),
('SF000014', FALSE);

-- ============================================================
-- Self-contained test rentals (so this script doesn't depend on
-- rental IDs already in your database). Each is now linked to one of
-- the staff members above, so Staff Performance has real data to show.
-- ============================================================

INSERT INTO order_t (order_id, title, membership_id, quantity, price, order_status) VALUES
('OSEED001', 'The Grand Heist', 'M-C0000010', 1, 12.50, 'Completed'),
('OSEED002', 'Silent Echoes', 'M-C0000011', 1, 18.75, 'Completed'),
('OSEED003', 'Starbound', 'M-C0000012', 1, 15.00, 'Completed'),
('OSEED004', 'Crimson Tide Rising', 'M-C0000013', 1, 14.00, 'Completed'),
('OSEED005', 'Whispers in the Dark', 'M-C0000014', 1, 16.50, 'Completed'),
('OSEED006', 'Paper Dreams', 'M-C0000015', 1, 10.00, 'Completed'),
('OSEED007', 'The Enchanted Forest', 'M-C0000013', 1, 13.25, 'Completed');

INSERT INTO rental_t (rental_id, order_id, due_date, title, rental_status, staff_id) VALUES
('RS001', 'OSEED001', CURDATE(), 'The Grand Heist', 'Returned', 'SF000010'),
('RS002', 'OSEED002', CURDATE(), 'Silent Echoes', 'Returned', 'SF000011'),
('RS003', 'OSEED003', CURDATE(), 'Starbound', 'Returned', 'SF000012'),
-- Overdue: due_date is in the past and the rental was never returned
('RS004', 'OSEED004', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'Crimson Tide Rising', 'Overdue', 'SF000013'),
('RS005', 'OSEED005', DATE_SUB(CURDATE(), INTERVAL 12 DAY), 'Whispers in the Dark', 'Overdue', 'SF000015'),
-- Active: due_date is in the future, currently checked out
('RS006', 'OSEED006', DATE_ADD(CURDATE(), INTERVAL 4 DAY), 'Paper Dreams', 'Active', 'SF000014'),
('RS007', 'OSEED007', DATE_ADD(CURDATE(), INTERVAL 7 DAY), 'The Enchanted Forest', 'Active', 'SF000010');

-- ---------- A normal (on-time) return + review ----------
INSERT INTO return_t (return_id, rental_id, description, return_condition) VALUES
('RT000010', 'RS001', 'Returned in good condition', 'Good');

INSERT INTO review_t (review_id, rating, return_id) VALUES
('RV000001', 5, 'RT000010');

-- ---------- A damaged return + damage fee ----------
-- fine_t.rental_id links the fine back to the rental it came from
INSERT INTO fine_t (fine_id, description, amount, rental_id) VALUES
('FN000001', 'Disc damaged on return', 25.00, 'RS002');

INSERT INTO damage_fee_t (damage_fee_id, fine_id, repair_amount) VALUES
('DM000001', 'FN000001', 25.00);

INSERT INTO return_t (return_id, rental_id, description, return_condition) VALUES
('RT000011', 'RS002', 'Disc had visible scratches', 'Poor');

-- ---------- A lost movie fee ----------
INSERT INTO fine_t (fine_id, description, amount, rental_id) VALUES
('FN000002', 'Movie reported lost by customer', 45.00, 'RS003');

INSERT INTO lost_movie_fee_t (lost_movie_fee_id, fine_id, title, cost_of_replacement) VALUES
('LM000001', 'FN000002', 'Starbound', 45.00);

-- ---------- A couple more completed payments (helps Report 1 look richer) ----------
INSERT INTO payment_t (payment_id, amount, payment_method, payment_status, rental_id) VALUES
('P0000010', 12.50, 'Debit Card', 'Completed', 'RS001'),
('P0000011', 18.75, 'Cash', 'Completed', 'RS002'),
('P0000012', 15.00, 'Credit Card', 'Completed', 'RS003');
