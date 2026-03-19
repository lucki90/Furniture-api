-- ==================== OKLEJANIE KRAWĘDZI (EDGE BANDING) — NOWA KATEGORIA PRACY ====================
-- Dodaje EDGE_BANDING jako osobną kategorię (nie MILLING — frezowanie to wiercenia/wpusty, nie oklejanie).
-- Ilość = łączna długość okleiny w metrach dla danej szafki/projektu.

-- ==================== PRICE ENTRY ====================
INSERT INTO price_entry (id, unit, currency, current_price)
VALUES
    (67, 'm', 'PLN', 3.50);   -- EDGE_BANDING (oklejanie krawędzi) — cena za metr bieżący

-- ==================== JOB (KATEGORIA) ====================
INSERT INTO job (id, code, category, translation_key)
VALUES (3, 'EDGE_BANDING', 'EDGE_BANDING', 'JOB_CATEGORY.EDGE_BANDING');

-- ==================== JOB VARIANT ====================
INSERT INTO job_variant (id, job_id, variant_code, unit, thickness_threshold_mm, material_id, price_entry_id,
                         translation_key)
VALUES
    -- EDGE_BANDING (job_id=3)
    (5, 3, 'EDGE_BANDING', 'm', NULL, NULL, 67, 'EDGE_BANDING_TYPE.EDGE_BANDING');

-- ==================== TRANSLATIONS ====================
INSERT INTO translation (translation_key, lang, value)
VALUES ('JOB_CATEGORY.EDGE_BANDING',       'PL', 'Oklejanie krawędzi'),
       ('JOB_CATEGORY.EDGE_BANDING',       'EN', 'Edge banding'),
       ('EDGE_BANDING_TYPE.EDGE_BANDING',  'PL', 'Oklejanie krawędzi'),
       ('EDGE_BANDING_TYPE.EDGE_BANDING',  'EN', 'Edge banding');

-- ==================== SEQUENCE UPDATES ====================
SELECT setval('price_entry_id_seq', (SELECT MAX(id) FROM price_entry));
SELECT setval('job_id_seq',         (SELECT MAX(id) FROM job));
SELECT setval('job_variant_id_seq', (SELECT MAX(id) FROM job_variant));
