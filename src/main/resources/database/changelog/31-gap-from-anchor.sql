--liquibase formatted sql
--changeset furniture:31

-- Faza 13.3: Szafki wiszące nad słupkami (partial TALL)
-- Pole gapFromAnchorMm — odstęp wiszącej szafki od wierzchołka słupka pod nią.
ALTER TABLE kitchen_cabinet_placement
    ADD COLUMN IF NOT EXISTS gap_from_anchor_mm INTEGER;
