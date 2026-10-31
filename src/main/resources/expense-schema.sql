DROP SCHEMA IF EXISTS auth CASCADE;
-- DROP SCHEMA IF EXISTS expense CASCADE;

CREATE SCHEMA auth;
-- CREATE SCHEMA expense;

CREATE TABLE auth.users (
    id VARCHAR(255) PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL
);

CREATE TABLE auth.sessions (
    id VARCHAR(255) PRIMARY KEY,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    user_id VARCHAR(255) NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE
);

-- CREATE TABLE expense.transactions (
--     id VARCHAR(255) PRIMARY KEY,
--     merchant VARCHAR(255) NOT NULL,
--     category VARCHAR(255) NOT NULL,
--     is_income BOOLEAN NOT NULL DEFAULT FALSE,
--     amount_in_cents INTEGER NOT NULL,
--     transaction_date DATE NOT NULL,
--     user_id VARCHAR(255) REFERENCES auth.users(id) ON DELETE CASCADE
-- );

-- Insert test user (test/test)
INSERT INTO auth.users (id, username, password_hash) VALUES ('32da5c15-4b87-43cd-b5a2-af19102e6354', 'test', '$2a$10$xJcZl1Tur1ms9OenFitwf.X6xbI/B/FhCSWNW.Za8GV0DiU.Hwgb.');
