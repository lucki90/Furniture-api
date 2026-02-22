--liquibase formatted sql
--changeset furniture:8

-- ============================================
-- TABELE KONFIGURACYJNE DLA KALKULATORÓW
-- ============================================

-- 1. Progi zawiasów (HingeCalculator)
-- max_height_mm: maksymalna wysokość drzwi, max_weight_kg: maksymalna waga, hinge_count: liczba zawiasów
CREATE TABLE hinge_threshold
(
    id            BIGSERIAL PRIMARY KEY,
    max_height_mm INTEGER       NOT NULL,
    max_weight_kg NUMERIC(6, 2) NOT NULL,
    hinge_count   INTEGER       NOT NULL,
    sort_order    INTEGER       NOT NULL,
    description   TEXT,
    is_active     BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP     NOT NULL DEFAULT now()
);

CREATE INDEX idx_hinge_threshold_order ON hinge_threshold (sort_order);
CREATE INDEX idx_hinge_threshold_active ON hinge_threshold (is_active);

-- 2. Matryca podnośników gazowych (GasLiftCalculator)
-- lift_type: typ (GTV/BLUM), max_width_mm/max_height_mm: wymiary frontu, quantity: ilość, force_newtons: siła
CREATE TABLE gas_lift_matrix
(
    id                   BIGSERIAL PRIMARY KEY,
    lift_type            VARCHAR(50) NOT NULL DEFAULT 'GTV',
    max_width_mm         INTEGER     NOT NULL,
    max_height_mm        INTEGER     NOT NULL,
    quantity             INTEGER,
    force_newtons        INTEGER,
    component_variant_id BIGINT REFERENCES component_variant (id),
    is_available         BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at           TIMESTAMP   NOT NULL DEFAULT now(),
    CONSTRAINT uq_gas_lift_matrix UNIQUE (lift_type, max_width_mm, max_height_mm)
);

CREATE INDEX idx_gas_lift_matrix_type ON gas_lift_matrix (lift_type);
CREATE INDEX idx_gas_lift_matrix_lookup ON gas_lift_matrix (lift_type, max_width_mm, max_height_mm);

-- 3. Systemy szuflad (DrawerSystemSpecification)
-- system_code: ANTARO/SEVROLL_BALL, board_thickness_mm: grubość boku szuflady
CREATE TABLE drawer_system
(
    id                       BIGSERIAL PRIMARY KEY,
    system_code              VARCHAR(50) NOT NULL UNIQUE,
    manufacturer             VARCHAR(100),
    board_thickness_mm       INTEGER     NOT NULL,
    min_slide_adjusted_depth INTEGER     NOT NULL,
    description              TEXT,
    translation_key          VARCHAR(255),
    is_active                BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at               TIMESTAMP   NOT NULL DEFAULT now()
);

CREATE INDEX idx_drawer_system_code ON drawer_system (system_code);
CREATE INDEX idx_drawer_system_active ON drawer_system (is_active);

-- 4. Mapowanie głębokości na długość prowadnic (dla drawer_system)
-- max_depth_mm: ceiling key dla głębokości, slide_length_mm: długość prowadnicy
CREATE TABLE drawer_slide_mapping
(
    id               BIGSERIAL PRIMARY KEY,
    drawer_system_id BIGINT    NOT NULL REFERENCES drawer_system (id) ON DELETE CASCADE,
    max_depth_mm     INTEGER   NOT NULL,
    slide_length_mm  INTEGER   NOT NULL,
    is_max_value     BOOLEAN   NOT NULL DEFAULT FALSE,
    created_at       TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT uq_drawer_slide_mapping UNIQUE (drawer_system_id, max_depth_mm)
);

CREATE INDEX idx_drawer_slide_mapping_system ON drawer_slide_mapping (drawer_system_id);

-- 5. Stałe konfiguracyjne arkuszy (SheetConstants)
-- config_key: klucz, value_int/value_decimal/value_text: wartości różnych typów
CREATE TABLE sheet_config
(
    id            BIGSERIAL PRIMARY KEY,
    config_key    VARCHAR(100) NOT NULL UNIQUE,
    value_int     INTEGER,
    value_decimal NUMERIC(10, 4),
    value_text    TEXT,
    description   TEXT,
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_sheet_config_key ON sheet_config (config_key);

COMMIT;
