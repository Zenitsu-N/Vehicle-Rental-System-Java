-- schema.sql
-- Table definition for persisting vehicle data in the database.

CREATE TABLE IF NOT EXISTS vehicles (
    vehicle_id TEXT PRIMARY KEY,
    model TEXT NOT NULL,
    base_rate REAL NOT NULL,
    is_available INTEGER NOT NULL DEFAULT 1, -- 1 = available, 0 = rented
    type TEXT NOT NULL -- 'Car' or 'Bike'
);
