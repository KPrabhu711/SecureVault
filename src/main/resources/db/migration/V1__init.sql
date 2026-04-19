CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE students (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users(id),
    student_identifier VARCHAR(100) NOT NULL UNIQUE,
    university_reg_no VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE institutions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users(id),
    institution_code VARCHAR(100) NOT NULL UNIQUE,
    institution_name VARCHAR(255) NOT NULL,
    contact_email VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL,
    public_key TEXT,
    private_key TEXT
);

CREATE TABLE wallets (
    id BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL UNIQUE REFERENCES students(id)
);

CREATE TABLE certificates (
    id BIGSERIAL PRIMARY KEY,
    certificate_id VARCHAR(255) NOT NULL UNIQUE,
    student_name VARCHAR(255) NOT NULL,
    student_identifier VARCHAR(100) NOT NULL,
    course_name VARCHAR(255) NOT NULL,
    institution_name VARCHAR(255) NOT NULL,
    year_of_issue INTEGER NOT NULL,
    issue_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL,
    payload_hash VARCHAR(128) NOT NULL,
    digital_signature TEXT NOT NULL,
    qr_token VARCHAR(255) NOT NULL UNIQUE,
    revoke_reason TEXT,
    revoked_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    student_id BIGINT NOT NULL REFERENCES students(id),
    institution_id BIGINT NOT NULL REFERENCES institutions(id),
    wallet_id BIGINT NOT NULL REFERENCES wallets(id)
);

CREATE INDEX idx_certificate_identifier ON certificates(certificate_id);
CREATE INDEX idx_certificate_student ON certificates(student_identifier);
CREATE INDEX idx_certificate_status ON certificates(status);

CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    actor_email VARCHAR(255) NOT NULL,
    action_type VARCHAR(100) NOT NULL,
    target_type VARCHAR(100) NOT NULL,
    target_id VARCHAR(255) NOT NULL,
    metadata TEXT,
    ip_address VARCHAR(100),
    success BOOLEAN NOT NULL,
    timestamp TIMESTAMP NOT NULL
);

CREATE TABLE verification_logs (
    id BIGSERIAL PRIMARY KEY,
    lookup_value VARCHAR(255) NOT NULL,
    lookup_mode VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    message VARCHAR(500) NOT NULL,
    ip_address VARCHAR(100),
    timestamp TIMESTAMP NOT NULL
);
