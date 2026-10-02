--liquibase formatted sql
--changeset furniture:54

-- Kierunek słoja płyt (plan _docs/plan-kierunek-sloja.md): domyślne kierunki warsztatu w ustawieniach użytkownika.
-- Fronty i boki: wzdłuż wysokości; płyty poziome (wieńce, półki): wzdłuż szerokości szafki. ANY = dowolny.
ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS front_grain_direction VARCHAR(20) NOT NULL DEFAULT 'ALONG_HEIGHT';

ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS side_grain_direction VARCHAR(20) NOT NULL DEFAULT 'ALONG_HEIGHT';

ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS panel_grain_direction VARCHAR(20) NOT NULL DEFAULT 'ALONG_WIDTH';

-- Nadpisanie w projekcie: NULL = ustawienie użytkownika (rozstrzyga GrainDirectionResolver).
ALTER TABLE kitchen_project
    ADD COLUMN IF NOT EXISTS front_grain_direction VARCHAR(20);

ALTER TABLE kitchen_project
    ADD COLUMN IF NOT EXISTS side_grain_direction VARCHAR(20);

ALTER TABLE kitchen_project
    ADD COLUMN IF NOT EXISTS panel_grain_direction VARCHAR(20);
