--liquibase formatted sql
--changeset furniture:44

-- Parametry rozkroju gilotynowego przypięte do ustawień użytkownika.
-- Rzaz (grubość tarczy piły) jest własnością warsztatu, nie pojedynczego projektu — piła jest jedna,
-- więc wartość trzymamy globalnie obok pozostałych ustawień kalkulacji odpadu.
ALTER TABLE user_settings
    ADD COLUMN cutting_kerf_mm INTEGER NOT NULL DEFAULT 3;

-- Priorytet optymalizacji decyduje o porządku leksykograficznym funkcji celu (LEAST_WASTE / FEWEST_CUTS /
-- SMALLER_SHEETS). Domyślnie oszczędzamy materiał, bo płyta jest najdroższym składnikiem rozkroju.
ALTER TABLE user_settings
    ADD COLUMN cutting_optimization_priority VARCHAR(30) NOT NULL DEFAULT 'LEAST_WASTE';

INSERT INTO translation (translation_key, lang, value)
VALUES ('OPTIMIZATION_PRIORITY.LEAST_WASTE', 'PL', 'Najmniej odpadu'),
       ('OPTIMIZATION_PRIORITY.LEAST_WASTE', 'EN', 'Least waste'),
       ('OPTIMIZATION_PRIORITY.FEWEST_CUTS', 'PL', 'Najmniej cięć'),
       ('OPTIMIZATION_PRIORITY.FEWEST_CUTS', 'EN', 'Fewest cuts'),
       ('OPTIMIZATION_PRIORITY.SMALLER_SHEETS', 'PL', 'Mniejsze arkusze'),
       ('OPTIMIZATION_PRIORITY.SMALLER_SHEETS', 'EN', 'Smaller sheets')
ON CONFLICT DO NOTHING;
