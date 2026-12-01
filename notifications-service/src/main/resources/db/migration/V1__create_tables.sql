-- Flyway migration: V1__create_tables.sql
-- Description: Create tables

CREATE TABLE IF NOT EXISTS notifications (
    id BIGSERIAL PRIMARY KEY,
    action_type VARCHAR(32) NOT NULL DEFAULT 'UNKNOWN',
    message VARCHAR(512) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_enum_action_type CHECK(
        action_type IN (
        'ACCOUNT_CREATED',
        'ACCOUNT_INFO_UPDATED',
        'WITHDRAW',
        'DEPOSIT',
        'TRANSFER',
        'UNKNOWN'
        )
    )
);