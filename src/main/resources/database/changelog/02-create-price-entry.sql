--liquibase formatted sql
--changeset furniture:2

-- ============================================
-- TABELA CEN Z KLUCZEM ID (BIGSERIAL)
-- ============================================

CREATE TABLE price_entry
(
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(255),                              -- unikalny klucz tekstowy (np. "countertop.material.laminate.m2")
    description   TEXT,                                     -- opis wpisu cenowego
    unit          VARCHAR(50)    NOT NULL,                  -- jednostka (m2, m, piece)
    currency      VARCHAR(10)    NOT NULL DEFAULT 'PLN',    -- waluta
    current_price NUMERIC(10, 2) NOT NULL,                  -- aktualna cena
    source_url    TEXT,                                     -- źródło ceny (URL)
    url_selector  TEXT,                                     -- selektor dla web scrapingu
    is_active     BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP      NOT NULL DEFAULT now(),
    updated_at    TIMESTAMP      NOT NULL DEFAULT now()
);

CREATE INDEX idx_price_entry_active ON price_entry (is_active);
CREATE INDEX idx_price_entry_name ON price_entry (name);

-- Historia cen
CREATE TABLE price_history
(
    id             BIGSERIAL PRIMARY KEY,
    price_entry_id BIGINT         NOT NULL REFERENCES price_entry (id) ON DELETE CASCADE,
    price          NUMERIC(10, 2) NOT NULL,
    source         VARCHAR(50)             DEFAULT 'MANUAL', -- źródło zmiany (MANUAL, SCRAPER, IMPORT)
    recorded_at    TIMESTAMP      NOT NULL DEFAULT now()
);

CREATE INDEX idx_price_history_entry ON price_history (price_entry_id);
CREATE INDEX idx_price_history_date ON price_history (recorded_at);
