--liquibase formatted sql
--changeset furniture:3

-- ============================================
-- TABELA UŻYTKOWNIKÓW
-- ============================================

CREATE TABLE app_user
(
    id                BIGSERIAL PRIMARY KEY,
    email             VARCHAR(255) NOT NULL UNIQUE,
    password          VARCHAR(255) NOT NULL,
    role              VARCHAR(50)  NOT NULL DEFAULT 'USER',
    first_name        VARCHAR(100),
    last_name         VARCHAR(100),
    subscription_tier VARCHAR(30),
    is_active         BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at        TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at        TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_app_user_email ON app_user (email);
CREATE INDEX idx_app_user_active ON app_user (is_active);

-- Użytkownik systemowy (nie do logowania)
INSERT INTO app_user (id, email, password, role, first_name, last_name)
VALUES (1, 'system@furniture.local', '', 'SYSTEM', 'System', 'Admin');

-- Domyślne konto administratora (hasło: Admin123! — BCrypt hash)
INSERT INTO app_user (id, email, password, role, first_name, last_name)
VALUES (2, 'admin@furniture.local',
        '$2a$10$AMKQgpkCBy9VpJeF2iBy/.Aabm/XB5vv05yA.RX/bHPOxYYIk7bbS',
        'ADMIN', 'Admin', 'Furniture');

-- Synchronizacja sekwencji BIGSERIAL po ręcznych INSERTach z jawnym ID
-- Bez tego nowo rejestrowani użytkownicy dostaną id=1 (konflikt z istniejącymi)
SELECT setval('app_user_id_seq', (SELECT MAX(id) FROM app_user));

COMMIT;
