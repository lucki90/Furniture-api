--liquibase formatted sql
--changeset furniture:23

-- ============================================
-- UZUPEŁNIENIE KOLORÓW WARIANTÓW PŁYT
-- ALTER TABLE z poprzednich wersji wchłonięte do skryptów tworzących tabele.
-- ============================================

UPDATE board_variant
SET color_hex  = '#F5F5F0',
    color_name = 'Biały'
WHERE color_code = 'WHITE';
UPDATE board_variant
SET color_hex  = '#2C2C2C',
    color_name = 'Czarny'
WHERE color_code = 'BLACK';
UPDATE board_variant
SET color_hex  = '#C0392B',
    color_name = 'Czerwony'
WHERE color_code = 'RED';
UPDATE board_variant
SET color_hex  = '#C8A97A',
    color_name = 'Naturalny'
WHERE color_code = 'NATURAL';
UPDATE board_variant
SET color_hex  = '#D6EAF8',
    color_name = 'Bezbarwny'
WHERE color_code = 'CLEAR';
