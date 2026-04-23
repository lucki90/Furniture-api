--liquibase formatted sql
--changeset furniture:32

-- Faza 13.3b: Blokada szafek wiszących powyżej elementu FULL-zone (TALL_CABINET / BASE_FRIDGE).
-- Gdy TRUE, auto-repositioning przesuwa szafki wiszące obok elementu zamiast nad nim,
-- nawet jeśli geometrycznie się mieszczą.
ALTER TABLE kitchen_cabinet_placement
    ADD COLUMN IF NOT EXISTS block_upper_above BOOLEAN DEFAULT FALSE NOT NULL;
