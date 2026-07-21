/*-- V1__create_initial_schema.sql
-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    address VARCHAR(500),
    profile_picture VARCHAR(255),
    email_verified BOOLEAN DEFAULT FALSE,
    phone_verified BOOLEAN DEFAULT FALSE,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    last_login TIMESTAMP,
    preferred_language VARCHAR(10) DEFAULT 'en',
    notification_preferences TEXT,
    refresh_token TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP
);

-- User devices table
CREATE TABLE IF NOT EXISTS user_devices (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    device_token VARCHAR(255) NOT NULL,
    device_type VARCHAR(50),
    device_id VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE,
    last_used_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP
);

-- Drivers table
CREATE TABLE IF NOT EXISTS drivers (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users(id),
    driver_license_number VARCHAR(50) NOT NULL UNIQUE,
    license_expiry_date TIMESTAMP NOT NULL,
    license_verified BOOLEAN DEFAULT FALSE,
    verification_status VARCHAR(30) DEFAULT 'PENDING',
    current_latitude DOUBLE PRECISION,
    current_longitude DOUBLE PRECISION,
    last_location_update TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'OFFLINE',
    total_deliveries INT DEFAULT 0,
    total_earnings DOUBLE PRECISION DEFAULT 0.0,
    rating DOUBLE PRECISION DEFAULT 0.0,
    total_ratings INT DEFAULT 0,
    acceptance_rate DOUBLE PRECISION DEFAULT 100.0,
    completion_rate DOUBLE PRECISION DEFAULT 100.0,
    current_booking_id BIGINT,
    last_active_time TIMESTAMP,
    -- Vehicle (embedded)
    vehicle_type VARCHAR(20),
    vehicle_registration VARCHAR(50) UNIQUE,
    vehicle_capacity_kg DOUBLE PRECISION,
    vehicle_length_ft DOUBLE PRECISION,
    vehicle_width_ft DOUBLE PRECISION,
    vehicle_height_ft DOUBLE PRECISION,
    vehicle_fuel_type VARCHAR(20),
    vehicle_insurance_valid_till VARCHAR(50),
    vehicle_fitness_valid_till VARCHAR(50),
    vehicle_model VARCHAR(100),
    vehicle_year INT,
    vehicle_color VARCHAR(50),
    has_ac BOOLEAN DEFAULT FALSE,
    has_gps BOOLEAN DEFAULT TRUE,
    photo_url VARCHAR(255),
    document_verification_docs TEXT,
    background_check_status VARCHAR(30) DEFAULT 'NOT_STARTED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP
);

-- Bookings table
CREATE TABLE IF NOT EXISTS bookings (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    driver_id BIGINT REFERENCES drivers(id),
    goods_description TEXT NOT NULL,
    goods_category VARCHAR(100),
    weight_kg DOUBLE PRECISION,
    quantity INT DEFAULT 1,
    is_fragile BOOLEAN DEFAULT FALSE,
    is_flammable BOOLEAN DEFAULT FALSE,
    requires_cold_storage BOOLEAN DEFAULT FALSE,
    special_instructions TEXT,
    pickup_address TEXT NOT NULL,
    pickup_latitude DOUBLE PRECISION NOT NULL,
    pickup_longitude DOUBLE PRECISION NOT NULL,
    pickup_landmark VARCHAR(255),
    pickup_contact_name VARCHAR(100),
    pickup_contact_phone VARCHAR(20),
    pickup_window_start TIMESTAMP,
    pickup_window_end TIMESTAMP,
    drop_address TEXT NOT NULL,
    drop_latitude DOUBLE PRECISION NOT NULL,
    drop_longitude DOUBLE PRECISION NOT NULL,
    drop_landmark VARCHAR(255),
    drop_contact_name VARCHAR(100),
    drop_contact_phone VARCHAR(20),
    delivery_window_start TIMESTAMP,
    delivery_window_end TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    estimated_distance_km DOUBLE PRECISION,
    estimated_duration_minutes INT,
    estimated_price DOUBLE PRECISION,
    final_price DOUBLE PRECISION,
    distance_traveled_km DOUBLE PRECISION,
    duration_minutes INT,
    actual_pickup_time TIMESTAMP,
    actual_delivery_time TIMESTAMP,
    driver_assigned_at TIMESTAMP,
    driver_arrived_at_pickup TIMESTAMP,
    loading_completed_at TIMESTAMP,
    transit_started_at TIMESTAMP,
    arrived_at_destination_at TIMESTAMP,
    unloading_completed_at TIMESTAMP,
    completed_at TIMESTAMP,
    cancelled_at TIMESTAMP,
    cancellation_reason TEXT,
    cancelled_by VARCHAR(20),
    priority VARCHAR(20) DEFAULT 'NORMAL',
    payment_status VARCHAR(20) DEFAULT 'PENDING',
    payment_method VARCHAR(20),
    otp VARCHAR(10),
    otp_verified BOOLEAN DEFAULT FALSE,
    user_rating INT,
    user_review TEXT,
    driver_rating INT,
    driver_review TEXT,
    tracking_url VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP
);

-- Payments table
CREATE TABLE IF NOT EXISTS payments (
    id BIGSERIAL PRIMARY KEY,
    booking_id BIGINT NOT NULL REFERENCES bookings(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    amount DOUBLE PRECISION NOT NULL,
    tax_amount DOUBLE PRECISION,
    discount_amount DOUBLE PRECISION,
    final_amount DOUBLE PRECISION NOT NULL,
    currency VARCHAR(10) DEFAULT 'INR',
    payment_method VARCHAR(20) NOT NULL,
    payment_gateway VARCHAR(50),
    transaction_id VARCHAR(100) UNIQUE,
    gateway_transaction_id VARCHAR(100),
    gateway_response TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    payment_initiated_at TIMESTAMP,
    payment_completed_at TIMESTAMP,
    refund_reason TEXT,
    refund_processed_at TIMESTAMP,
    receipt_url VARCHAR(255),
    invoice_number VARCHAR(50),
    customer_email VARCHAR(100),
    customer_phone VARCHAR(20),
    billing_address TEXT,
    metadata TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_phone ON users(phone);
CREATE INDEX IF NOT EXISTS idx_users_status ON users(status);
CREATE INDEX IF NOT EXISTS idx_drivers_status ON drivers(status);
CREATE INDEX IF NOT EXISTS idx_drivers_verification ON drivers(verification_status);
CREATE INDEX IF NOT EXISTS idx_bookings_user_id ON bookings(user_id);
CREATE INDEX IF NOT EXISTS idx_bookings_driver_id ON bookings(driver_id);
CREATE INDEX IF NOT EXISTS idx_bookings_status ON bookings(status);
CREATE INDEX IF NOT EXISTS idx_payments_booking_id ON payments(booking_id);
CREATE INDEX IF NOT EXISTS idx_payments_status ON payments(status);
*/