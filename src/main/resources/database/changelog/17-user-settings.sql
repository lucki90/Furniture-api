--liquibase formatted sql
--changeset furniture:17

-- ============================================
-- TABELA GLOBALNYCH USTAWIEŃ UŻYTKOWNIKA
-- ============================================

CREATE TABLE user_settings
(
    id                                       BIGSERIAL PRIMARY KEY,
    user_id                                  BIGINT        NOT NULL REFERENCES app_user (id),
    -- Ustawienia podstawowe (wymiary kuchni)
    default_plinth_height_mm                 INTEGER       NOT NULL DEFAULT 100,
    default_countertop_thickness_mm          INTEGER       NOT NULL DEFAULT 38,
    default_upper_filler_height_mm           INTEGER       NOT NULL DEFAULT 100,
    -- Ustawienia obudowy szafek (domyślne wymiary)
    default_distance_from_wall_mm            INTEGER       NOT NULL DEFAULT 560,
    default_plinth_setback_mm                INTEGER       NOT NULL DEFAULT 60,
    default_filler_width_mm                  INTEGER       NOT NULL DEFAULT 50,
    default_front_gap_mm                     INTEGER       NOT NULL DEFAULT 2,
    default_support_height_reduction_mm      INTEGER       NOT NULL DEFAULT 30,
    default_support_width_reduction_mm       INTEGER       NOT NULL DEFAULT 50,
    -- Konfigurowalne wymiary techniczne szafek
    hdf_thickness_mm                         INTEGER       NOT NULL DEFAULT 3,
    hdf_groove_distance_mm                   INTEGER       NOT NULL DEFAULT 20,
    hdf_groove_depth_mm                      INTEGER       NOT NULL DEFAULT 10,
    hdf_border_distance_mm                   INTEGER       NOT NULL DEFAULT 4,
    front_shift_mm                           INTEGER       NOT NULL DEFAULT 2,
    extended_front_mm                        INTEGER       NOT NULL DEFAULT 23,
    veneer_mm                                INTEGER       NOT NULL DEFAULT 1,
    space_between_side_and_front_mm          INTEGER       NOT NULL DEFAULT 2,
    space_between_wreath_and_front_mm        INTEGER       NOT NULL DEFAULT 3,
    vertically_space_between_two_fronts_mm   INTEGER       NOT NULL DEFAULT 4,
    horizontally_space_between_two_fronts_mm INTEGER       NOT NULL DEFAULT 3,
    shelf_cutout_width_mm                    INTEGER       NOT NULL DEFAULT 1,
    shelf_cutout_depth_mm                    INTEGER       NOT NULL DEFAULT 2,
    -- Grubości płyt szuflad (specyficzne dla systemu, wg normy producenta)
    antaro_tandembox_drawer_thickness_mm     INTEGER       NOT NULL DEFAULT 16,
    ball_slide_sevroll_drawer_thickness_mm   INTEGER       NOT NULL DEFAULT 18,
    -- Odpady i ciągłość słoja (konfiguracja materiałowa)
    waste_chipboard_enabled                  BOOLEAN       NOT NULL DEFAULT TRUE,
    waste_hdf_enabled                        BOOLEAN       NOT NULL DEFAULT FALSE,
    waste_mdf_enabled                        BOOLEAN       NOT NULL DEFAULT FALSE,
    grain_continuity_enabled                 BOOLEAN       NOT NULL DEFAULT FALSE,
    -- Marże (wycena)
    markup_materials_pct                     DECIMAL(5, 2) NOT NULL DEFAULT 0,
    markup_components_pct                    DECIMAL(5, 2) NOT NULL DEFAULT 0,
    markup_jobs_pct                          DECIMAL(5, 2) NOT NULL DEFAULT 0,
    default_discount_pct                     DECIMAL(5, 2) NOT NULL DEFAULT 0,
    -- Dane firmy (ofertowanie)
    company_name                             VARCHAR(255),
    company_address                          VARCHAR(500),
    company_phone                            VARCHAR(50),
    company_email                            VARCHAR(255),
    company_logo                             BYTEA                  DEFAULT NULL,
    company_logo_content_type                VARCHAR(50)            DEFAULT NULL,
    offer_validity_days                      INTEGER                DEFAULT 14,
    -- Domyślne materiały dla nowych szafek
    default_box_material                     VARCHAR(50)            DEFAULT 'CHIPBOARD',
    default_box_board_thickness              INTEGER                DEFAULT 18,
    default_box_color                        VARCHAR(100)           DEFAULT 'WHITE',
    default_front_material                   VARCHAR(50)            DEFAULT 'CHIPBOARD',
    default_front_board_thickness            INTEGER                DEFAULT 18,
    default_front_color                      VARCHAR(100)           DEFAULT 'WHITE',
    default_back_material                    VARCHAR(50)            DEFAULT 'HDF',
    default_back_board_thickness             INTEGER                DEFAULT 3,
    default_sheet_size_mode                  VARCHAR(20)            DEFAULT 'FULL',
    default_varnished_front                  BOOLEAN                DEFAULT FALSE,
    -- Metadata
    created_at                               TIMESTAMP     NOT NULL DEFAULT now(),
    updated_at                               TIMESTAMP     NOT NULL DEFAULT now(),
    CONSTRAINT uq_user_settings UNIQUE (user_id)
);

CREATE INDEX idx_user_settings_user_id ON user_settings (user_id);

-- Seed: domyślne ustawienia dla system user (id=1)
-- Kolumny opcjonalne (company, logo, material defaults) używają wartości DEFAULT
INSERT INTO user_settings (user_id,
                           default_plinth_height_mm, default_countertop_thickness_mm, default_upper_filler_height_mm,
                           default_distance_from_wall_mm, default_plinth_setback_mm,
                           default_filler_width_mm, default_front_gap_mm,
                           default_support_height_reduction_mm, default_support_width_reduction_mm,
                           hdf_thickness_mm, hdf_groove_distance_mm, hdf_groove_depth_mm, hdf_border_distance_mm,
                           front_shift_mm, extended_front_mm, veneer_mm,
                           space_between_side_and_front_mm, space_between_wreath_and_front_mm,
                           vertically_space_between_two_fronts_mm, horizontally_space_between_two_fronts_mm,
                           shelf_cutout_width_mm, shelf_cutout_depth_mm,
                           antaro_tandembox_drawer_thickness_mm, ball_slide_sevroll_drawer_thickness_mm)
SELECT id,
       100,
       38,
       100,
       560,
       60,
       50,
       2,
       30,
       50,
       3,
       20,
       10,
       4,
       2,
       23,
       1,
       2,
       3,
       4,
       3,
       1,
       2,
       16,
       18
FROM app_user
WHERE id = 1;
