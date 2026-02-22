--liquibase formatted sql
--changeset furniture:6

-- ============================================
-- TABELE PRAC (ROBOCIZNY)
-- ============================================

-- Typy prac (kategorie)
-- Kolumny: code (BOARD_CUTTING/MILLING), category (dla grupowania)
CREATE TABLE job
(
    id              BIGSERIAL PRIMARY KEY,
    code            VARCHAR(100) NOT NULL UNIQUE,
    category        VARCHAR(100) NOT NULL,
    translation_key VARCHAR(255) NOT NULL,
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_job_code ON job (code);
CREATE INDEX idx_job_category ON job (category);
CREATE INDEX idx_job_active ON job (is_active);

-- Warianty prac (konkretne typy z ceną)
-- Kolumny: variant_code (NORMAL_LESS_THAN_20/GROOVE_FOR_HDF/HINGE_MILLING), unit (m/piece/m2)
-- material_id (opcjonalne powiązanie z materiałem), thickness_threshold_mm (próg grubości np. 20)
CREATE TABLE job_variant
(
    id                     BIGSERIAL PRIMARY KEY,
    job_id                 BIGINT       NOT NULL REFERENCES job (id) ON DELETE CASCADE,
    variant_code           VARCHAR(100) NOT NULL,
    unit                   VARCHAR(50)  NOT NULL,
    material_id            BIGINT REFERENCES material (id),
    thickness_threshold_mm INTEGER,
    price_entry_id         BIGINT       NOT NULL REFERENCES price_entry (id),
    translation_key        VARCHAR(255),
    is_active              BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at             TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at             TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT uq_job_variant UNIQUE (job_id, variant_code)
);

CREATE INDEX idx_job_variant_lookup ON job_variant (job_id, variant_code);
CREATE INDEX idx_job_variant_material ON job_variant (material_id);
CREATE INDEX idx_job_variant_price ON job_variant (price_entry_id);
CREATE INDEX idx_job_variant_active ON job_variant (is_active);

COMMIT;
