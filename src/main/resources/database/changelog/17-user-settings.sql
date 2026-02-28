--liquibase formatted sql
--changeset furniture:17

-- ============================================
-- TABELA GLOBALNYCH USTAWIEŃ UŻYTKOWNIKA
-- ============================================

CREATE TABLE user_settings
(
    id                               BIGSERIAL    PRIMARY KEY,
    user_id                          BIGINT       NOT NULL REFERENCES app_user (id),
    default_plinth_height_mm         INTEGER      NOT NULL DEFAULT 100,
    default_countertop_thickness_mm  INTEGER      NOT NULL DEFAULT 38,
    default_upper_filler_height_mm   INTEGER      NOT NULL DEFAULT 100,
    created_at                       TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at                       TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT uq_user_settings UNIQUE (user_id)
);

CREATE INDEX idx_user_settings_user_id ON user_settings (user_id);

-- Seed: domyślne ustawienia dla system user (id=1)
INSERT INTO user_settings (user_id, default_plinth_height_mm, default_countertop_thickness_mm, default_upper_filler_height_mm)
SELECT id, 100, 38, 100 FROM app_user WHERE id = 1;
