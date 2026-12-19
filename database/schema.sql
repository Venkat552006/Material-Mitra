-- ReLoop Market (Material-Mitra) - MySQL / MariaDB schema
-- The backend uses Hibernate ddl-auto=update, so this file is for a clean
-- manual setup or reference. Safe to run on an empty database.

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255),
    email VARCHAR(255),
    password VARCHAR(255),
    role VARCHAR(255) DEFAULT 'SUPPLIER',
    created_at DATETIME(6),
    PRIMARY KEY (id),
    UNIQUE KEY uq_users_email (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS business_profiles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    organization_name VARCHAR(255),
    business_type VARCHAR(255),
    service_area VARCHAR(255),
    contact_phone VARCHAR(255),
    verification_status VARCHAR(255) DEFAULT 'PENDING',
    created_at DATETIME(6),
    updated_at DATETIME(6),
    PRIMARY KEY (id),
    UNIQUE KEY uq_business_profiles_user (user_id),
    CONSTRAINT fk_business_profiles_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS materials (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255),
    description VARCHAR(1000),
    category VARCHAR(255),
    type VARCHAR(255),
    price DOUBLE,
    quantity INT,
    available_quantity INT,
    reserved_quantity INT DEFAULT 0,
    unit VARCHAR(255) DEFAULT 'units',
    material_condition VARCHAR(255),
    composition VARCHAR(300),
    dimensions VARCHAR(120),
    pickup_window VARCHAR(255),
    location VARCHAR(200),
    image_url VARCHAR(1000),
    status VARCHAR(255) DEFAULT 'ACTIVE',
    user_id BIGINT NOT NULL,
    created_at DATETIME(6),
    updated_at DATETIME(6),
    PRIMARY KEY (id),
    KEY idx_materials_user (user_id),
    KEY idx_materials_category (category),
    KEY idx_materials_status (status),
    KEY idx_materials_created (created_at),
    CONSTRAINT fk_materials_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS exchange_requests (
    id BIGINT NOT NULL AUTO_INCREMENT,
    listing_id BIGINT NOT NULL,
    buyer_id BIGINT NOT NULL,
    requested_qty INT NOT NULL,
    proposed_terms VARCHAR(1000),
    status VARCHAR(255) DEFAULT 'PENDING',
    counter_qty INT,
    counter_terms VARCHAR(1000),
    supplier_note VARCHAR(500),
    created_at DATETIME(6),
    updated_at DATETIME(6),
    PRIMARY KEY (id),
    KEY idx_requests_listing (listing_id),
    KEY idx_requests_buyer (buyer_id),
    KEY idx_requests_status (status),
    CONSTRAINT fk_requests_listing FOREIGN KEY (listing_id) REFERENCES materials (id),
    CONSTRAINT fk_requests_buyer FOREIGN KEY (buyer_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS request_events (
    id BIGINT NOT NULL AUTO_INCREMENT,
    request_id BIGINT NOT NULL,
    actor_id BIGINT,
    action VARCHAR(255),
    quantity INT,
    terms VARCHAR(1000),
    note VARCHAR(500),
    created_at DATETIME(6),
    PRIMARY KEY (id),
    KEY idx_request_events_request (request_id),
    CONSTRAINT fk_request_events_request FOREIGN KEY (request_id) REFERENCES exchange_requests (id),
    CONSTRAINT fk_request_events_actor FOREIGN KEY (actor_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS exchanges (
    id BIGINT NOT NULL AUTO_INCREMENT,
    request_id BIGINT NOT NULL,
    listing_id BIGINT NOT NULL,
    buyer_id BIGINT NOT NULL,
    supplier_id BIGINT NOT NULL,
    agreed_qty INT NOT NULL,
    pickup_slot VARCHAR(255),
    status VARCHAR(255) DEFAULT 'SCHEDULED',
    supplier_confirmed BIT DEFAULT 0,
    buyer_confirmed BIT DEFAULT 0,
    supplier_qty INT,
    buyer_qty INT,
    created_at DATETIME(6),
    updated_at DATETIME(6),
    PRIMARY KEY (id),
    UNIQUE KEY uq_exchanges_request (request_id),
    KEY idx_exchanges_listing (listing_id),
    KEY idx_exchanges_buyer (buyer_id),
    KEY idx_exchanges_supplier (supplier_id),
    KEY idx_exchanges_status (status),
    CONSTRAINT fk_exchanges_request FOREIGN KEY (request_id) REFERENCES exchange_requests (id),
    CONSTRAINT fk_exchanges_listing FOREIGN KEY (listing_id) REFERENCES materials (id),
    CONSTRAINT fk_exchanges_buyer FOREIGN KEY (buyer_id) REFERENCES users (id),
    CONSTRAINT fk_exchanges_supplier FOREIGN KEY (supplier_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS handover_proofs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    exchange_id BIGINT NOT NULL,
    supplier_qty INT,
    buyer_qty INT,
    final_qty INT,
    proof_url VARCHAR(1000),
    note VARCHAR(1000),
    confirmed_at DATETIME(6),
    verified_by BIGINT,
    verified_at DATETIME(6),
    PRIMARY KEY (id),
    UNIQUE KEY uq_handover_proofs_exchange (exchange_id),
    CONSTRAINT fk_handover_proofs_exchange FOREIGN KEY (exchange_id) REFERENCES exchanges (id),
    CONSTRAINT fk_handover_proofs_verifier FOREIGN KEY (verified_by) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS listing_flags (
    id BIGINT NOT NULL AUTO_INCREMENT,
    listing_id BIGINT NOT NULL,
    reporter_id BIGINT NOT NULL,
    reason VARCHAR(500),
    details VARCHAR(1000),
    status VARCHAR(255) DEFAULT 'OPEN',
    resolution_note VARCHAR(500),
    resolved_by BIGINT,
    created_at DATETIME(6),
    resolved_at DATETIME(6),
    PRIMARY KEY (id),
    KEY idx_flags_listing (listing_id),
    KEY idx_flags_status (status),
    CONSTRAINT fk_flags_listing FOREIGN KEY (listing_id) REFERENCES materials (id),
    CONSTRAINT fk_flags_reporter FOREIGN KEY (reporter_id) REFERENCES users (id),
    CONSTRAINT fk_flags_resolver FOREIGN KEY (resolved_by) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    message VARCHAR(500),
    type VARCHAR(255),
    link VARCHAR(255),
    is_read BIT DEFAULT 0,
    created_at DATETIME(6),
    PRIMARY KEY (id),
    KEY idx_notifications_user (user_id),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS broadcast_requests (
    id BIGINT NOT NULL AUTO_INCREMENT,
    buyer_id BIGINT NOT NULL,
    material_name VARCHAR(120),
    category VARCHAR(255),
    quantity INT,
    unit VARCHAR(30),
    condition_grade VARCHAR(255),
    location VARCHAR(200),
    area_filter VARCHAR(200),
    needed_by DATE,
    note VARCHAR(1000),
    status VARCHAR(255) DEFAULT 'OPEN',
    exchange_id BIGINT,
    created_at DATETIME(6),
    PRIMARY KEY (id),
    KEY idx_broadcast_requests_buyer (buyer_id),
    KEY idx_broadcast_requests_status (status),
    CONSTRAINT fk_broadcast_requests_buyer FOREIGN KEY (buyer_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS broadcast_recipients (
    id BIGINT NOT NULL AUTO_INCREMENT,
    broadcast_request_id BIGINT NOT NULL,
    supplier_id BIGINT NOT NULL,
    status VARCHAR(255) DEFAULT 'SENT',
    quote_quantity INT,
    note VARCHAR(1000),
    responded_at DATETIME(6),
    created_at DATETIME(6),
    PRIMARY KEY (id),
    KEY idx_broadcast_recipients_request (broadcast_request_id),
    KEY idx_broadcast_recipients_supplier (supplier_id),
    CONSTRAINT fk_broadcast_recipients_request FOREIGN KEY (broadcast_request_id) REFERENCES broadcast_requests (id),
    CONSTRAINT fk_broadcast_recipients_supplier FOREIGN KEY (supplier_id) REFERENCES users (id)
) ENGINE=InnoDB;
