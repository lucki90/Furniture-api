--liquibase formatted sql
--changeset furniture:3

-- ============================================
-- TABELA UŻYTKOWNIKÓW
-- ============================================

CREATE TABLE app_user
(
    id         BIGSERIAL PRIMARY KEY,
    email      VARCHAR(255) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       VARCHAR(50)  NOT NULL DEFAULT 'USER',
    is_active  BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_app_user_email ON app_user (email);
CREATE INDEX idx_app_user_active ON app_user (is_active);

-- Dodanie użytkownika systemowego
INSERT INTO app_user (id, email, password, role)
VALUES (1, 'system@furniture.local', '', 'SYSTEM');

COMMIT;
