-- Smart Parking Lot logical schema

CREATE TABLE floors (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    floor_no INT NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE parking_spots (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    spot_code VARCHAR(32) NOT NULL UNIQUE,
    floor_id BIGINT NOT NULL REFERENCES floors(id),
    spot_type VARCHAR(16) NOT NULL CHECK (spot_type IN ('MOTORCYCLE', 'CAR', 'BUS')),
    status VARCHAR(16) NOT NULL CHECK (status IN ('AVAILABLE', 'OCCUPIED')),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_parking_spots_floor_type_status
    ON parking_spots(floor_id, spot_type, status);

CREATE TABLE rate_card (
    vehicle_type VARCHAR(16) PRIMARY KEY CHECK (vehicle_type IN ('MOTORCYCLE', 'CAR', 'BUS')),
    hourly_rate DECIMAL(10,2) NOT NULL,
    grace_minutes INT NOT NULL DEFAULT 0,
    minimum_billable_hours INT NOT NULL DEFAULT 1
);

CREATE TABLE parking_tickets (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    ticket_ref UUID NOT NULL UNIQUE,
    vehicle_plate VARCHAR(20) NOT NULL,
    vehicle_type VARCHAR(16) NOT NULL CHECK (vehicle_type IN ('MOTORCYCLE', 'CAR', 'BUS')),
    spot_id BIGINT NOT NULL REFERENCES parking_spots(id),
    entry_time TIMESTAMP NOT NULL,
    exit_time TIMESTAMP,
    billed_minutes BIGINT,
    amount DECIMAL(10,2),
    status VARCHAR(16) NOT NULL CHECK (status IN ('ACTIVE', 'CLOSED')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_parking_tickets_status_entry
    ON parking_tickets(status, entry_time);
