--liquibase formatted sql
--changeset furniture:16

-- ============================================
-- TLUMACZENIA DLA SZAFEK WISZACYCH
-- ============================================

-- 1. Tlumaczenia nowych typow szafek
INSERT INTO translation (translation_key, lang, value)
VALUES ('KITCHEN_CABINET_TYPE.UPPER_ONE_DOOR', 'PL', 'Wisząca - 1 drzwi'),
       ('KITCHEN_CABINET_TYPE.UPPER_ONE_DOOR', 'EN', 'Upper - 1 door'),
       ('KITCHEN_CABINET_TYPE.UPPER_TWO_DOOR', 'PL', 'Wisząca - 2 drzwi'),
       ('KITCHEN_CABINET_TYPE.UPPER_TWO_DOOR', 'EN', 'Upper - 2 doors'),
       ('KITCHEN_CABINET_TYPE.UPPER_OPEN_SHELF', 'PL', 'Wisząca - otwarta'),
       ('KITCHEN_CABINET_TYPE.UPPER_OPEN_SHELF', 'EN', 'Upper - open shelf') ON CONFLICT DO NOTHING;

-- 2. Tlumaczenia trybow pozycjonowania
INSERT INTO translation (translation_key, lang, value)
VALUES ('POSITIONING_MODE.RELATIVE_TO_CEILING', 'PL', 'Od sufitu (z blendą)'),
       ('POSITIONING_MODE.RELATIVE_TO_CEILING', 'EN', 'From ceiling (with filler)'),
       ('POSITIONING_MODE.RELATIVE_TO_COUNTERTOP', 'PL', 'Od blatu (z odstępem)'),
       ('POSITIONING_MODE.RELATIVE_TO_COUNTERTOP', 'EN', 'From countertop (with gap)') ON CONFLICT DO NOTHING;
