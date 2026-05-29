--liquibase formatted sql
--changeset furniture:38

-- ============================================
-- Tłumaczenia dla blend narożnikowych szafki ślepej (Type B) — _cabinets_doc/06-base-corner.md [B2]
-- Książka Wasiak v.2.3 str. 169 (sekcja 6): "Blenda wewnętrzna" + "Blenda zewnętrzna" narożnika.
-- ============================================

INSERT INTO translation (translation_key, lang, value)
VALUES ('BOARD_NAME.BLIND_FILLER_INNER', 'PL', 'Blenda narożnikowa wewnętrzna'),
       ('BOARD_NAME.BLIND_FILLER_INNER', 'EN', 'Inner corner filler'),
       ('BOARD_NAME.BLIND_FILLER_OUTER', 'PL', 'Blenda narożnikowa zewnętrzna'),
       ('BOARD_NAME.BLIND_FILLER_OUTER', 'EN', 'Outer corner filler'),
       -- Iteracja 2 [A3] — drugi panel tylny ramienia B w szafce L-shape (książka str. 173)
       ('BOARD_NAME.CORNER_BACK_PANEL_B', 'PL', 'Plecy ramienia B (laminat 18mm)'),
       ('BOARD_NAME.CORNER_BACK_PANEL_B', 'EN', 'Wall B back panel (18mm laminated)'),
       -- Iteracja 2 [B1] — ukryta część frontu ślepego (FS2) z materiału korpusu (książka str. 169)
       ('BOARD_NAME.BLIND_PANEL_HIDDEN', 'PL', 'Front ślepy ukryty (FS2)'),
       ('BOARD_NAME.BLIND_PANEL_HIDDEN', 'EN', 'Hidden blind panel (FS2)') ON CONFLICT (translation_key, lang) DO NOTHING;

-- ============================================
-- Słownikowe typy uchwytów dla szafki ślepej — UI dropdown "Typ uchwytu"
-- ============================================

INSERT INTO translation (translation_key, lang, value)
VALUES
       -- Iter.4 [A2 opcja C] — nowe board names dla wieńców/półek L-shape z CNC
       ('BOARD_NAME.WREATH_L_SHAPE', 'PL', 'Wieniec L-shape (CNC)'),
       ('BOARD_NAME.WREATH_L_SHAPE', 'EN', 'L-shape wreath (CNC)'),
       ('BOARD_NAME.TOP_WREATH_L_SHAPE', 'PL', 'Wieniec górny L-shape (CNC)'),
       ('BOARD_NAME.TOP_WREATH_L_SHAPE', 'EN', 'L-shape top wreath (CNC)'),
       ('BOARD_NAME.SHELF_L_SHAPE', 'PL', 'Półka L-shape (CNC)'),
       ('BOARD_NAME.SHELF_L_SHAPE', 'EN', 'L-shape shelf (CNC)'),
       -- Iter.4 [A2 opcja C] — typy konstrukcji wieńca/półek (UI dropdown Iter.5)
       ('CORNER_WREATH_CONSTRUCTION.SPLIT_RECTANGLES', 'PL', '2 prostokątne płyty (taniej)'),
       ('CORNER_WREATH_CONSTRUCTION.SPLIT_RECTANGLES', 'EN', '2 rectangular plates (cheaper)'),
       ('CORNER_WREATH_CONSTRUCTION.L_SHAPE_CNC', 'PL', '1 płyta L-shape z CNC (sztywniejsza)'),
       ('CORNER_WREATH_CONSTRUCTION.L_SHAPE_CNC', 'EN', '1 L-shape plate with CNC (stiffer)') ON CONFLICT (translation_key, lang) DO NOTHING;

INSERT INTO translation (translation_key, lang, value)
VALUES ('CORNER_HANDLE_TYPE.SCREWED', 'PL', 'Przykręcany (50 mm)'),
       ('CORNER_HANDLE_TYPE.SCREWED', 'EN', 'Screwed handle (50 mm)'),
       ('CORNER_HANDLE_TYPE.MILLED', 'PL', 'Frezowany (15 mm)'),
       ('CORNER_HANDLE_TYPE.MILLED', 'EN', 'Milled handle (15 mm)'),
       ('CORNER_HANDLE_TYPE.PUSH_TO_OPEN', 'PL', 'Push-to-open (0 mm)'),
       ('CORNER_HANDLE_TYPE.PUSH_TO_OPEN', 'EN', 'Push-to-open (0 mm)') ON CONFLICT (translation_key, lang) DO NOTHING;
