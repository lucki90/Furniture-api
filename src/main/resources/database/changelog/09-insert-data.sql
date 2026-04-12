--liquibase formatted sql
--changeset furniture:9

-- ============================================
-- DANE POCZĄTKOWE APLIKACJI
-- Używamy jawnych ID dla łatwiejszego zarządzania
-- ============================================

-- ==================== TYPY MATERIAŁÓW ====================
-- ID: 1=BOARD (okleina przeniesiona do komponentów)

INSERT INTO material_type (id, code, translation_key)
VALUES (1, 'BOARD', 'MATERIAL_TYPE.BOARD');

-- ==================== MATERIAŁY ====================
-- BOARD (material_type_id=1): ID 1-11

INSERT INTO material (id, material_type_id, code, translation_key, density_kg_dm3)
VALUES
    -- Płyty (BOARD) — gęstość to właściwość fizyczna materiału
    (1, 1, 'CHIPBOARD', 'MATERIAL.CHIPBOARD', 0.7000),
    (2, 1, 'MDF', 'MATERIAL.MDF', 0.9000),
    (3, 1, 'HDF', 'MATERIAL.HDF', 0.8000),
    (4, 1, 'PLYWOOD', 'MATERIAL.PLYWOOD', 0.4500),
    (5, 1, 'CARPENTER_BOARD', 'MATERIAL.CARPENTER_BOARD', 0.4500),
    (6, 1, 'SOFTWOOD', 'MATERIAL.SOFTWOOD', 0.5000),
    (7, 1, 'HARDWOOD', 'MATERIAL.HARDWOOD', 0.8000),
    (8, 1, 'FIBERBOARD', 'MATERIAL.FIBERBOARD', 1.0000),
    (9, 1, 'PLASTIC', 'MATERIAL.PLASTIC', 1.5000),
    (10, 1, 'GLASS', 'MATERIAL.GLASS', 2.6000),
    (11, 1, 'ALUMINIUM', 'MATERIAL.ALUMINIUM', 2.7000);

-- ==================== CENY (PRICE_ENTRY) ====================
-- Grupowane według typu: board variants, components (w tym veneer), jobs
-- ID 1-18: Board variants (CHIPBOARD, MDF, HDF, PLYWOOD, CARPENTER_BOARD, SOFTWOOD, HARDWOOD, FIBERBOARD)
-- ID 19-22: Veneer variants (teraz jako component)
-- ID 23-40: Component variants
-- ID 41-44: Job variants

INSERT INTO price_entry (id, unit, currency, current_price)
VALUES
    -- Board variants (m2)
    -- CHIPBOARD (ID 1-6)
    (1, 'm2', 'PLN', 45.00),                   -- CHIPBOARD 16mm WHITE
    (2, 'm2', 'PLN', 48.00),                   -- CHIPBOARD 18mm WHITE
    (3, 'm2', 'PLN', 42.00),                   -- CHIPBOARD 16mm BLACK
    (4, 'm2', 'PLN', 46.00),                   -- CHIPBOARD 18mm BLACK
    (5, 'm2', 'PLN', 44.00),                   -- CHIPBOARD 16mm RED
    (6, 'm2', 'PLN', 47.00),                   -- CHIPBOARD 18mm RED
    -- MDF (ID 7-9)
    (7, 'm2', 'PLN', 52.00),                   -- MDF 18mm WHITE
    (8, 'm2', 'PLN', 50.00),                   -- MDF 18mm BLACK
    (9, 'm2', 'PLN', 51.00),                   -- MDF 18mm RED
    -- HDF (ID 10)
    (10, 'm2', 'PLN', 15.00),                  -- HDF 3mm NATURAL
    -- PLYWOOD (ID 11)
    (11, 'm2', 'PLN', 85.00),                  -- PLYWOOD 18mm NATURAL
    -- CARPENTER_BOARD (ID 12)
    (12, 'm2', 'PLN', 95.00),                  -- CARPENTER_BOARD 18mm NATURAL
    -- SOFTWOOD (ID 13)
    (13, 'm2', 'PLN', 65.00),                  -- SOFTWOOD 18mm NATURAL
    -- HARDWOOD (ID 14)
    (14, 'm2', 'PLN', 120.00),                 -- HARDWOOD 18mm NATURAL
    -- FIBERBOARD (ID 15)
    (15, 'm2', 'PLN', 35.00),                  -- FIBERBOARD 6mm NATURAL
    -- PLASTIC (ID 16)
    (16, 'm2', 'PLN', 180.00),                 -- PLASTIC 10mm WHITE
    -- GLASS (ID 17)
    (17, 'm2', 'PLN', 250.00),                 -- GLASS 6mm CLEAR
    -- ALUMINIUM (ID 18)
    (18, 'm2', 'PLN', 320.00),                 -- ALUMINIUM 3mm NATURAL

    -- Veneer variants (m) - teraz jako component_variant
    (19, 'm', 'PLN', 3.50),                    -- WHITE_18, BLACK_18, RED_18 (ABS 18mm)
    (20, 'm', 'PLN', 3.20),                    -- WHITE_16, BLACK_16, RED_16 (ABS 16mm)
    (21, 'm', 'PLN', 2.80),                    -- (zarezerwowane - PVC)
    (22, 'm', 'PLN', 2.50),                    -- (zarezerwowane - PVC)

    -- Component variants (piece/m)
    (23, 'GENERAL.UNIT_PIECE', 'PLN', 8.50),   -- GTV_STANDARD_QUIET hinge
    (24, 'GENERAL.UNIT_PIECE', 'PLN', 12.00),  -- BLUM_STANDARD_QUIET hinge
    (25, 'GENERAL.UNIT_PIECE', 'PLN', 22.00),  -- GTV_50N lift
    (26, 'GENERAL.UNIT_PIECE', 'PLN', 24.00),  -- GTV_60N lift
    (27, 'GENERAL.UNIT_PIECE', 'PLN', 26.00),  -- GTV_80N lift
    (28, 'GENERAL.UNIT_PIECE', 'PLN', 28.00),  -- GTV_100N lift
    (29, 'GENERAL.UNIT_PIECE', 'PLN', 30.00),  -- GTV_120N lift
    (30, 'GENERAL.UNIT_PIECE', 'PLN', 32.00),  -- GTV_150N lift
    (31, 'GENERAL.UNIT_PIECE', 'PLN', 35.00),  -- GTV_180N lift
    (32, 'GENERAL.UNIT_PIECE', 'PLN', 5.00),   -- KITCHEN_STANDARD feet
    (33, 'GENERAL.UNIT_PIECE', 'PLN', 15.00),  -- BLUM_STANDARD hanger
    (34, 'GENERAL.UNIT_PIECE', 'PLN', 0.50),   -- STANDARD shelf support
    (35, 'GENERAL.UNIT_PIECE', 'PLN', 12.00),  -- HANDLE opening
    (36, 'GENERAL.UNIT_PIECE', 'PLN', 8.00),   -- CLICK opening
    (37, 'm', 'PLN', 25.00),                   -- MILLED opening
    (38, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),   -- NONE opening
    (39, 'GENERAL.UNIT_PIECE', 'PLN', 85.00),  -- ANTARO drawer
    (40, 'GENERAL.UNIT_PIECE', 'PLN', 45.00),  -- SEVROLL_BALL drawer

    -- Job variants (m/piece)
    (41, 'm', 'PLN', 2.50),                    -- NORMAL_LESS_THAN_20 cutting
    (42, 'm', 'PLN', 3.50),                    -- NORMAL_MORE_THAN_20 cutting
    (43, 'm', 'PLN', 4.00),                    -- GROOVE_FOR_HDF milling
    (44, 'GENERAL.UNIT_PIECE', 'PLN', 2.00),   -- HINGE_MILLING
    -- Component - drawer models
    (45, 'GENERAL.UNIT_PIECE', 'PLN', 17.00),  -- SEVROLL_BALL drawer 250 mm
    (46, 'GENERAL.UNIT_PIECE', 'PLN', 20.00),  -- SEVROLL_BALL drawer 300 mm
    (47, 'GENERAL.UNIT_PIECE', 'PLN', 20.00),  -- SEVROLL_BALL drawer 350 mm
    (48, 'GENERAL.UNIT_PIECE', 'PLN', 22.00),  -- SEVROLL_BALL drawer 400 mm
    (49, 'GENERAL.UNIT_PIECE', 'PLN', 27.00),  -- SEVROLL_BALL drawer 450 mm
    (50, 'GENERAL.UNIT_PIECE', 'PLN', 26.00),  -- SEVROLL_BALL drawer 500 mm
    (51, 'GENERAL.UNIT_PIECE', 'PLN', 28.00),  -- SEVROLL_BALL drawer 550 mm
    (52, 'GENERAL.UNIT_PIECE', 'PLN', 32.00),  -- SEVROLL_BALL drawer 600 mm
    (53, 'GENERAL.UNIT_PIECE', 'PLN', 182.00), -- ANTARO TANDEMBOX drawer 270 mm Wysoka(D H199)
    (54, 'GENERAL.UNIT_PIECE', 'PLN', 190.00), -- ANTARO TANDEMBOX drawer 300 mm Wysoka(D H199)
    (55, 'GENERAL.UNIT_PIECE', 'PLN', 182.00), -- ANTARO TANDEMBOX drawer 350 mm Wysoka(D H199)
    (56, 'GENERAL.UNIT_PIECE', 'PLN', 183.00), -- ANTARO TANDEMBOX drawer 400 mm Wysoka(D H199)
    (57, 'GENERAL.UNIT_PIECE', 'PLN', 199.00), -- ANTARO TANDEMBOX drawer 450 mm Wysoka(D H199)
    (58, 'GENERAL.UNIT_PIECE', 'PLN', 190.00), -- ANTARO TANDEMBOX drawer 500 mm Wysoka(D H199)
    (59, 'GENERAL.UNIT_PIECE', 'PLN', 190.00), -- ANTARO TANDEMBOX drawer 550 mm Wysoka(D H199)
    (60, 'GENERAL.UNIT_PIECE', 'PLN', 254.00);
-- ANTARO TANDEMBOX drawer 600 mm Wysoka(D H199)

-- ==================== WARIANTY PŁYT (BOARD_VARIANT) ====================
-- material_id: 1=CHIPBOARD, 2=MDF, 3=HDF, 4=PLYWOOD, 5=CARPENTER_BOARD,
--              6=SOFTWOOD, 7=HARDWOOD, 8=FIBERBOARD, 9=PLASTIC, 10=GLASS, 11=ALUMINIUM
-- created_by: 1=SYSTEM user
-- Gęstość (density_kg_dm3) przeniesiona do tabeli material — to właściwość fizyczna materiału

INSERT INTO board_variant (id, material_id, thickness_mm, color_code, is_varnished, price_entry_id, created_by)
VALUES
    -- CHIPBOARD (material_id=1)
    (1, 1, 16, 'WHITE', false, 1, 1),
    (2, 1, 18, 'WHITE', false, 2, 1),
    (3, 1, 16, 'BLACK', false, 3, 1),
    (4, 1, 18, 'BLACK', false, 4, 1),
    (5, 1, 16, 'RED', false, 5, 1),
    (6, 1, 18, 'RED', false, 6, 1),
    -- MDF (material_id=2)
    (7, 2, 18, 'WHITE', false, 7, 1),
    (8, 2, 18, 'BLACK', false, 8, 1),
    (9, 2, 18, 'RED', false, 9, 1),
    -- HDF (material_id=3)
    (10, 3, 3, 'NATURAL', false, 10, 1),
    -- PLYWOOD (material_id=4)
    (11, 4, 18, 'NATURAL', false, 11, 1),
    -- CARPENTER_BOARD (material_id=5)
    (12, 5, 18, 'NATURAL', false, 12, 1),
    -- SOFTWOOD (material_id=6)
    (13, 6, 18, 'NATURAL', false, 13, 1),
    -- HARDWOOD (material_id=7)
    (14, 7, 18, 'NATURAL', false, 14, 1),
    -- FIBERBOARD (material_id=8)
    (15, 8, 6, 'NATURAL', false, 15, 1),
    -- PLASTIC (material_id=9)
    (16, 9, 10, 'WHITE', false, 16, 1),
    -- GLASS (material_id=10)
    (17, 10, 6, 'CLEAR', false, 17, 1),
    -- ALUMINIUM (material_id=11)
    (18, 11, 3, 'NATURAL', false, 18, 1);

-- ==================== KOMPONENTY ====================
-- ID: 1=HINGE, 2=LIFT, 3=FEET, 4=HANGER, 5=SHELF_SUPPORT, 6=OPENING, 7=DRAWER, 8=SHEET_WASTE, 9=VENEER

INSERT INTO component (id, code, category, translation_key)
VALUES (1, 'HINGE', 'HINGE', 'COMPONENT_CATEGORY.HINGE'),
       (2, 'LIFT', 'LIFT', 'COMPONENT_CATEGORY.LIFT'),
       (3, 'FEET', 'FEET', 'COMPONENT_CATEGORY.FEET'),
       (4, 'HANGER', 'HANGER', 'COMPONENT_CATEGORY.HANGER'),
       (5, 'SHELF_SUPPORT', 'SHELF_SUPPORT', 'COMPONENT_CATEGORY.SHELF_SUPPORT'),
       (6, 'OPENING', 'OPENING', 'COMPONENT_CATEGORY.OPENING'),
       (7, 'DRAWER', 'DRAWER', 'COMPONENT_CATEGORY.DRAWER'),
       (8, 'SHEET_WASTE', 'SHEET_WASTE', 'COMPONENT_CATEGORY.SHEET_WASTE'),
       (9, 'VENEER', 'VENEER', 'COMPONENT_CATEGORY.VENEER');

-- ==================== WARIANTY KOMPONENTÓW ====================

INSERT INTO component_variant (id, component_id, model_code, additional_info, price_entry_id, translation_key)
VALUES
    -- HINGE (component_id=1)
    (1, 1, 'GTV_STANDARD_QUIET', NULL, 23, 'HINGE_TYPE.GTV_STANDARD_QUIET'),
    (2, 1, 'BLUM_STANDARD_QUIET', NULL, 24, 'HINGE_TYPE.BLUM_STANDARD_QUIET'),
    -- LIFT (component_id=2)
    (3, 2, 'GTV_50N', '50N', 25, 'LIFT_TYPE.GTV_50N'),
    (4, 2, 'GTV_60N', '60N', 26, 'LIFT_TYPE.GTV_60N'),
    (5, 2, 'GTV_80N', '80N', 27, 'LIFT_TYPE.GTV_80N'),
    (6, 2, 'GTV_100N', '100N', 28, 'LIFT_TYPE.GTV_100N'),
    (7, 2, 'GTV_120N', '120N', 29, 'LIFT_TYPE.GTV_120N'),
    (8, 2, 'GTV_150N', '150N', 30, 'LIFT_TYPE.GTV_150N'),
    (9, 2, 'GTV_180N', '180N', 31, 'LIFT_TYPE.GTV_180N'),
    -- FEET (component_id=3)
    (10, 3, 'KITCHEN_STANDARD', NULL, 32, 'FEET_MODEL.KITCHEN_STANDARD'),
    -- HANGER (component_id=4)
    (11, 4, 'BLUM_STANDARD', NULL, 33, 'HANGER_MODEL.BLUM_STANDARD'),
    -- SHELF_SUPPORT (component_id=5)
    (12, 5, 'STANDARD', NULL, 34, 'SHELF_SUPPORT_MODEL.STANDARD'),
    -- OPENING (component_id=6)
    (13, 6, 'HANDLE', NULL, 35, 'OPENING_MODEL.HANDLE'),
    (14, 6, 'CLICK', NULL, 36, 'OPENING_MODEL.CLICK'),
    (15, 6, 'MILLED', NULL, 37, 'OPENING_MODEL.MILLED'),
    (16, 6, 'NONE', NULL, 38, 'OPENING_MODEL.NONE'),
    -- DRAWER (component_id=7) -- dummy price
    (17, 7, 'ANTARO', 'Blum Tandembox', 1, 'DRAWER.ANTARO'),
    (18, 7, 'SEVROLL_BALL', 'Kulkowy', 1, 'DRAWER.SEVROLL_BALL'),
    -- VENEER (component_id=9) - okleina jako komponent (doklejana do płyty)
    -- model_code format: COLOR_THICKNESS (np. WHITE_18, BLACK_16)
    (19, 9, 'WHITE_18', 'ABS 18mm', 19, 'VENEER_MODEL.WHITE_18'),
    (20, 9, 'BLACK_18', 'ABS 18mm', 19, 'VENEER_MODEL.BLACK_18'),
    (21, 9, 'RED_18', 'ABS 18mm', 19, 'VENEER_MODEL.RED_18'),
    (22, 9, 'WHITE_16', 'ABS 16mm', 20, 'VENEER_MODEL.WHITE_16'),
    (23, 9, 'BLACK_16', 'ABS 16mm', 20, 'VENEER_MODEL.BLACK_16'),
    (24, 9, 'RED_16', 'ABS 16mm', 20, 'VENEER_MODEL.RED_16'),
    -- DRAWER specific models
    (25, 7, 'SEVROLL_BALL_250_mm', null, 45, 'DRAWER.SEVROLL_BALL_250_mm'),
    (26, 7, 'SEVROLL_BALL_300_mm', NULL, 46, 'DRAWER.SEVROLL_BALL_300_mm'),
    (27, 7, 'SEVROLL_BALL_350_mm', NULL, 47, 'DRAWER.SEVROLL_BALL_350_mm'),
    (28, 7, 'SEVROLL_BALL_400_mm', NULL, 48, 'DRAWER.SEVROLL_BALL_400_mm'),
    (29, 7, 'SEVROLL_BALL_450_mm', NULL, 49, 'DRAWER.SEVROLL_BALL_450_mm'),
    (30, 7, 'SEVROLL_BALL_500_mm', NULL, 50, 'DRAWER.SEVROLL_BALL_500_mm'),
    (31, 7, 'SEVROLL_BALL_550_mm', NULL, 51, 'DRAWER.SEVROLL_BALL_550_mm'),
    (32, 7, 'SEVROLL_BALL_600_mm', NULL, 52, 'DRAWER.SEVROLL_BALL_600_mm'),
    (33, 7, 'ANTARO_TANDEMBOX_270_mm', NULL, 53, 'DRAWER.ANTARO_TANDEMBOX_270_mm'),
    (34, 7, 'ANTARO_TANDEMBOX_300_mm', NULL, 54, 'DRAWER.ANTARO_TANDEMBOX_300_mm'),
    (35, 7, 'ANTARO_TANDEMBOX_350_mm', NULL, 55, 'DRAWER.ANTARO_TANDEMBOX_350_mm'),
    (36, 7, 'ANTARO_TANDEMBOX_400_mm', NULL, 56, 'DRAWER.ANTARO_TANDEMBOX_400_mm'),
    (37, 7, 'ANTARO_TANDEMBOX_450_mm', NULL, 57, 'DRAWER.ANTARO_TANDEMBOX_450_mm'),
    (38, 7, 'ANTARO_TANDEMBOX_500_mm', NULL, 58, 'DRAWER.ANTARO_TANDEMBOX_500_mm'),
    (39, 7, 'ANTARO_TANDEMBOX_550_mm', NULL, 59, 'DRAWER.ANTARO_TANDEMBOX_550_mm'),
    (40, 7, 'ANTARO_TANDEMBOX_600_mm', NULL, 60, 'DRAWER.ANTARO_TANDEMBOX_600_mm');

-- ==================== PRACE (ROBOCIZNA) ====================
-- ID: 1=BOARD_CUTTING, 2=MILLING

INSERT INTO job (id, code, category, translation_key)
VALUES (1, 'BOARD_CUTTING', 'CUTTING', 'JOB_CATEGORY.BOARD_CUTTING'),
       (2, 'MILLING', 'MILLING', 'JOB_CATEGORY.MILLING');

-- ==================== WARIANTY PRAC ====================
-- material_id=3 to HDF (dla GROOVE_FOR_HDF)

INSERT INTO job_variant (id, job_id, variant_code, unit, thickness_threshold_mm, material_id, price_entry_id,
                         translation_key)
VALUES
    -- BOARD_CUTTING (job_id=1)
    (1, 1, 'NORMAL_LESS_THAN_20', 'm', 20, NULL, 41, 'CUTTING_TYPE.NORMAL_LESS_THAN_20'),
    (2, 1, 'NORMAL_MORE_THAN_20', 'm', NULL, NULL, 42, 'CUTTING_TYPE.NORMAL_MORE_THAN_20'),
    -- MILLING (job_id=2)
    (3, 2, 'GROOVE_FOR_HDF', 'm', NULL, 3, 43, 'MILLING_TYPE.GROOVE_FOR_HDF'),
    (4, 2, 'HINGE_MILLING', 'piece', NULL, NULL, 44, 'MILLING_TYPE.HINGE_MILLING');

-- ==================== KONFIGURACJA KALKULATORÓW ====================

-- Progi zawiasów
INSERT INTO hinge_threshold (id, max_height_mm, max_weight_kg, hinge_count, sort_order, description)
VALUES (1, 900, 6.00, 2, 1, 'Do 900mm wysokości, do 6kg -> 2 zawiasy'),
       (2, 1500, 12.00, 3, 2, 'Do 1500mm wysokości, do 12kg -> 3 zawiasy'),
       (3, 2000, 17.00, 4, 3, 'Do 2000mm wysokości, do 17kg -> 4 zawiasy'),
       (4, 2500, 22.00, 5, 4, 'Do 2500mm wysokości, do 22kg -> 5 zawiasów');

-- Matryca podnośników gazowych GTV
INSERT INTO gas_lift_matrix (id, lift_type, max_width_mm, max_height_mm, quantity, force_newtons, is_available)
VALUES
    -- Width 450mm
    (1, 'GTV', 450, 300, 2, 60, true),
    (2, 'GTV', 450, 350, 1, 80, true),
    (3, 'GTV', 450, 400, 2, 50, true),
    (4, 'GTV', 450, 450, 2, 60, true),
    (5, 'GTV', 450, 500, 2, 80, true),
    (6, 'GTV', 450, 550, 2, 80, true),
    (7, 'GTV', 450, 600, 2, 100, true),
    (8, 'GTV', 450, 650, 2, 120, true),
    -- Width 600mm
    (9, 'GTV', 600, 300, 2, 80, true),
    (10, 'GTV', 600, 350, 2, 50, true),
    (11, 'GTV', 600, 400, 2, 60, true),
    (12, 'GTV', 600, 450, 2, 80, true),
    (13, 'GTV', 600, 500, 2, 100, true),
    (14, 'GTV', 600, 550, 2, 120, true),
    (15, 'GTV', 600, 600, 2, 120, true),
    (16, 'GTV', 600, 650, 2, 150, true),
    -- Width 900mm
    (17, 'GTV', 900, 300, 2, 60, true),
    (18, 'GTV', 900, 350, 2, 80, true),
    (19, 'GTV', 900, 400, 2, 100, true),
    (20, 'GTV', 900, 450, 2, 120, true),
    (21, 'GTV', 900, 500, 2, 150, true),
    (22, 'GTV', 900, 550, 2, 180, true),
    (23, 'GTV', 900, 600, NULL, NULL, false),
    (24, 'GTV', 900, 650, NULL, NULL, false),
    -- Width 1200mm
    (25, 'GTV', 1200, 300, 2, 80, true),
    (26, 'GTV', 1200, 350, 2, 100, true),
    (27, 'GTV', 1200, 400, 2, 120, true),
    (28, 'GTV', 1200, 450, NULL, NULL, false),
    (29, 'GTV', 1200, 500, NULL, NULL, false),
    (30, 'GTV', 1200, 550, NULL, NULL, false),
    (31, 'GTV', 1200, 600, NULL, NULL, false),
    (32, 'GTV', 1200, 650, NULL, NULL, false);

-- Systemy szuflad
INSERT INTO drawer_system (id, system_code, manufacturer, board_thickness_mm, min_slide_adjusted_depth, description,
                           translation_key)
VALUES (1, 'ANTARO', 'Blum', 16, 270,
        'Blum Antaro/Tandembox - cienkie boki szuflady (16mm), metalowe prowadnice z cichym domykiem', 'DRAWER.ANTARO'),
       (2, 'SEVROLL_BALL', 'Sevroll', 18, 250, 'Sevroll kulkowy - tradycyjny drewniany korpus szuflady (18mm boki)',
        'DRAWER.SEVROLL_BALL');

-- Mapowanie głębokości na prowadnice
INSERT INTO drawer_slide_mapping (id, drawer_system_id, max_depth_mm, slide_length_mm, is_max_value)
VALUES
    -- ANTARO (drawer_system_id=1)
    (1, 1, 300, 270, false),
    (2, 1, 350, 300, false),
    (3, 1, 400, 350, false),
    (4, 1, 450, 400, false),
    (5, 1, 500, 450, false),
    (6, 1, 550, 500, false),
    (7, 1, 600, 550, false),
    (8, 1, 650, 600, false),
    (9, 1, 2147483647, 650, true),
    -- SEVROLL_BALL (drawer_system_id=2)
    (10, 2, 300, 250, false),
    (11, 2, 350, 300, false),
    (12, 2, 400, 350, false),
    (13, 2, 450, 400, false),
    (14, 2, 500, 450, false),
    (15, 2, 550, 500, false),
    (16, 2, 600, 550, false),
    (17, 2, 650, 600, false),
    (18, 2, 2147483647, 650, true);

-- Stałe konfiguracyjne arkuszy
INSERT INTO sheet_config (id, config_key, value_int, value_decimal, description)
VALUES (1, 'MAX_SHEET_LENGTH', 2800, NULL, 'Maksymalna długość arkusza płyty w mm'),
       (2, 'MAX_SHEET_WIDTH', 2070, NULL, 'Maksymalna szerokość arkusza płyty w mm'),
       (3, 'HALF_SHEET_LENGTH', 1400, NULL, 'Połowa długości arkusza w mm'),
       (4, 'HALF_SHEET_WIDTH', 1035, NULL, 'Połowa szerokości arkusza w mm'),
       (5, 'MM_IN_METER', 1000, NULL, 'Milimetry w metrze (stała konwersji)'),
       (6, 'CUTTING_LENGTH_FACTOR', NULL, 0.55, 'Współczynnik długości cięcia uwzględniający wspólne krawędzie');

-- ==================== KITCHEN NAMED PRICE ENTRIES ====================
-- Bazowe ceny startowe dla developmentu/demo. Mogą być później nadpisane w panelu administracyjnym.
INSERT INTO price_entry (name, description, unit, currency, current_price)
VALUES ('countertop.material.laminate.m2', 'Kitchen countertop laminate material price per m2', 'm2', 'PLN', 180.00),
       ('countertop.material.solid_wood.m2', 'Kitchen countertop solid wood material price per m2', 'm2', 'PLN',
        420.00),
       ('countertop.material.stone.m2', 'Kitchen countertop stone material price per m2', 'm2', 'PLN', 950.00),
       ('countertop.material.quartz_composite.m2', 'Kitchen countertop quartz composite material price per m2', 'm2',
        'PLN', 780.00),
       ('countertop.material.compact.m2', 'Kitchen countertop compact board material price per m2', 'm2', 'PLN',
        520.00),
       ('countertop.cutting.laminate.m', 'Kitchen countertop laminate cutting price per meter', 'm', 'PLN', 4.00),
       ('countertop.cutting.solid_wood.m', 'Kitchen countertop solid wood cutting price per meter', 'm', 'PLN', 7.00),
       ('countertop.cutting.stone.m', 'Kitchen countertop stone cutting price per meter', 'm', 'PLN', 25.00),
       ('countertop.cutting.quartz_composite.m', 'Kitchen countertop quartz composite cutting price per meter', 'm',
        'PLN', 22.00),
       ('countertop.cutting.compact.m', 'Kitchen countertop compact board cutting price per meter', 'm', 'PLN', 16.00),
       ('countertop.edging.m', 'Kitchen countertop edging price per meter', 'm', 'PLN', 8.00),
       ('plinth.material.pvc.m', 'Kitchen plinth PVC material price per meter', 'm', 'PLN', 18.00),
       ('plinth.material.mdf_laminated.m', 'Kitchen plinth laminated MDF material price per meter', 'm', 'PLN', 28.00),
       ('plinth.material.aluminum.m', 'Kitchen plinth aluminum material price per meter', 'm', 'PLN', 45.00),
       ('plinth.material.chipboard.m', 'Kitchen plinth chipboard material price per meter', 'm', 'PLN', 16.00),
       ('plinth.cutting.mdf_laminated.per_cut', 'Kitchen plinth laminated MDF cutting price per cut',
        'GENERAL.UNIT_PIECE', 'PLN', 2.00),
       ('plinth.cutting.chipboard.per_cut', 'Kitchen plinth chipboard cutting price per cut', 'GENERAL.UNIT_PIECE',
        'PLN', 2.00),
       ('enclosure.board.m2', 'Kitchen enclosure board material price per m2', 'm2', 'PLN', 80.00),
       ('enclosure.cutting.m', 'Kitchen enclosure cutting price per meter', 'm', 'PLN', 4.00),
       ('filler.cutting.m', 'Kitchen filler cutting price per meter', 'm', 'PLN', 4.00),
       ('filler.veneer.m', 'Kitchen filler veneer price per meter', 'm', 'PLN', 3.50),
       ('upper.filler.board.m2', 'Kitchen upper filler board material price per m2', 'm2', 'PLN', 80.00),
       ('upper.filler.cutting.m', 'Kitchen upper filler cutting price per meter', 'm', 'PLN', 4.00);


-- Reset sequences to continue after our explicit IDs
SELECT setval('material_type_id_seq', (SELECT MAX(id) FROM material_type));
SELECT setval('material_id_seq', (SELECT MAX(id) FROM material));
SELECT setval('price_entry_id_seq', (SELECT MAX(id) FROM price_entry));
SELECT setval('board_variant_id_seq', (SELECT MAX(id) FROM board_variant));
SELECT setval('component_id_seq', (SELECT MAX(id) FROM component));
SELECT setval('component_variant_id_seq', (SELECT MAX(id) FROM component_variant));
SELECT setval('job_id_seq', (SELECT MAX(id) FROM job));
SELECT setval('job_variant_id_seq', (SELECT MAX(id) FROM job_variant));
SELECT setval('hinge_threshold_id_seq', (SELECT MAX(id) FROM hinge_threshold));
SELECT setval('gas_lift_matrix_id_seq', (SELECT MAX(id) FROM gas_lift_matrix));
SELECT setval('drawer_system_id_seq', (SELECT MAX(id) FROM drawer_system));
SELECT setval('drawer_slide_mapping_id_seq', (SELECT MAX(id) FROM drawer_slide_mapping));
SELECT setval('sheet_config_id_seq', (SELECT MAX(id) FROM sheet_config));


