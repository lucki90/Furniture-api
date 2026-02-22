--liquibase formatted sql
--changeset furniture:7

-- ============================================
-- NADPISYWANIE CEN PRZEZ UŻYTKOWNIKA
-- ============================================

-- Kolumna note zawiera opcjonalną notatkę dlaczego zmieniono cenę
CREATE TABLE user_price_override
(
    id             BIGSERIAL PRIMARY KEY,
    user_id        BIGINT         NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    price_entry_id BIGINT         NOT NULL REFERENCES price_entry (id) ON DELETE CASCADE,
    custom_price   NUMERIC(10, 2) NOT NULL,
    note           TEXT,
    is_active      BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMP      NOT NULL DEFAULT now(),
    updated_at     TIMESTAMP      NOT NULL DEFAULT now(),
    CONSTRAINT uq_user_price_override UNIQUE (user_id, price_entry_id)
);

CREATE INDEX idx_user_price_override_user ON user_price_override (user_id);
CREATE INDEX idx_user_price_override_price ON user_price_override (price_entry_id);
CREATE INDEX idx_user_price_override_active ON user_price_override (is_active);

COMMIT;
