--liquibase formatted sql
--changeset furniture:23

-- ============================================
-- FAZA 4: ROZSZERZENIA DLA WYCENY PROJEKTÓW
-- Dodaje: kolor płyt, marże, rabaty, nadpisanie ceny projektu
-- ============================================

-- 1. Uzupełnij istniejące warianty o kolory
-- (kolumny color_name, color_hex dodane w 04-create-material.sql)
UPDATE board_variant SET color_hex = '#F5F5F0', color_name = 'Biały'       WHERE color_code = 'WHITE';
UPDATE board_variant SET color_hex = '#2C2C2C', color_name = 'Czarny'      WHERE color_code = 'BLACK';
UPDATE board_variant SET color_hex = '#C0392B', color_name = 'Czerwony'    WHERE color_code = 'RED';
UPDATE board_variant SET color_hex = '#C8A97A', color_name = 'Naturalny'   WHERE color_code = 'NATURAL';
UPDATE board_variant SET color_hex = '#D6EAF8', color_name = 'Bezbarwny'   WHERE color_code = 'CLEAR';

-- 2. Marże w ustawieniach użytkownika
ALTER TABLE user_settings
    ADD COLUMN markup_materials_pct  DECIMAL(5,2) NOT NULL DEFAULT 0,
    ADD COLUMN markup_components_pct DECIMAL(5,2) NOT NULL DEFAULT 0,
    ADD COLUMN markup_jobs_pct       DECIMAL(5,2) NOT NULL DEFAULT 0,
    ADD COLUMN default_discount_pct  DECIMAL(5,2) NOT NULL DEFAULT 0;

-- 3. Wycena per projekt
ALTER TABLE kitchen_project
    ADD COLUMN discount_pct          DECIMAL(5,2) NOT NULL DEFAULT 0,
    ADD COLUMN manual_price_override DECIMAL(12,2),
    ADD COLUMN offer_notes           TEXT;
    -- TODO PDF: ADD COLUMN offer_pdf_path VARCHAR(500) gdy będzie generowanie ofert PDF
