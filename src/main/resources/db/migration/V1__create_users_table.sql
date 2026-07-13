CREATE TABLE users(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL ,
    email VARCHAR(255) NOT NULL UNIQUE ,
    password VARCHAR(255) NOT NULL ,
    role VARCHAR(30) NOT NULL DEFAULT 'MEMBER',
    membership_number VARCHAR(20) NOT NULL UNIQUE ,
    is_email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT  NOW()

);

CREATE SEQUENCE IF NOT EXISTS membership_sequence_no START WITH 1 INCREMENT BY 1;
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_membership_number ON users(membership_number);