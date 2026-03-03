--liquibase formatted sql
--changeset furniture:17

-- ============================================
-- TABELA GLOBALNYCH USTAWIEŃ UŻYTKOWNIKA
-- ============================================

CREATE TABLE user_settings
(
    id                                    BIGSERIAL    PRIMARY KEY,
    user_id                               BIGINT       NOT NULL REFERENCES app_user (id),
    -- Ustawienia podstawowe
    default_plinth_height_mm              INTEGER      NOT NULL DEFAULT 100,
    default_countertop_thickness_mm       INTEGER      NOT NULL DEFAULT 38,
    default_upper_filler_height_mm        INTEGER      NOT NULL DEFAULT 100,
    -- Ustawienia obudowy szafek (domyślne wymiary)
    default_distance_from_wall_mm         INTEGER      NOT NULL DEFAULT 560,
    default_plinth_setback_mm             INTEGER      NOT NULL DEFAULT 60,
    default_filler_width_mm               INTEGER      NOT NULL DEFAULT 50,
    default_front_gap_mm                  INTEGER      NOT NULL DEFAULT 2,
    default_support_height_reduction_mm   INTEGER      NOT NULL DEFAULT 30,
    default_support_width_reduction_mm    INTEGER      NOT NULL DEFAULT 50,
    created_at                            TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at                            TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT uq_user_settings UNIQUE (user_id)
);

CREATE INDEX idx_user_settings_user_id ON user_settings (user_id);

-- Seed: domyślne ustawienia dla system user (id=1)
INSERT INTO user_settings (user_id,
                           default_plinth_height_mm, default_countertop_thickness_mm, default_upper_filler_height_mm,
                           default_distance_from_wall_mm, default_plinth_setback_mm,
                           default_filler_width_mm, default_front_gap_mm,
                           default_support_height_reduction_mm, default_support_width_reduction_mm)
SELECT id, 100, 38, 100, 560, 60, 50, 2, 30, 50 FROM app_user WHERE id = 1;
