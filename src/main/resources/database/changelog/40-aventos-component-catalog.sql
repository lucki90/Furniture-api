--liquibase formatted sql
--changeset furniture:40

-- ============================================
-- BLUM AVENTOS - seed katalogu komponentow
--
-- Cel:
-- 1) zaszczepic warianty component_variant dla mechanizmow Aventos,
-- 2) dodac translation_key dla wszystkich modeli / ramion / zawiasow HF top,
-- 3) zalozyc price_entry z realnymi (orientacyjnymi) cenami rynkowymi 2026-06-12,
--    do doprecyzowania z dystrybutorem przy wdrozeniu produkcyjnym.
--
-- Zakres:
-- - HK top: 22K2300 / 22K2500 / 22K2700 / 22K2900
-- - HK-S:   20K2B00.06 / 20K2B00T06 / 20K2C00.06 / 20K2C00T06 / 20K2E00.06 / 20K2E00T06
-- - HF top: 22F2201 / 22F2501 / 22F2801 + ramiona 22F3201 / 22F3501 / 22F3901
-- - HF top hinges: BLUM_CLIP_TOP_120 / BLUM_CENTER_FINGER_SAFETY
--
-- Explicit IDs:
-- - price_entry:      300-326
-- - component_variant 300-326
-- ============================================

-- ==================== PRICE ENTRY ====================
-- Ceny orientacyjne (2026-06-12, środek widełek z publicznych ofert PL — Bagart/Meblownia/Marecki/Stolmet).
-- Semantyka: mechanizmy i ramiona = cena za KOMPLET (para L+P, w BOM quantity=1 na front),
-- zawiasy = cena za SZTUKĘ. Do doprecyzowania z dystrybutorem przy wdrożeniu produkcyjnym.
INSERT INTO price_entry (id, unit, currency, current_price)
VALUES (300, 'GENERAL.UNIT_PIECE', 'PLN', 190.00), -- Aventos HK top 22K2300 (185-195 zl/kpl)
       (301, 'GENERAL.UNIT_PIECE', 'PLN', 202.00), -- Aventos HK top 22K2500 (193-211 zl/kpl)
       (302, 'GENERAL.UNIT_PIECE', 'PLN', 227.00), -- Aventos HK top 22K2700 (194-260 zl/kpl)
       (303, 'GENERAL.UNIT_PIECE', 'PLN', 238.50), -- Aventos HK top 22K2900 (227-250 zl/kpl)
       (304, 'GENERAL.UNIT_PIECE', 'PLN', 102.50), -- Aventos HK-S 20K2B00.06 (95-110 zl/kpl)
       (305, 'GENERAL.UNIT_PIECE', 'PLN', 114.00), -- Aventos HK-S Tip-On 20K2B00T06 (106-122 zl/kpl)
       (306, 'GENERAL.UNIT_PIECE', 'PLN', 113.00), -- Aventos HK-S 20K2C00.06 (94-132 zl/kpl)
       (307, 'GENERAL.UNIT_PIECE', 'PLN', 118.00), -- Aventos HK-S Tip-On 20K2C00T06 (102-134 zl/kpl)
       (308, 'GENERAL.UNIT_PIECE', 'PLN', 104.50), -- Aventos HK-S 20K2E00.06 (91-118 zl/kpl)
       (309, 'GENERAL.UNIT_PIECE', 'PLN', 108.00), -- Aventos HK-S Tip-On 20K2E00T06 (97-119 zl/kpl)
       (310, 'GENERAL.UNIT_PIECE', 'PLN', 255.00), -- Aventos HF top 22F2201 (240-270 zl/para, szacunek)
       (311, 'GENERAL.UNIT_PIECE', 'PLN', 267.00), -- Aventos HF top 22F2501 (ok. 267 zl/para)
       (312, 'GENERAL.UNIT_PIECE', 'PLN', 293.00), -- Aventos HF top 22F2801 (ok. 293 zl/para)
       (313, 'GENERAL.UNIT_PIECE', 'PLN', 105.00), -- Aventos HF top arm 22F3201 (90-120 zl/para)
       (314, 'GENERAL.UNIT_PIECE', 'PLN', 147.50), -- Aventos HF top arm 22F3501 (145-150 zl/para)
       (315, 'GENERAL.UNIT_PIECE', 'PLN', 180.00), -- Aventos HF top arm 22F3901 (ok. 180 zl/para)
       (316, 'GENERAL.UNIT_PIECE', 'PLN', 6.90),   -- Blum CLIP top 120 (70T5550.TL, 5.70-8.10 zl/szt)
       (317, 'GENERAL.UNIT_PIECE', 'PLN', 11.70),  -- Blum center hinge with finger safety (78Z5500T)
       (318, 'GENERAL.UNIT_PIECE', 'PLN', 51.25),  -- Aventos HK-S 20K2B00.06 single mechanism (1/2 kpl)
       (319, 'GENERAL.UNIT_PIECE', 'PLN', 57.00),  -- Aventos HK-S Tip-On 20K2B00T06 single mechanism (1/2 kpl)
       (320, 'GENERAL.UNIT_PIECE', 'PLN', 56.50),  -- Aventos HK-S 20K2C00.06 single mechanism (1/2 kpl)
       (321, 'GENERAL.UNIT_PIECE', 'PLN', 59.00),  -- Aventos HK-S Tip-On 20K2C00T06 single mechanism (1/2 kpl)
       (322, 'GENERAL.UNIT_PIECE', 'PLN', 52.25),  -- Aventos HK-S 20K2E00.06 single mechanism (1/2 kpl)
       (323, 'GENERAL.UNIT_PIECE', 'PLN', 54.00),  -- Aventos HK-S Tip-On 20K2E00T06 single mechanism (1/2 kpl)
       (324, 'GENERAL.UNIT_PIECE', 'PLN', 127.50), -- Aventos HF top 22F2201 single mechanism (1/2 pary)
       (325, 'GENERAL.UNIT_PIECE', 'PLN', 133.50), -- Aventos HF top 22F2501 single mechanism (1/2 pary)
       (326, 'GENERAL.UNIT_PIECE', 'PLN', 146.50);
-- Aventos HF top 22F2801 single mechanism (1/2 pary)

-- ==================== COMPONENT VARIANTS ====================
-- component_id=2 -> LIFT
-- component_id=1 -> HINGE
INSERT INTO component_variant (id, component_id, model_code, additional_info, price_entry_id, translation_key)
VALUES
    -- HK top
    (300, 2, '22K2300', 'LF 420-1610', 300, 'LIFT_TYPE.AVENTOS_HK_TOP_22K2300'),
    (301, 2, '22K2500', 'LF 930-2800', 301, 'LIFT_TYPE.AVENTOS_HK_TOP_22K2500'),
    (302, 2, '22K2700', 'LF 1730-5200', 302, 'LIFT_TYPE.AVENTOS_HK_TOP_22K2700'),
    (303, 2, '22K2900', 'LF 3200-9000', 303, 'LIFT_TYPE.AVENTOS_HK_TOP_22K2900'),

    -- HK-S
    (304, 2, '20K2B00.06', 'LF 220-500', 304, 'LIFT_TYPE.AVENTOS_HK_S_20K2B00_06'),
    (305, 2, '20K2B00T06', 'Tip-On, LF 220-500', 305, 'LIFT_TYPE.AVENTOS_HK_S_20K2B00T06'),
    (306, 2, '20K2C00.06', 'LF 400-1000', 306, 'LIFT_TYPE.AVENTOS_HK_S_20K2C00_06'),
    (307, 2, '20K2C00T06', 'Tip-On, LF 400-1000', 307, 'LIFT_TYPE.AVENTOS_HK_S_20K2C00T06'),
    (308, 2, '20K2E00.06', 'LF 960-2215', 308, 'LIFT_TYPE.AVENTOS_HK_S_20K2E00_06'),
    (309, 2, '20K2E00T06', 'Tip-On, LF 960-2215', 309, 'LIFT_TYPE.AVENTOS_HK_S_20K2E00T06'),

    -- HF top mechanisms
    (310, 2, '22F2201', 'LF 1350-6750', 310, 'LIFT_TYPE.AVENTOS_HF_TOP_22F2201'),
    (311, 2, '22F2501', 'LF 2700-13500', 311, 'LIFT_TYPE.AVENTOS_HF_TOP_22F2501'),
    (312, 2, '22F2801', 'LF 10000-19300', 312, 'LIFT_TYPE.AVENTOS_HF_TOP_22F2801'),

    -- Third mechanism single-piece pricing variants (used only for additional marked BOM line)
    (318, 2, '20K2B00.06_SINGLE', 'Single third mechanism, LF 220-500', 318,
     'LIFT_TYPE.AVENTOS_HK_S_20K2B00_06_SINGLE'),
    (319, 2, '20K2B00T06_SINGLE', 'Single third mechanism Tip-On, LF 220-500', 319,
     'LIFT_TYPE.AVENTOS_HK_S_20K2B00T06_SINGLE'),
    (320, 2, '20K2C00.06_SINGLE', 'Single third mechanism, LF 400-1000', 320,
     'LIFT_TYPE.AVENTOS_HK_S_20K2C00_06_SINGLE'),
    (321, 2, '20K2C00T06_SINGLE', 'Single third mechanism Tip-On, LF 400-1000', 321,
     'LIFT_TYPE.AVENTOS_HK_S_20K2C00T06_SINGLE'),
    (322, 2, '20K2E00.06_SINGLE', 'Single third mechanism, LF 960-2215', 322,
     'LIFT_TYPE.AVENTOS_HK_S_20K2E00_06_SINGLE'),
    (323, 2, '20K2E00T06_SINGLE', 'Single third mechanism Tip-On, LF 960-2215', 323,
     'LIFT_TYPE.AVENTOS_HK_S_20K2E00T06_SINGLE'),
    (324, 2, '22F2201_SINGLE', 'Single third mechanism, LF 1350-6750', 324, 'LIFT_TYPE.AVENTOS_HF_TOP_22F2201_SINGLE'),
    (325, 2, '22F2501_SINGLE', 'Single third mechanism, LF 2700-13500', 325, 'LIFT_TYPE.AVENTOS_HF_TOP_22F2501_SINGLE'),
    (326, 2, '22F2801_SINGLE', 'Single third mechanism, LF 10000-19300', 326,
     'LIFT_TYPE.AVENTOS_HF_TOP_22F2801_SINGLE'),

    -- HF top arms
    (313, 2, '22F3201', 'Arm, KH 480-610', 313, 'LIFT_TYPE.AVENTOS_HF_TOP_ARM_22F3201'),
    (314, 2, '22F3501', 'Arm, KH 600-910', 314, 'LIFT_TYPE.AVENTOS_HF_TOP_ARM_22F3501'),
    (315, 2, '22F3901', 'Arm, KH 840-1200', 315, 'LIFT_TYPE.AVENTOS_HF_TOP_ARM_22F3901'),

    -- HF top dedicated hinges
    (316, 1, 'BLUM_CLIP_TOP_120', 'HF top upper hinge', 316, 'HINGE_TYPE.BLUM_CLIP_TOP_120'),
    (317, 1, 'BLUM_CENTER_FINGER_SAFETY', 'HF top center hinge with finger safety', 317,
     'HINGE_TYPE.BLUM_CENTER_FINGER_SAFETY');

-- ==================== TRANSLATIONS ====================
INSERT INTO translation (translation_key, lang, value)
VALUES ('LIFT_TYPE.AVENTOS_HK_TOP_22K2300', 'PL', 'Blum Aventos HK top 22K2300'),
       ('LIFT_TYPE.AVENTOS_HK_TOP_22K2300', 'EN', 'Blum Aventos HK top 22K2300'),
       ('LIFT_TYPE.AVENTOS_HK_TOP_22K2500', 'PL', 'Blum Aventos HK top 22K2500'),
       ('LIFT_TYPE.AVENTOS_HK_TOP_22K2500', 'EN', 'Blum Aventos HK top 22K2500'),
       ('LIFT_TYPE.AVENTOS_HK_TOP_22K2700', 'PL', 'Blum Aventos HK top 22K2700'),
       ('LIFT_TYPE.AVENTOS_HK_TOP_22K2700', 'EN', 'Blum Aventos HK top 22K2700'),
       ('LIFT_TYPE.AVENTOS_HK_TOP_22K2900', 'PL', 'Blum Aventos HK top 22K2900'),
       ('LIFT_TYPE.AVENTOS_HK_TOP_22K2900', 'EN', 'Blum Aventos HK top 22K2900'),

       ('LIFT_TYPE.AVENTOS_HK_S_20K2B00_06', 'PL', 'Blum Aventos HK-S 20K2B00.06'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2B00_06', 'EN', 'Blum Aventos HK-S 20K2B00.06'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2B00T06', 'PL', 'Blum Aventos HK-S Tip-On 20K2B00T06'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2B00T06', 'EN', 'Blum Aventos HK-S Tip-On 20K2B00T06'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2C00_06', 'PL', 'Blum Aventos HK-S 20K2C00.06'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2C00_06', 'EN', 'Blum Aventos HK-S 20K2C00.06'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2C00T06', 'PL', 'Blum Aventos HK-S Tip-On 20K2C00T06'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2C00T06', 'EN', 'Blum Aventos HK-S Tip-On 20K2C00T06'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2E00_06', 'PL', 'Blum Aventos HK-S 20K2E00.06'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2E00_06', 'EN', 'Blum Aventos HK-S 20K2E00.06'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2E00T06', 'PL', 'Blum Aventos HK-S Tip-On 20K2E00T06'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2E00T06', 'EN', 'Blum Aventos HK-S Tip-On 20K2E00T06'),

       ('LIFT_TYPE.AVENTOS_HK_S_20K2B00_06_SINGLE', 'PL', 'Blum Aventos HK-S 20K2B00.06 - trzeci mechanizm'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2B00_06_SINGLE', 'EN', 'Blum Aventos HK-S 20K2B00.06 - third mechanism'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2B00T06_SINGLE', 'PL', 'Blum Aventos HK-S Tip-On 20K2B00T06 - trzeci mechanizm'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2B00T06_SINGLE', 'EN', 'Blum Aventos HK-S Tip-On 20K2B00T06 - third mechanism'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2C00_06_SINGLE', 'PL', 'Blum Aventos HK-S 20K2C00.06 - trzeci mechanizm'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2C00_06_SINGLE', 'EN', 'Blum Aventos HK-S 20K2C00.06 - third mechanism'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2C00T06_SINGLE', 'PL', 'Blum Aventos HK-S Tip-On 20K2C00T06 - trzeci mechanizm'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2C00T06_SINGLE', 'EN', 'Blum Aventos HK-S Tip-On 20K2C00T06 - third mechanism'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2E00_06_SINGLE', 'PL', 'Blum Aventos HK-S 20K2E00.06 - trzeci mechanizm'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2E00_06_SINGLE', 'EN', 'Blum Aventos HK-S 20K2E00.06 - third mechanism'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2E00T06_SINGLE', 'PL', 'Blum Aventos HK-S Tip-On 20K2E00T06 - trzeci mechanizm'),
       ('LIFT_TYPE.AVENTOS_HK_S_20K2E00T06_SINGLE', 'EN', 'Blum Aventos HK-S Tip-On 20K2E00T06 - third mechanism'),

       ('LIFT_TYPE.AVENTOS_HF_TOP_22F2201', 'PL', 'Blum Aventos HF top 22F2201'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_22F2201', 'EN', 'Blum Aventos HF top 22F2201'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_22F2501', 'PL', 'Blum Aventos HF top 22F2501'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_22F2501', 'EN', 'Blum Aventos HF top 22F2501'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_22F2801', 'PL', 'Blum Aventos HF top 22F2801'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_22F2801', 'EN', 'Blum Aventos HF top 22F2801'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_22F2201_SINGLE', 'PL', 'Blum Aventos HF top 22F2201 - trzeci mechanizm'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_22F2201_SINGLE', 'EN', 'Blum Aventos HF top 22F2201 - third mechanism'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_22F2501_SINGLE', 'PL', 'Blum Aventos HF top 22F2501 - trzeci mechanizm'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_22F2501_SINGLE', 'EN', 'Blum Aventos HF top 22F2501 - third mechanism'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_22F2801_SINGLE', 'PL', 'Blum Aventos HF top 22F2801 - trzeci mechanizm'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_22F2801_SINGLE', 'EN', 'Blum Aventos HF top 22F2801 - third mechanism'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_ARM_22F3201', 'PL', 'Blum Aventos HF top ramię 22F3201'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_ARM_22F3201', 'EN', 'Blum Aventos HF top arm 22F3201'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_ARM_22F3501', 'PL', 'Blum Aventos HF top ramię 22F3501'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_ARM_22F3501', 'EN', 'Blum Aventos HF top arm 22F3501'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_ARM_22F3901', 'PL', 'Blum Aventos HF top ramię 22F3901'),
       ('LIFT_TYPE.AVENTOS_HF_TOP_ARM_22F3901', 'EN', 'Blum Aventos HF top arm 22F3901'),

       ('HINGE_TYPE.BLUM_CLIP_TOP_120', 'PL', 'Blum CLIP top 120°'),
       ('HINGE_TYPE.BLUM_CLIP_TOP_120', 'EN', 'Blum CLIP top 120°'),
       ('HINGE_TYPE.BLUM_CENTER_FINGER_SAFETY', 'PL', 'Blum zawias środkowy HF top z zabezpieczeniem palców'),
       ('HINGE_TYPE.BLUM_CENTER_FINGER_SAFETY', 'EN', 'Blum HF top centre hinge with finger safety'),

       -- Slownik wyboru rodziny mechanizmu podnosnika klapy (UPPER_LIFT_UP) — etykiety dla dropdownu na froncie
       ('LIFT_MECHANISM_TYPE.GAS_GTV', 'PL', 'Podnośnik gazowy (GTV)'),
       ('LIFT_MECHANISM_TYPE.GAS_GTV', 'EN', 'Gas lift (GTV)'),
       ('LIFT_MECHANISM_TYPE.AVENTOS_HK_TOP', 'PL', 'Aventos HK top'),
       ('LIFT_MECHANISM_TYPE.AVENTOS_HK_TOP', 'EN', 'Aventos HK top'),
       ('LIFT_MECHANISM_TYPE.AVENTOS_HK_S', 'PL', 'Aventos HK-S'),
       ('LIFT_MECHANISM_TYPE.AVENTOS_HK_S', 'EN', 'Aventos HK-S'),
       ('LIFT_MECHANISM_TYPE.AVENTOS_HF_TOP', 'PL', 'Aventos HF top (front składany)'),
       ('LIFT_MECHANISM_TYPE.AVENTOS_HF_TOP', 'EN',
        'Aventos HF top (bi-fold front)') ON CONFLICT (translation_key, lang) DO NOTHING;

-- ==================== SEQUENCE RESET ====================
SELECT setval('price_entry_id_seq', (SELECT MAX(id) FROM price_entry));
SELECT setval('component_variant_id_seq', (SELECT MAX(id) FROM component_variant));
