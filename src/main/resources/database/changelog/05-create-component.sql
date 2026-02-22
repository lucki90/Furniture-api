--liquibase formatted sql
--changeset furniture:5

-- ============================================
-- TABELE KOMPONENTÓW
-- ============================================

-- Komponenty bazowe (kategorie)
-- Kolumny: code (HINGE/LIFT/FEET/HANGER/VENEER/SHELF_SUPPORT/OPENING/DRAWER), category (dla grupowania)
CREATE TABLE component
(
    id              BIGSERIAL PRIMARY KEY,
    code            VARCHAR(100) NOT NULL UNIQUE,
    category        VARCHAR(100) NOT NULL,
    translation_key VARCHAR(255) NOT NULL,
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_component_code ON component (code);
CREATE INDEX idx_component_category ON component (category);
CREATE INDEX idx_component_active ON component (is_active);

-- Warianty komponentów (konkretne modele z ceną)
-- Kolumny: model_code (GTV_STANDARD_QUIET/BLUM_STANDARD/BLACK_18), additional_info (np. "60N", "18mm")
CREATE TABLE component_variant
(
    id              BIGSERIAL PRIMARY KEY,
    component_id    BIGINT       NOT NULL REFERENCES component (id) ON DELETE CASCADE,
    model_code      VARCHAR(100) NOT NULL,
    additional_info TEXT,
    price_entry_id  BIGINT       NOT NULL REFERENCES price_entry (id),
    translation_key VARCHAR(255),
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT uq_component_variant UNIQUE (component_id, model_code)
);

CREATE INDEX idx_component_variant_lookup ON component_variant (component_id, model_code);
CREATE INDEX idx_component_variant_price ON component_variant (price_entry_id);
CREATE INDEX idx_component_variant_active ON component_variant (is_active);

COMMIT;
