-- ==================== SZAFKI NAROŻNE — ZAWIASY I MECHANIZMY ====================
-- Nowe komponenty: zawias bifold (do harmonijki) + mechanizmy szafek narożnych
-- (Magic Corner, Karuzela 270°, Karuzela 360°, Narożnik ślepy, Le Mans)

-- ==================== PRICE ENTRIES ====================
-- BLIND_CORNER nie ma osobnego mechanizmu (tylko front uchylny na standardowych zawiasach)
-- Iter.6 (2026-05-29): MAGIC_CORNER → COMFORT/STANDARD, LE_MANS → I/II (taksonomia producenta, hard-migrate).
INSERT INTO price_entry (id, unit, currency, current_price)
VALUES (62, 'GENERAL.UNIT_PIECE', 'PLN', 18.00),   -- BLUM_BIFOLD_170 hinge (zawias harmonijkowy 170°)
       (63, 'GENERAL.UNIT_PIECE', 'PLN', 350.00),  -- MAGIC_CORNER_COMFORT mechanism
       (64, 'GENERAL.UNIT_PIECE', 'PLN', 280.00),  -- CAROUSEL_270 mechanism (karuzela 270°)
       (65, 'GENERAL.UNIT_PIECE', 'PLN', 320.00),  -- CAROUSEL_360 mechanism (karuzela 360°)
       (66, 'GENERAL.UNIT_PIECE', 'PLN', 380.00),  -- LE_MANS_I mechanism
       (100, 'GENERAL.UNIT_PIECE', 'PLN', 330.00), -- MAGIC_CORNER_STANDARD mechanism
       (101, 'GENERAL.UNIT_PIECE', 'PLN', 410.00);
-- LE_MANS_II mechanism (wyższy system)

-- ==================== COMPONENT — CORNER_MECHANISM ====================
INSERT INTO component (id, code, category, translation_key)
VALUES (10, 'CORNER_MECHANISM', 'CORNER_MECHANISM', 'COMPONENT_CATEGORY.CORNER_MECHANISM');

-- ==================== COMPONENT VARIANTS ====================
INSERT INTO component_variant (id, component_id, model_code, additional_info, price_entry_id, translation_key)
VALUES
    -- HINGE (component_id=1) — zawias bifold 170°
    (41, 1, 'BLUM_BIFOLD_170', NULL, 62, 'HINGE_TYPE.BLUM_BIFOLD_170'),
    -- CORNER_MECHANISM (component_id=10) — tylko mechanizmy wymagające osobnego akcesorium
    (42, 10, 'MAGIC_CORNER_COMFORT', NULL, 63, 'CORNER_MECHANISM.MAGIC_CORNER_COMFORT'),
    (43, 10, 'CAROUSEL_270', NULL, 64, 'CORNER_MECHANISM.CAROUSEL_270'),
    (44, 10, 'CAROUSEL_360', NULL, 65, 'CORNER_MECHANISM.CAROUSEL_360'),
    (45, 10, 'LE_MANS_I', NULL, 66, 'CORNER_MECHANISM.LE_MANS_I'),
    (100, 10, 'MAGIC_CORNER_STANDARD', NULL, 100, 'CORNER_MECHANISM.MAGIC_CORNER_STANDARD'),
    (101, 10, 'LE_MANS_II', NULL, 101, 'CORNER_MECHANISM.LE_MANS_II');
-- BLIND_CORNER pominięty — front uchylny na standardowych zawiasach, brak osobnego komponentu

-- ==================== TŁUMACZENIA ====================

-- Kategoria komponentu
INSERT INTO translation (translation_key, lang, value)
VALUES ('COMPONENT_CATEGORY.CORNER_MECHANISM', 'PL', 'Mechanizm narożny'),
       ('COMPONENT_CATEGORY.CORNER_MECHANISM', 'EN', 'Corner mechanism');

-- Zawias bifold 170°
INSERT INTO translation (translation_key, lang, value)
VALUES ('HINGE_TYPE.BLUM_BIFOLD_170', 'PL', 'Blum 170° harmonijka'),
       ('HINGE_TYPE.BLUM_BIFOLD_170', 'EN', 'Blum 170° bifold hinge');

-- Mechanizmy narożne (wszystkie opcje słownikowe formularza)
INSERT INTO translation (translation_key, lang, value)
VALUES ('CORNER_MECHANISM.FIXED_SHELVES', 'PL', 'Półki stałe'),
       ('CORNER_MECHANISM.FIXED_SHELVES', 'EN', 'Fixed shelves'),
       ('CORNER_MECHANISM.CAROUSEL_270', 'PL', 'Karuzela 270°'),
       ('CORNER_MECHANISM.CAROUSEL_270', 'EN', 'Carousel 270°'),
       ('CORNER_MECHANISM.CAROUSEL_360', 'PL', 'Karuzela 360°'),
       ('CORNER_MECHANISM.CAROUSEL_360', 'EN', 'Carousel 360°'),
       ('CORNER_MECHANISM.MAGIC_CORNER_COMFORT', 'PL', 'Magic Corner Comfort'),
       ('CORNER_MECHANISM.MAGIC_CORNER_COMFORT', 'EN', 'Magic Corner Comfort'),
       ('CORNER_MECHANISM.MAGIC_CORNER_STANDARD', 'PL', 'Magic Corner Standard'),
       ('CORNER_MECHANISM.MAGIC_CORNER_STANDARD', 'EN', 'Magic Corner Standard'),
       ('CORNER_MECHANISM.LE_MANS_I', 'PL', 'Fasolka (Le Mans I)'),
       ('CORNER_MECHANISM.LE_MANS_I', 'EN', 'Le Mans I'),
       ('CORNER_MECHANISM.LE_MANS_II', 'PL', 'Fasolka (Le Mans II)'),
       ('CORNER_MECHANISM.LE_MANS_II', 'EN', 'Le Mans II'),
       ('CORNER_MECHANISM.BLIND_CORNER', 'PL', 'Ślepy narożnik (front uchylny)'),
       ('CORNER_MECHANISM.BLIND_CORNER', 'EN', 'Blind corner'),
       ('CORNER_MECHANISM.NONE', 'PL', 'Brak (pusta)'),
       ('CORNER_MECHANISM.NONE', 'EN', 'None (empty)');

-- ==================== SEQUENCE RESET ====================
SELECT setval('price_entry_id_seq', (SELECT MAX(id) FROM price_entry));
SELECT setval('component_variant_id_seq', (SELECT MAX(id) FROM component_variant));
SELECT setval('component_id_seq', (SELECT MAX(id) FROM component));
