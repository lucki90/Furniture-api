--liquibase formatted sql
--changeset furniture:34

-- Pusta przestrzeń (mm) WSTAWIONA PRZED szafką w trakcie auto-layoutu na ścianie.
-- Używane głównie dla wysp, gdzie środek strony BACK chcemy zostawić wolny pod krzesła.
-- Domyślnie 0 — brak gapu.
ALTER TABLE kitchen_cabinet_placement
    ADD COLUMN IF NOT EXISTS gap_before_mm INTEGER DEFAULT 0 NOT NULL;
