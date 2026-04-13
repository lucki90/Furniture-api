--liquibase formatted sql
--changeset furniture:12

-- ============================================
-- TABELE DLA PROJEKTÓW KUCHENNYCH
-- ============================================

-- 1. Tabela główna projektu kuchennego
CREATE TABLE kitchen_project
(
    id                      BIGSERIAL PRIMARY KEY,
    name                    VARCHAR(255)   NOT NULL,
    description             TEXT,
    owner_id                BIGINT         NOT NULL REFERENCES app_user (id),
    status                  VARCHAR(50)    NOT NULL DEFAULT 'DRAFT',
    total_cost              NUMERIC(12, 2),
    total_boards_cost       NUMERIC(12, 2),
    total_components_cost   NUMERIC(12, 2),
    total_jobs_cost         NUMERIC(12, 2),
    version                 INTEGER        NOT NULL DEFAULT 1,
    is_active               BOOLEAN        NOT NULL DEFAULT TRUE,
    -- Workflow timestamps
    offer_sent_at           TIMESTAMP,
    accepted_at             TIMESTAMP,
    production_started_at   TIMESTAMP,
    installation_started_at TIMESTAMP,
    completed_at            TIMESTAMP,
    cancelled_at            TIMESTAMP,
    -- Globalne ustawienia projektu
    plinth_height_mm        INTEGER        NOT NULL DEFAULT 100,  -- Wysokość cokołu w mm
    countertop_thickness_mm INTEGER        NOT NULL DEFAULT 38,   -- Grubość blatu roboczego w mm
    upper_filler_height_mm  INTEGER        NOT NULL DEFAULT 100,  -- Wysokość blendy górnej w mm
    -- Wycena projektu
    discount_pct            DECIMAL(5, 2)  NOT NULL DEFAULT 0,    -- Rabat projektu w %
    manual_price_override   DECIMAL(12, 2),                      -- Ręczne nadpisanie ceny całkowitej
    offer_notes             TEXT,                                 -- Notatki do oferty / PDF
    -- Dane klienta
    client_name             VARCHAR(255),
    client_phone            VARCHAR(50),
    client_email            VARCHAR(255),
    -- Metadata
    created_at              TIMESTAMP      NOT NULL DEFAULT now(),
    updated_at              TIMESTAMP      NOT NULL DEFAULT now()
);

CREATE INDEX idx_kitchen_project_owner ON kitchen_project (owner_id);
CREATE INDEX idx_kitchen_project_status ON kitchen_project (status);
CREATE INDEX idx_kitchen_project_active ON kitchen_project (is_active);

-- 2. Tabela ścian w projekcie
CREATE TABLE kitchen_wall
(
    id         BIGSERIAL PRIMARY KEY,
    project_id BIGINT      NOT NULL REFERENCES kitchen_project (id) ON DELETE CASCADE,
    wall_type  VARCHAR(50) NOT NULL,
    width_mm   INTEGER     NOT NULL,
    height_mm  INTEGER     NOT NULL,
    wall_cost  NUMERIC(12, 2),
    is_active  BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP   NOT NULL DEFAULT now(),
    updated_at TIMESTAMP   NOT NULL DEFAULT now()
);

CREATE INDEX idx_kitchen_wall_project ON kitchen_wall (project_id);
CREATE INDEX idx_kitchen_wall_type ON kitchen_wall (wall_type);

-- 3. Tabela rozmieszczenia szafek na ścianie
CREATE TABLE kitchen_cabinet_placement
(
    id                     BIGSERIAL PRIMARY KEY,
    wall_id                BIGINT      NOT NULL REFERENCES kitchen_wall (id) ON DELETE CASCADE,
    position_x             INTEGER     NOT NULL,
    position_y             INTEGER     NOT NULL,
    cabinet_type           VARCHAR(50) NOT NULL,
    width_mm               INTEGER     NOT NULL,
    height_mm              INTEGER     NOT NULL,
    depth_mm               INTEGER     NOT NULL,
    box_material_code      VARCHAR(50) NOT NULL,
    box_thickness_mm       INTEGER     NOT NULL,
    box_color_code         VARCHAR(50) NOT NULL,
    front_material_code    VARCHAR(50),
    front_thickness_mm     INTEGER,
    front_color_code       VARCHAR(50),
    configuration_json     TEXT,
    opening_type           VARCHAR(50),
    positioning_mode       VARCHAR(30),  -- Tryb pozycjonowania: RELATIVE_TO_CEILING / RELATIVE_TO_COUNTERTOP
    gap_from_countertop_mm INTEGER,      -- Odległość od blatu w mm (min 450)
    boards_cost            NUMERIC(10, 2),
    components_cost        NUMERIC(10, 2),
    jobs_cost              NUMERIC(10, 2),
    total_cost             NUMERIC(10, 2),
    display_order          INTEGER               DEFAULT 0,
    is_active              BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at             TIMESTAMP   NOT NULL DEFAULT now(),
    updated_at             TIMESTAMP   NOT NULL DEFAULT now()
);

CREATE INDEX idx_cabinet_placement_wall ON kitchen_cabinet_placement (wall_id);
CREATE INDEX idx_cabinet_placement_type ON kitchen_cabinet_placement (cabinet_type);

-- 4. Tłumaczenia dla statusów projektu
INSERT INTO translation (translation_key, lang, value)
VALUES ('PROJECT_STATUS.DRAFT', 'PL', 'Szkic'),
       ('PROJECT_STATUS.DRAFT', 'EN', 'Draft'),
       ('PROJECT_STATUS.OFFER_SENT', 'PL', 'Oferta wysłana'),
       ('PROJECT_STATUS.OFFER_SENT', 'EN', 'Offer sent'),
       ('PROJECT_STATUS.ACCEPTED', 'PL', 'Zaakceptowany'),
       ('PROJECT_STATUS.ACCEPTED', 'EN', 'Accepted'),
       ('PROJECT_STATUS.IN_PRODUCTION', 'PL', 'W produkcji'),
       ('PROJECT_STATUS.IN_PRODUCTION', 'EN', 'In production'),
       ('PROJECT_STATUS.IN_INSTALLATION', 'PL', 'W montażu'),
       ('PROJECT_STATUS.IN_INSTALLATION', 'EN', 'In installation'),
       ('PROJECT_STATUS.COMPLETED', 'PL', 'Zakończony'),
       ('PROJECT_STATUS.COMPLETED', 'EN', 'Completed'),
       ('PROJECT_STATUS.CANCELLED', 'PL', 'Anulowany'),
       ('PROJECT_STATUS.CANCELLED', 'EN', 'Cancelled');

-- 5. Tłumaczenia dla typów ścian
INSERT INTO translation (translation_key, lang, value)
VALUES ('WALL_TYPE.MAIN', 'PL', 'Ściana główna'),
       ('WALL_TYPE.MAIN', 'EN', 'Main wall'),
       ('WALL_TYPE.LEFT', 'PL', 'Ściana lewa'),
       ('WALL_TYPE.LEFT', 'EN', 'Left wall'),
       ('WALL_TYPE.RIGHT', 'PL', 'Ściana prawa'),
       ('WALL_TYPE.RIGHT', 'EN', 'Right wall'),
       ('WALL_TYPE.CORNER_LEFT', 'PL', 'Narożnik lewy'),
       ('WALL_TYPE.CORNER_LEFT', 'EN', 'Left corner'),
       ('WALL_TYPE.CORNER_RIGHT', 'PL', 'Narożnik prawy'),
       ('WALL_TYPE.CORNER_RIGHT', 'EN', 'Right corner'),
       ('WALL_TYPE.ISLAND', 'PL', 'Wyspa kuchenna'),
       ('WALL_TYPE.ISLAND', 'EN', 'Kitchen island');
