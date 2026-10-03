--liquibase formatted sql
--changeset furniture:57

-- Słupek (plan _docs/plan-slupek.md, Etap 0): ciężkie wysokie drzwi (np. przejście spiżarniowe 2394×594 z MDF 19 mm,
-- 24,4 kg) nie mieściły się w ostatnim progu (2500 mm / 22 kg) i kalkulacja kończyła się błędem
-- ex.validation.hinge.not.found. Decyzja użytkownika (2026-10-03): próg 6 zawiasów do 2600 mm i 30 kg.
INSERT INTO hinge_threshold (max_height_mm, max_weight_kg, hinge_count, sort_order, description)
SELECT 2600, 30.00, 6, 5, 'Do 2600mm wysokości, do 30kg -> 6 zawiasów'
WHERE NOT EXISTS (SELECT 1 FROM hinge_threshold WHERE hinge_count = 6);
