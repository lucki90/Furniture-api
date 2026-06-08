--liquibase formatted sql
--changeset furniture:39

-- Migracja 39: persystencja konfiguracji blatu i cokołu PER ŚCIANA.
-- Wcześniej kitchen_wall trzymał tylko wyliczony wallCost, a config blatu/cokołu (w tym
-- decyzja użytkownika "panel cokołu wyłączony, nóżki zostają" -> plinth.enabled=false z realną
-- wysokością) nie był zapisywany ani zwracany przy ładowaniu projektu. Po reloadzie stan ginął.
-- Zapisujemy zserializowany PlinthRequest / CountertopRequest (wzorzec configuration_json szafki).
ALTER TABLE kitchen_wall
    ADD COLUMN IF NOT EXISTS plinth_config_json TEXT;

ALTER TABLE kitchen_wall
    ADD COLUMN IF NOT EXISTS countertop_config_json TEXT;
