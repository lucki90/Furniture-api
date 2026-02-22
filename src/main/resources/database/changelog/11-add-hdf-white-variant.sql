--liquibase formatted sql
--changeset furniture:11

-- ============================================
-- DODANIE WARIANTU HDF 3mm WHITE
-- Brakujacy wariant potrzebny dla BackPanelCalculator
-- ============================================

-- 1. Dodaj nowy price_entry dla HDF 3mm WHITE (id generowane automatycznie)
INSERT INTO price_entry (unit, currency, current_price, source_url, url_selector)
VALUES ('m2',
        'PLN',
        10.25,
        'https://sklep.forplyt.pl/pl/p/Plyta-HDF-HB0050-Bialy-W10250/1013',
        '.main-price');

-- 2. Dodaj wariant board_variant dla HDF 3mm WHITE
-- Pobieramy dynamicznie: material_id z tabeli material, price_entry_id z ostatniego insertu, created_by z app_user
INSERT INTO board_variant (material_id, thickness_mm, color_code, is_varnished, density_kg_dm3, price_entry_id,
                           translation_key, created_by)
VALUES ((SELECT id FROM material WHERE code = 'HDF'),
        3,
        'WHITE',
        false,
        0.8000,
        currval('price_entry_id_seq'),
        'BOARD_VARIANT.HDF_3_WHITE',
        (SELECT id FROM app_user WHERE role = 'SYSTEM'));

-- 3. Dodaj tlumaczenia dla nowego wariantu
INSERT INTO translation (translation_key, lang, value)
VALUES ('BOARD_VARIANT.HDF_3_WHITE', 'PL', 'Płyta HDF 3mm biała'),
       ('BOARD_VARIANT.HDF_3_WHITE', 'EN', 'HDF Board 3mm white');

COMMIT;
