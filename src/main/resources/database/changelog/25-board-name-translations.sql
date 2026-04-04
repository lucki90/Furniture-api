--liquibase formatted sql
--changeset furniture:25

-- ============================================
-- BRAKUJĄCE TŁUMACZENIA BOARD_NAME (Faza 9.3)
-- Typy płyt dodane w Fazach 2-8, brakujące w changeset 10.
-- ============================================

INSERT INTO translation (translation_key, lang, value)
VALUES ('BOARD_NAME.SEGMENT_DIVIDER_NAME', 'PL', 'Przegroda segmentu'),
       ('BOARD_NAME.SEGMENT_DIVIDER_NAME', 'EN', 'Segment divider'),
       ('BOARD_NAME.SINK_APRON',           'PL', 'Blenda zlewu'),
       ('BOARD_NAME.SINK_APRON',           'EN', 'Sink apron'),
       ('BOARD_NAME.HOOD_SCREEN',          'PL', 'Blenda okapu'),
       ('BOARD_NAME.HOOD_SCREEN',          'EN', 'Hood screen'),
       ('BOARD_NAME.CORNER_PANEL',         'PL', 'Ścianka narożna'),
       ('BOARD_NAME.CORNER_PANEL',         'EN', 'Corner panel'),
       ('BOARD_NAME.BLIND_PANEL',          'PL', 'Front ślepy'),
       ('BOARD_NAME.BLIND_PANEL',          'EN', 'Blind panel'),
       ('BOARD_NAME.BIFOLD_INNER_FRONT',   'PL', 'Skrzydło wewnętrzne (harmonijka)'),
       ('BOARD_NAME.BIFOLD_INNER_FRONT',   'EN', 'Bifold inner door'),
       ('BOARD_NAME.OVEN_APRON',           'PL', 'Blenda piekarnika'),
       ('BOARD_NAME.OVEN_APRON',           'EN', 'Oven apron'),
       ('BOARD_NAME.OVEN_TRAY_FRONT',      'PL', 'Front szuflady szybowej'),
       ('BOARD_NAME.OVEN_TRAY_FRONT',      'EN', 'Tray drawer front'),
       ('BOARD_NAME.OVEN_TRAY_BOTTOM',     'PL', 'Dno szuflady szybowej'),
       ('BOARD_NAME.OVEN_TRAY_BOTTOM',     'EN', 'Tray drawer bottom'),
       ('BOARD_NAME.OVEN_TRAY_BACK',       'PL', 'Tył szuflady szybowej'),
       ('BOARD_NAME.OVEN_TRAY_BACK',       'EN', 'Tray drawer back')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- ============================================
-- BRAKUJĄCE TŁUMACZENIA MATERIAL (Faza 9.3)
-- Kody materiałów używane w frontend enum, brakujące w DB.
-- ============================================

INSERT INTO translation (translation_key, lang, value)
VALUES ('MATERIAL.MDF_LAMINATED', 'PL', 'MDF laminowany'),
       ('MATERIAL.MDF_LAMINATED', 'EN', 'Laminated MDF'),
       ('MATERIAL.SOLID_WOOD',    'PL', 'Drewno lite'),
       ('MATERIAL.SOLID_WOOD',    'EN', 'Solid wood'),
       ('MATERIAL.OSB',           'PL', 'OSB'),
       ('MATERIAL.OSB',           'EN', 'OSB'),
       ('MATERIAL.ACRYLIC',       'PL', 'Akryl'),
       ('MATERIAL.ACRYLIC',       'EN', 'Acrylic')
ON CONFLICT (translation_key, lang) DO NOTHING;

COMMIT;
