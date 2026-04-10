-- ==================== SZAFKA Z OCIEKACZEM — SYSTEM OCIEKACZA ====================
-- Nowe komponenty: system ociekacza w 5 standardowych rozmiarach
-- Rozmiary odpowiadają standardom producentów (REJS, PEKA, KESSEBÖHMER, METALTEX)

-- ==================== PRICE ENTRIES ====================
INSERT INTO price_entry (id, unit, currency, current_price)
VALUES (68, 'GENERAL.UNIT_PIECE', 'PLN', 120.00), -- System ociekacza 400mm
       (69, 'GENERAL.UNIT_PIECE', 'PLN', 140.00), -- System ociekacza 500mm
       (70, 'GENERAL.UNIT_PIECE', 'PLN', 160.00), -- System ociekacza 600mm
       (71, 'GENERAL.UNIT_PIECE', 'PLN', 200.00), -- System ociekacza 800mm
       (72, 'GENERAL.UNIT_PIECE', 'PLN', 220.00);
-- System ociekacza 900mm

-- ==================== COMPONENT — DRAINER_SYSTEM ====================
INSERT INTO component (id, code, category, translation_key)
VALUES (11, 'DRAINER_SYSTEM', 'DRAINER_SYSTEM', 'COMPONENT_CATEGORY.DRAINER_SYSTEM');

-- ==================== COMPONENT VARIANTS ====================
INSERT INTO component_variant (id, component_id, model_code, additional_info, price_entry_id, translation_key)
VALUES (46, 11, 'DRAINER_SYSTEM_400', NULL, 68, 'DRAINER_SYSTEM.400'),
       (47, 11, 'DRAINER_SYSTEM_500', NULL, 69, 'DRAINER_SYSTEM.500'),
       (48, 11, 'DRAINER_SYSTEM_600', NULL, 70, 'DRAINER_SYSTEM.600'),
       (49, 11, 'DRAINER_SYSTEM_800', NULL, 71, 'DRAINER_SYSTEM.800'),
       (50, 11, 'DRAINER_SYSTEM_900', NULL, 72, 'DRAINER_SYSTEM.900');

-- ==================== TŁUMACZENIA ====================

-- Kategoria komponentu
INSERT INTO translation (translation_key, lang, value)
VALUES ('COMPONENT_CATEGORY.DRAINER_SYSTEM', 'PL', 'System ociekacza'),
       ('COMPONENT_CATEGORY.DRAINER_SYSTEM', 'EN', 'Drainer system');

-- Warianty systemu ociekacza
INSERT INTO translation (translation_key, lang, value)
VALUES ('DRAINER_SYSTEM.400', 'PL', 'System ociekacza 400mm'),
       ('DRAINER_SYSTEM.400', 'EN', 'Drainer system 400mm'),
       ('DRAINER_SYSTEM.500', 'PL', 'System ociekacza 500mm'),
       ('DRAINER_SYSTEM.500', 'EN', 'Drainer system 500mm'),
       ('DRAINER_SYSTEM.600', 'PL', 'System ociekacza 600mm'),
       ('DRAINER_SYSTEM.600', 'EN', 'Drainer system 600mm'),
       ('DRAINER_SYSTEM.800', 'PL', 'System ociekacza 800mm'),
       ('DRAINER_SYSTEM.800', 'EN', 'Drainer system 800mm'),
       ('DRAINER_SYSTEM.900', 'PL', 'System ociekacza 900mm'),
       ('DRAINER_SYSTEM.900', 'EN', 'Drainer system 900mm');

-- ==================== SEQUENCE RESET ====================
SELECT setval('price_entry_id_seq', (SELECT MAX(id) FROM price_entry));
SELECT setval('component_variant_id_seq', (SELECT MAX(id) FROM component_variant));
SELECT setval('component_id_seq', (SELECT MAX(id) FROM component));
