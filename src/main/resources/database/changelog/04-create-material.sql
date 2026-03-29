--liquibase formatted sql
--changeset furniture:4

-- ============================================
-- TABELE MATERIAŁÓW
-- Okleina (veneer) przeniesiona do component_variant
-- ============================================

-- Typy materiałów (BOARD) - tylko admin może dodawać
CREATE TABLE material_type
(
    id              BIGSERIAL PRIMARY KEY,
    code            VARCHAR(50)  NOT NULL UNIQUE,
    translation_key VARCHAR(255) NOT NULL,
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_material_type_code ON material_type (code);
CREATE INDEX idx_material_type_active ON material_type (is_active);

-- Materiały bazowe (MDF, CHIPBOARD, itp.) - tylko admin może dodawać
-- density_kg_dm3: gęstość materiału w kg/dm³ (właściwość fizyczna materiału, nie wariantu)
CREATE TABLE material
(
    id               BIGSERIAL PRIMARY KEY,
    material_type_id BIGINT       NOT NULL REFERENCES material_type (id),
    code             VARCHAR(100) NOT NULL UNIQUE,
    translation_key  VARCHAR(255) NOT NULL,
    density_kg_dm3   NUMERIC(6, 4),
    is_active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at       TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_material_type ON material (material_type_id);
CREATE INDEX idx_material_code ON material (code);
CREATE INDEX idx_material_active ON material (is_active);

-- ============================================
-- WARIANTY PŁYT (BOARD) - użytkownik może dodawać
-- ============================================
CREATE TABLE board_variant
(
    id              BIGSERIAL PRIMARY KEY,
    material_id     BIGINT       NOT NULL REFERENCES material (id) ON DELETE CASCADE,
    thickness_mm    INTEGER      NOT NULL,
    color_code      VARCHAR(100) NOT NULL,
    color_name      VARCHAR(200),
    color_hex       VARCHAR(7),
    is_varnished    BOOLEAN      NOT NULL DEFAULT FALSE,
    price_entry_id  BIGINT       NOT NULL REFERENCES price_entry (id),
    translation_key VARCHAR(255),
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by      BIGINT REFERENCES app_user (id),
    created_at      TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT uq_board_variant UNIQUE (material_id, thickness_mm, color_code, is_varnished, created_by)
);

CREATE INDEX idx_board_variant_material ON board_variant (material_id);
CREATE INDEX idx_board_variant_lookup ON board_variant (material_id, thickness_mm, color_code, is_varnished);
CREATE INDEX idx_board_variant_price ON board_variant (price_entry_id);
CREATE INDEX idx_board_variant_active ON board_variant (is_active);

-- Okleina (VENEER) przeniesiona do component_variant (05-create-component.sql)
-- Model codes: WHITE_18, BLACK_18, RED_18, WHITE_16, BLACK_16, RED_16

COMMIT;
