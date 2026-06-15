--liquibase formatted sql
--changeset furniture:37

-- ============================================
-- ANTARO TANDEMBOX — warianty wysokosci prowadnic (N / M / K / C / D)
--
-- Blum Antaro Tandembox produkuje prowadnice w 5 typach wysokosci:
--   N (back  69 mm) — niska szuflada / szuflada szybowa
--   M (back  84 mm) — typowa pod-piekarnikowa
--   K (back 116 mm) — srednia
--   C (back 167 mm) — wyzsza
--   D (back 199 mm) — najwyzsza
--
-- Dla kazdej wysokosci dostepny jest pelen zakres dlugosci (NL): 270, 300, 350, 400, 450, 500, 550, 600 mm.
-- Razem: 5 wysokosci x 8 dlugosci = 40 wariantow.
--
-- Algorytm doboru typu wysokosci na podstawie wysokosci frontu — patrz AntaroHeightTypeEnum + AntaroBlumDrawerCalc.
--
-- Stare warianty bez typu wysokosci (id 33-40 z formatem "ANTARO_TANDEMBOX_300_mm") zostaly usuniete z seedu
-- (changeset 09 + 10) jako legacy — kalkulator ich nie uzywa. Wymaga resetu lokalnej bazy.
--
-- Explicit IDs: zakres 250-289 (40 wariantow) + 250-289 dla price_entry (po 0.00 PLN domyslnie).
-- ============================================

-- PRICE ENTRY (40 wpisow, kazdy 0.00 PLN — uzytkownik ustala ceny per region/dostawca w panelu Settings)
INSERT INTO price_entry (id, unit, currency, current_price)
VALUES
    -- N (back 69 mm)
    (250, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (251, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (252, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (253, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (254, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (255, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (256, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (257, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    -- M (back 84 mm)
    (258, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (259, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (260, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (261, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (262, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (263, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (264, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (265, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    -- K (back 116 mm)
    (266, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (267, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (268, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (269, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (270, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (271, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (272, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (273, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    -- C (back 167 mm)
    (274, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (275, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (276, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (277, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (278, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (279, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (280, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (281, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    -- D (back 199 mm)
    (282, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (283, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (284, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (285, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (286, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (287, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (288, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
    (289, 'GENERAL.UNIT_PIECE', 'PLN', 0.00);

-- COMPONENT VARIANT (40 wpisow, component_id=7 = DRAWER)
INSERT INTO component_variant (id, component_id, model_code, additional_info, price_entry_id, translation_key)
VALUES
    -- N (back 69 mm) — niska szuflada szybowa
    (250, 7, 'ANTARO_TANDEMBOX_N_270_mm', NULL, 250, 'DRAWER.ANTARO_TANDEMBOX_N_270_mm'),
    (251, 7, 'ANTARO_TANDEMBOX_N_300_mm', NULL, 251, 'DRAWER.ANTARO_TANDEMBOX_N_300_mm'),
    (252, 7, 'ANTARO_TANDEMBOX_N_350_mm', NULL, 252, 'DRAWER.ANTARO_TANDEMBOX_N_350_mm'),
    (253, 7, 'ANTARO_TANDEMBOX_N_400_mm', NULL, 253, 'DRAWER.ANTARO_TANDEMBOX_N_400_mm'),
    (254, 7, 'ANTARO_TANDEMBOX_N_450_mm', NULL, 254, 'DRAWER.ANTARO_TANDEMBOX_N_450_mm'),
    (255, 7, 'ANTARO_TANDEMBOX_N_500_mm', NULL, 255, 'DRAWER.ANTARO_TANDEMBOX_N_500_mm'),
    (256, 7, 'ANTARO_TANDEMBOX_N_550_mm', NULL, 256, 'DRAWER.ANTARO_TANDEMBOX_N_550_mm'),
    (257, 7, 'ANTARO_TANDEMBOX_N_600_mm', NULL, 257, 'DRAWER.ANTARO_TANDEMBOX_N_600_mm'),
    -- M (back 84 mm)
    (258, 7, 'ANTARO_TANDEMBOX_M_270_mm', NULL, 258, 'DRAWER.ANTARO_TANDEMBOX_M_270_mm'),
    (259, 7, 'ANTARO_TANDEMBOX_M_300_mm', NULL, 259, 'DRAWER.ANTARO_TANDEMBOX_M_300_mm'),
    (260, 7, 'ANTARO_TANDEMBOX_M_350_mm', NULL, 260, 'DRAWER.ANTARO_TANDEMBOX_M_350_mm'),
    (261, 7, 'ANTARO_TANDEMBOX_M_400_mm', NULL, 261, 'DRAWER.ANTARO_TANDEMBOX_M_400_mm'),
    (262, 7, 'ANTARO_TANDEMBOX_M_450_mm', NULL, 262, 'DRAWER.ANTARO_TANDEMBOX_M_450_mm'),
    (263, 7, 'ANTARO_TANDEMBOX_M_500_mm', NULL, 263, 'DRAWER.ANTARO_TANDEMBOX_M_500_mm'),
    (264, 7, 'ANTARO_TANDEMBOX_M_550_mm', NULL, 264, 'DRAWER.ANTARO_TANDEMBOX_M_550_mm'),
    (265, 7, 'ANTARO_TANDEMBOX_M_600_mm', NULL, 265, 'DRAWER.ANTARO_TANDEMBOX_M_600_mm'),
    -- K (back 116 mm)
    (266, 7, 'ANTARO_TANDEMBOX_K_270_mm', NULL, 266, 'DRAWER.ANTARO_TANDEMBOX_K_270_mm'),
    (267, 7, 'ANTARO_TANDEMBOX_K_300_mm', NULL, 267, 'DRAWER.ANTARO_TANDEMBOX_K_300_mm'),
    (268, 7, 'ANTARO_TANDEMBOX_K_350_mm', NULL, 268, 'DRAWER.ANTARO_TANDEMBOX_K_350_mm'),
    (269, 7, 'ANTARO_TANDEMBOX_K_400_mm', NULL, 269, 'DRAWER.ANTARO_TANDEMBOX_K_400_mm'),
    (270, 7, 'ANTARO_TANDEMBOX_K_450_mm', NULL, 270, 'DRAWER.ANTARO_TANDEMBOX_K_450_mm'),
    (271, 7, 'ANTARO_TANDEMBOX_K_500_mm', NULL, 271, 'DRAWER.ANTARO_TANDEMBOX_K_500_mm'),
    (272, 7, 'ANTARO_TANDEMBOX_K_550_mm', NULL, 272, 'DRAWER.ANTARO_TANDEMBOX_K_550_mm'),
    (273, 7, 'ANTARO_TANDEMBOX_K_600_mm', NULL, 273, 'DRAWER.ANTARO_TANDEMBOX_K_600_mm'),
    -- C (back 167 mm)
    (274, 7, 'ANTARO_TANDEMBOX_C_270_mm', NULL, 274, 'DRAWER.ANTARO_TANDEMBOX_C_270_mm'),
    (275, 7, 'ANTARO_TANDEMBOX_C_300_mm', NULL, 275, 'DRAWER.ANTARO_TANDEMBOX_C_300_mm'),
    (276, 7, 'ANTARO_TANDEMBOX_C_350_mm', NULL, 276, 'DRAWER.ANTARO_TANDEMBOX_C_350_mm'),
    (277, 7, 'ANTARO_TANDEMBOX_C_400_mm', NULL, 277, 'DRAWER.ANTARO_TANDEMBOX_C_400_mm'),
    (278, 7, 'ANTARO_TANDEMBOX_C_450_mm', NULL, 278, 'DRAWER.ANTARO_TANDEMBOX_C_450_mm'),
    (279, 7, 'ANTARO_TANDEMBOX_C_500_mm', NULL, 279, 'DRAWER.ANTARO_TANDEMBOX_C_500_mm'),
    (280, 7, 'ANTARO_TANDEMBOX_C_550_mm', NULL, 280, 'DRAWER.ANTARO_TANDEMBOX_C_550_mm'),
    (281, 7, 'ANTARO_TANDEMBOX_C_600_mm', NULL, 281, 'DRAWER.ANTARO_TANDEMBOX_C_600_mm'),
    -- D (back 199 mm)
    (282, 7, 'ANTARO_TANDEMBOX_D_270_mm', NULL, 282, 'DRAWER.ANTARO_TANDEMBOX_D_270_mm'),
    (283, 7, 'ANTARO_TANDEMBOX_D_300_mm', NULL, 283, 'DRAWER.ANTARO_TANDEMBOX_D_300_mm'),
    (284, 7, 'ANTARO_TANDEMBOX_D_350_mm', NULL, 284, 'DRAWER.ANTARO_TANDEMBOX_D_350_mm'),
    (285, 7, 'ANTARO_TANDEMBOX_D_400_mm', NULL, 285, 'DRAWER.ANTARO_TANDEMBOX_D_400_mm'),
    (286, 7, 'ANTARO_TANDEMBOX_D_450_mm', NULL, 286, 'DRAWER.ANTARO_TANDEMBOX_D_450_mm'),
    (287, 7, 'ANTARO_TANDEMBOX_D_500_mm', NULL, 287, 'DRAWER.ANTARO_TANDEMBOX_D_500_mm'),
    (288, 7, 'ANTARO_TANDEMBOX_D_550_mm', NULL, 288, 'DRAWER.ANTARO_TANDEMBOX_D_550_mm'),
    (289, 7, 'ANTARO_TANDEMBOX_D_600_mm', NULL, 289, 'DRAWER.ANTARO_TANDEMBOX_D_600_mm');

-- TRANSLATIONS (80 wpisow: 40 wariantow x 2 jezyki PL/EN)
INSERT INTO translation (translation_key, lang, value)
VALUES
    -- N
    ('DRAWER.ANTARO_TANDEMBOX_N_270_mm', 'PL', 'Prowadnica Blum Antaro N (h.69) 270mm'),
    ('DRAWER.ANTARO_TANDEMBOX_N_270_mm', 'EN', 'Blum Antaro N (h.69) slide 270mm'),
    ('DRAWER.ANTARO_TANDEMBOX_N_300_mm', 'PL', 'Prowadnica Blum Antaro N (h.69) 300mm'),
    ('DRAWER.ANTARO_TANDEMBOX_N_300_mm', 'EN', 'Blum Antaro N (h.69) slide 300mm'),
    ('DRAWER.ANTARO_TANDEMBOX_N_350_mm', 'PL', 'Prowadnica Blum Antaro N (h.69) 350mm'),
    ('DRAWER.ANTARO_TANDEMBOX_N_350_mm', 'EN', 'Blum Antaro N (h.69) slide 350mm'),
    ('DRAWER.ANTARO_TANDEMBOX_N_400_mm', 'PL', 'Prowadnica Blum Antaro N (h.69) 400mm'),
    ('DRAWER.ANTARO_TANDEMBOX_N_400_mm', 'EN', 'Blum Antaro N (h.69) slide 400mm'),
    ('DRAWER.ANTARO_TANDEMBOX_N_450_mm', 'PL', 'Prowadnica Blum Antaro N (h.69) 450mm'),
    ('DRAWER.ANTARO_TANDEMBOX_N_450_mm', 'EN', 'Blum Antaro N (h.69) slide 450mm'),
    ('DRAWER.ANTARO_TANDEMBOX_N_500_mm', 'PL', 'Prowadnica Blum Antaro N (h.69) 500mm'),
    ('DRAWER.ANTARO_TANDEMBOX_N_500_mm', 'EN', 'Blum Antaro N (h.69) slide 500mm'),
    ('DRAWER.ANTARO_TANDEMBOX_N_550_mm', 'PL', 'Prowadnica Blum Antaro N (h.69) 550mm'),
    ('DRAWER.ANTARO_TANDEMBOX_N_550_mm', 'EN', 'Blum Antaro N (h.69) slide 550mm'),
    ('DRAWER.ANTARO_TANDEMBOX_N_600_mm', 'PL', 'Prowadnica Blum Antaro N (h.69) 600mm'),
    ('DRAWER.ANTARO_TANDEMBOX_N_600_mm', 'EN', 'Blum Antaro N (h.69) slide 600mm'),
    -- M
    ('DRAWER.ANTARO_TANDEMBOX_M_270_mm', 'PL', 'Prowadnica Blum Antaro M (h.84) 270mm'),
    ('DRAWER.ANTARO_TANDEMBOX_M_270_mm', 'EN', 'Blum Antaro M (h.84) slide 270mm'),
    ('DRAWER.ANTARO_TANDEMBOX_M_300_mm', 'PL', 'Prowadnica Blum Antaro M (h.84) 300mm'),
    ('DRAWER.ANTARO_TANDEMBOX_M_300_mm', 'EN', 'Blum Antaro M (h.84) slide 300mm'),
    ('DRAWER.ANTARO_TANDEMBOX_M_350_mm', 'PL', 'Prowadnica Blum Antaro M (h.84) 350mm'),
    ('DRAWER.ANTARO_TANDEMBOX_M_350_mm', 'EN', 'Blum Antaro M (h.84) slide 350mm'),
    ('DRAWER.ANTARO_TANDEMBOX_M_400_mm', 'PL', 'Prowadnica Blum Antaro M (h.84) 400mm'),
    ('DRAWER.ANTARO_TANDEMBOX_M_400_mm', 'EN', 'Blum Antaro M (h.84) slide 400mm'),
    ('DRAWER.ANTARO_TANDEMBOX_M_450_mm', 'PL', 'Prowadnica Blum Antaro M (h.84) 450mm'),
    ('DRAWER.ANTARO_TANDEMBOX_M_450_mm', 'EN', 'Blum Antaro M (h.84) slide 450mm'),
    ('DRAWER.ANTARO_TANDEMBOX_M_500_mm', 'PL', 'Prowadnica Blum Antaro M (h.84) 500mm'),
    ('DRAWER.ANTARO_TANDEMBOX_M_500_mm', 'EN', 'Blum Antaro M (h.84) slide 500mm'),
    ('DRAWER.ANTARO_TANDEMBOX_M_550_mm', 'PL', 'Prowadnica Blum Antaro M (h.84) 550mm'),
    ('DRAWER.ANTARO_TANDEMBOX_M_550_mm', 'EN', 'Blum Antaro M (h.84) slide 550mm'),
    ('DRAWER.ANTARO_TANDEMBOX_M_600_mm', 'PL', 'Prowadnica Blum Antaro M (h.84) 600mm'),
    ('DRAWER.ANTARO_TANDEMBOX_M_600_mm', 'EN', 'Blum Antaro M (h.84) slide 600mm'),
    -- K
    ('DRAWER.ANTARO_TANDEMBOX_K_270_mm', 'PL', 'Prowadnica Blum Antaro K (h.116) 270mm'),
    ('DRAWER.ANTARO_TANDEMBOX_K_270_mm', 'EN', 'Blum Antaro K (h.116) slide 270mm'),
    ('DRAWER.ANTARO_TANDEMBOX_K_300_mm', 'PL', 'Prowadnica Blum Antaro K (h.116) 300mm'),
    ('DRAWER.ANTARO_TANDEMBOX_K_300_mm', 'EN', 'Blum Antaro K (h.116) slide 300mm'),
    ('DRAWER.ANTARO_TANDEMBOX_K_350_mm', 'PL', 'Prowadnica Blum Antaro K (h.116) 350mm'),
    ('DRAWER.ANTARO_TANDEMBOX_K_350_mm', 'EN', 'Blum Antaro K (h.116) slide 350mm'),
    ('DRAWER.ANTARO_TANDEMBOX_K_400_mm', 'PL', 'Prowadnica Blum Antaro K (h.116) 400mm'),
    ('DRAWER.ANTARO_TANDEMBOX_K_400_mm', 'EN', 'Blum Antaro K (h.116) slide 400mm'),
    ('DRAWER.ANTARO_TANDEMBOX_K_450_mm', 'PL', 'Prowadnica Blum Antaro K (h.116) 450mm'),
    ('DRAWER.ANTARO_TANDEMBOX_K_450_mm', 'EN', 'Blum Antaro K (h.116) slide 450mm'),
    ('DRAWER.ANTARO_TANDEMBOX_K_500_mm', 'PL', 'Prowadnica Blum Antaro K (h.116) 500mm'),
    ('DRAWER.ANTARO_TANDEMBOX_K_500_mm', 'EN', 'Blum Antaro K (h.116) slide 500mm'),
    ('DRAWER.ANTARO_TANDEMBOX_K_550_mm', 'PL', 'Prowadnica Blum Antaro K (h.116) 550mm'),
    ('DRAWER.ANTARO_TANDEMBOX_K_550_mm', 'EN', 'Blum Antaro K (h.116) slide 550mm'),
    ('DRAWER.ANTARO_TANDEMBOX_K_600_mm', 'PL', 'Prowadnica Blum Antaro K (h.116) 600mm'),
    ('DRAWER.ANTARO_TANDEMBOX_K_600_mm', 'EN', 'Blum Antaro K (h.116) slide 600mm'),
    -- C
    ('DRAWER.ANTARO_TANDEMBOX_C_270_mm', 'PL', 'Prowadnica Blum Antaro C (h.167) 270mm'),
    ('DRAWER.ANTARO_TANDEMBOX_C_270_mm', 'EN', 'Blum Antaro C (h.167) slide 270mm'),
    ('DRAWER.ANTARO_TANDEMBOX_C_300_mm', 'PL', 'Prowadnica Blum Antaro C (h.167) 300mm'),
    ('DRAWER.ANTARO_TANDEMBOX_C_300_mm', 'EN', 'Blum Antaro C (h.167) slide 300mm'),
    ('DRAWER.ANTARO_TANDEMBOX_C_350_mm', 'PL', 'Prowadnica Blum Antaro C (h.167) 350mm'),
    ('DRAWER.ANTARO_TANDEMBOX_C_350_mm', 'EN', 'Blum Antaro C (h.167) slide 350mm'),
    ('DRAWER.ANTARO_TANDEMBOX_C_400_mm', 'PL', 'Prowadnica Blum Antaro C (h.167) 400mm'),
    ('DRAWER.ANTARO_TANDEMBOX_C_400_mm', 'EN', 'Blum Antaro C (h.167) slide 400mm'),
    ('DRAWER.ANTARO_TANDEMBOX_C_450_mm', 'PL', 'Prowadnica Blum Antaro C (h.167) 450mm'),
    ('DRAWER.ANTARO_TANDEMBOX_C_450_mm', 'EN', 'Blum Antaro C (h.167) slide 450mm'),
    ('DRAWER.ANTARO_TANDEMBOX_C_500_mm', 'PL', 'Prowadnica Blum Antaro C (h.167) 500mm'),
    ('DRAWER.ANTARO_TANDEMBOX_C_500_mm', 'EN', 'Blum Antaro C (h.167) slide 500mm'),
    ('DRAWER.ANTARO_TANDEMBOX_C_550_mm', 'PL', 'Prowadnica Blum Antaro C (h.167) 550mm'),
    ('DRAWER.ANTARO_TANDEMBOX_C_550_mm', 'EN', 'Blum Antaro C (h.167) slide 550mm'),
    ('DRAWER.ANTARO_TANDEMBOX_C_600_mm', 'PL', 'Prowadnica Blum Antaro C (h.167) 600mm'),
    ('DRAWER.ANTARO_TANDEMBOX_C_600_mm', 'EN', 'Blum Antaro C (h.167) slide 600mm'),
    -- D
    ('DRAWER.ANTARO_TANDEMBOX_D_270_mm', 'PL', 'Prowadnica Blum Antaro D (h.199) 270mm'),
    ('DRAWER.ANTARO_TANDEMBOX_D_270_mm', 'EN', 'Blum Antaro D (h.199) slide 270mm'),
    ('DRAWER.ANTARO_TANDEMBOX_D_300_mm', 'PL', 'Prowadnica Blum Antaro D (h.199) 300mm'),
    ('DRAWER.ANTARO_TANDEMBOX_D_300_mm', 'EN', 'Blum Antaro D (h.199) slide 300mm'),
    ('DRAWER.ANTARO_TANDEMBOX_D_350_mm', 'PL', 'Prowadnica Blum Antaro D (h.199) 350mm'),
    ('DRAWER.ANTARO_TANDEMBOX_D_350_mm', 'EN', 'Blum Antaro D (h.199) slide 350mm'),
    ('DRAWER.ANTARO_TANDEMBOX_D_400_mm', 'PL', 'Prowadnica Blum Antaro D (h.199) 400mm'),
    ('DRAWER.ANTARO_TANDEMBOX_D_400_mm', 'EN', 'Blum Antaro D (h.199) slide 400mm'),
    ('DRAWER.ANTARO_TANDEMBOX_D_450_mm', 'PL', 'Prowadnica Blum Antaro D (h.199) 450mm'),
    ('DRAWER.ANTARO_TANDEMBOX_D_450_mm', 'EN', 'Blum Antaro D (h.199) slide 450mm'),
    ('DRAWER.ANTARO_TANDEMBOX_D_500_mm', 'PL', 'Prowadnica Blum Antaro D (h.199) 500mm'),
    ('DRAWER.ANTARO_TANDEMBOX_D_500_mm', 'EN', 'Blum Antaro D (h.199) slide 500mm'),
    ('DRAWER.ANTARO_TANDEMBOX_D_550_mm', 'PL', 'Prowadnica Blum Antaro D (h.199) 550mm'),
    ('DRAWER.ANTARO_TANDEMBOX_D_550_mm', 'EN', 'Blum Antaro D (h.199) slide 550mm'),
    ('DRAWER.ANTARO_TANDEMBOX_D_600_mm', 'PL', 'Prowadnica Blum Antaro D (h.199) 600mm'),
    ('DRAWER.ANTARO_TANDEMBOX_D_600_mm', 'EN',
     'Blum Antaro D (h.199) slide 600mm') ON CONFLICT (translation_key, lang) DO NOTHING;

-- SEQUENCE RESET
SELECT setval('price_entry_id_seq', (SELECT MAX(id) FROM price_entry));
SELECT setval('component_variant_id_seq', (SELECT MAX(id) FROM component_variant));
