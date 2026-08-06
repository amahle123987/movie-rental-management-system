# Movie Rental Management System

A full-stack Java desktop application for managing a movie rental store — 
built for COMP306 (Database Systems). Features a normalized MySQL schema 
with 15+ entities, three supertype/subtype hierarchies, and a Swing GUI 
supporting full CRUD operations plus three multi-table analytical reports.

## Features
- Full CRUD for Movies, Customers, Staff, and Order/Rental processing
- Three report screens with complex multi-table joins:
  - Top Customers by Total Spend
  - Movies Generating the Most Late-Return Fines
  - Staff Performance (rentals handled, revenue generated)
- Transactional multi-table operations (e.g. Customer+Membership, 
  Staff+role subtype created atomically)
- Stored procedures and triggers for rental processing and automatic 
  late-fee calculation
- Light/dark theme toggle (FlatLaf)

## Tech Stack
Java 17 · Swing · JDBC · MySQL · Maven · FlatLaf

## Setup
1. Run `movie_rental_db_v2.sql` against a fresh MySQL schema
2. Optionally run `test_data.sql` for sample data
3. Copy `src/main/resources/db.properties.example` to `db.properties` 
   and fill in your MySQL credentials
4. Run `MainFrame.java`

## ER Diagram
![ER Diagram](docs/ERD%20Diagram.png)

## Screenshots

**Welcome Screen**
![Welcome Screen](docs/Screenshot%202026-08-07%20002544.png)

**Movie Management**
![Movie Management](docs/Screenshot%202026-08-07%20002613.png)

**Dark Mode**
![Dark Mode](docs/Screenshot%202026-08-07%20002643.png)

**Customer Report**
![Customer Report](docs/Screenshot%202026-08-07%20002712.png)