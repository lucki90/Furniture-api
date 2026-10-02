--liquibase formatted sql
--changeset furniture:55

-- Cena projektu z dodatkami ścian (plan _docs/plan-cena-projektu.md, BE-28): pozycje poza szafkami (blaty, cokoły,
-- blendy, obudowy, blenda górna, łączenia blatów) z kosztami w kategoriach wyceny — wiersze oferty PDF.
-- NULL w projekcie zapisanym przed zmianą: oferta pokazuje same szafki do ponownego zapisu.
ALTER TABLE kitchen_project
    ADD COLUMN IF NOT EXISTS extra_cost_items_json TEXT;
