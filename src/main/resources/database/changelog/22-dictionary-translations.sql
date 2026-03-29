--liquibase formatted sql
--changeset furniture:22

-- ============================================
-- TŁUMACZENIA DLA SŁOWNIKÓW FORMULARZY SZAFEK
-- Używane przez CabinetDictionaryService (GET /dictionaries/all-options?lang=pl|en)
-- ON CONFLICT DO NOTHING — idempotentny skrypt, bezpieczny przy re-aplikacji
-- ============================================

-- 1. Typ płyty grzewczej (COOKTOP_TYPE)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('COOKTOP_TYPE.INDUCTION', 'PL', 'Indukcja'),
    ('COOKTOP_TYPE.INDUCTION', 'EN', 'Induction'),
    ('COOKTOP_TYPE.GAS',       'PL', 'Gaz'),
    ('COOKTOP_TYPE.GAS',       'EN', 'Gas')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 2. Typ frontu płyty grzewczej (COOKTOP_FRONT_TYPE)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('COOKTOP_FRONT_TYPE.DRAWERS',   'PL', 'Szuflady'),
    ('COOKTOP_FRONT_TYPE.DRAWERS',   'EN', 'Drawers'),
    ('COOKTOP_FRONT_TYPE.TWO_DOORS', 'PL', 'Dwoje drzwi'),
    ('COOKTOP_FRONT_TYPE.TWO_DOORS', 'EN', 'Two doors'),
    ('COOKTOP_FRONT_TYPE.ONE_DOOR',  'PL', 'Jedne drzwi'),
    ('COOKTOP_FRONT_TYPE.ONE_DOOR',  'EN', 'One door')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 3. Typ frontu szafki zlewowej (SINK_FRONT_TYPE)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('SINK_FRONT_TYPE.ONE_DOOR',  'PL', 'Jedne drzwi'),
    ('SINK_FRONT_TYPE.ONE_DOOR',  'EN', 'One door'),
    ('SINK_FRONT_TYPE.TWO_DOORS', 'PL', 'Dwoje drzwi'),
    ('SINK_FRONT_TYPE.TWO_DOORS', 'EN', 'Two doors'),
    ('SINK_FRONT_TYPE.DRAWER',    'PL', 'Szuflada'),
    ('SINK_FRONT_TYPE.DRAWER',    'EN', 'Drawer')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 4. Typ frontu szafki na okap (HOOD_FRONT_TYPE)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('HOOD_FRONT_TYPE.FLAP',      'PL', 'Klapa (lift-up)'),
    ('HOOD_FRONT_TYPE.FLAP',      'EN', 'Flap (lift-up)'),
    ('HOOD_FRONT_TYPE.TWO_DOORS', 'PL', 'Dwoje drzwi'),
    ('HOOD_FRONT_TYPE.TWO_DOORS', 'EN', 'Two doors'),
    ('HOOD_FRONT_TYPE.OPEN',      'PL', 'Otwarta'),
    ('HOOD_FRONT_TYPE.OPEN',      'EN', 'Open')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 5. Wysokość wnęki piekarnika (OVEN_HEIGHT_TYPE)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('OVEN_HEIGHT_TYPE.STANDARD', 'PL', 'Standard (595 mm)'),
    ('OVEN_HEIGHT_TYPE.STANDARD', 'EN', 'Standard (595 mm)'),
    ('OVEN_HEIGHT_TYPE.COMPACT',  'PL', 'Compact (455 mm)'),
    ('OVEN_HEIGHT_TYPE.COMPACT',  'EN', 'Compact (455 mm)')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 6. Typ sekcji dolnej piekarnika (OVEN_LOWER_SECTION_TYPE)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('OVEN_LOWER_SECTION_TYPE.LOW_DRAWER',  'PL', 'Szuflada niska'),
    ('OVEN_LOWER_SECTION_TYPE.LOW_DRAWER',  'EN', 'Low drawer'),
    ('OVEN_LOWER_SECTION_TYPE.HINGED_DOOR', 'PL', 'Drzwi zawiasowe'),
    ('OVEN_LOWER_SECTION_TYPE.HINGED_DOOR', 'EN', 'Hinged door'),
    ('OVEN_LOWER_SECTION_TYPE.NONE',        'PL', 'Brak'),
    ('OVEN_LOWER_SECTION_TYPE.NONE',        'EN', 'None')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 7. Typ sekcji lodówki w zabudowie (FRIDGE_SECTION_TYPE)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('FRIDGE_SECTION_TYPE.ONE_DOOR',  'PL', 'Jedne drzwi'),
    ('FRIDGE_SECTION_TYPE.ONE_DOOR',  'EN', 'One door'),
    ('FRIDGE_SECTION_TYPE.TWO_DOORS', 'PL', 'Lodówka + zamrażarka'),
    ('FRIDGE_SECTION_TYPE.TWO_DOORS', 'EN', 'Fridge + freezer')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 8. Typ lodówki wolnostojącej (FRIDGE_FREESTANDING_TYPE)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('FRIDGE_FREESTANDING_TYPE.SINGLE_DOOR',  'PL', 'Jedne drzwi'),
    ('FRIDGE_FREESTANDING_TYPE.SINGLE_DOOR',  'EN', 'Single door'),
    ('FRIDGE_FREESTANDING_TYPE.TWO_DOORS',    'PL', 'Lodówka + zamrażarka'),
    ('FRIDGE_FREESTANDING_TYPE.TWO_DOORS',    'EN', 'Fridge + freezer'),
    ('FRIDGE_FREESTANDING_TYPE.SIDE_BY_SIDE', 'PL', 'Side-by-side (obok siebie)'),
    ('FRIDGE_FREESTANDING_TYPE.SIDE_BY_SIDE', 'EN', 'Side-by-side')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 9. Model szuflad (DRAWER_MODEL)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('DRAWER_MODEL.ANTARO_TANDEMBOX', 'PL', 'Blum Antaro / Tandembox'),
    ('DRAWER_MODEL.ANTARO_TANDEMBOX', 'EN', 'Blum Antaro / Tandembox'),
    ('DRAWER_MODEL.SEVROLL_BALL',     'PL', 'Sevroll kulkowe'),
    ('DRAWER_MODEL.SEVROLL_BALL',     'EN', 'Sevroll ball-bearing')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 10. Materiał blatu (COUNTERTOP_MATERIAL)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('COUNTERTOP_MATERIAL.LAMINATE',         'PL', 'Laminat (standard)'),
    ('COUNTERTOP_MATERIAL.LAMINATE',         'EN', 'Laminate (standard)'),
    ('COUNTERTOP_MATERIAL.SOLID_WOOD',       'PL', 'Lite drewno'),
    ('COUNTERTOP_MATERIAL.SOLID_WOOD',       'EN', 'Solid wood'),
    ('COUNTERTOP_MATERIAL.STONE',            'PL', 'Kamień (granit, marmur)'),
    ('COUNTERTOP_MATERIAL.STONE',            'EN', 'Stone (granite, marble)'),
    ('COUNTERTOP_MATERIAL.QUARTZ_COMPOSITE', 'PL', 'Konglomerat kwarcowy'),
    ('COUNTERTOP_MATERIAL.QUARTZ_COMPOSITE', 'EN', 'Quartz composite'),
    ('COUNTERTOP_MATERIAL.COMPACT',          'PL', 'Płyta kompaktowa (Corian)'),
    ('COUNTERTOP_MATERIAL.COMPACT',          'EN', 'Compact board (Corian)')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 11. Typ łączenia blatu (COUNTERTOP_JOINT)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('COUNTERTOP_JOINT.NONE',           'PL', 'Brak'),
    ('COUNTERTOP_JOINT.NONE',           'EN', 'None'),
    ('COUNTERTOP_JOINT.ALUMINUM_STRIP', 'PL', 'Listewka aluminiowa'),
    ('COUNTERTOP_JOINT.ALUMINUM_STRIP', 'EN', 'Aluminium strip'),
    ('COUNTERTOP_JOINT.MITER_JOINT',    'PL', 'Łyżwa (skos 45°)'),
    ('COUNTERTOP_JOINT.MITER_JOINT',    'EN', 'Miter joint (45°)'),
    ('COUNTERTOP_JOINT.SEAMLESS',       'PL', 'Bezszwowe'),
    ('COUNTERTOP_JOINT.SEAMLESS',       'EN', 'Seamless')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 12. Typ krawędzi blatu (COUNTERTOP_EDGE)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('COUNTERTOP_EDGE.NONE',          'PL', 'Brak (przy ścianie)'),
    ('COUNTERTOP_EDGE.NONE',          'EN', 'None (wall side)'),
    ('COUNTERTOP_EDGE.ABS_EDGE',      'PL', 'Oklejina ABS/PVC'),
    ('COUNTERTOP_EDGE.ABS_EDGE',      'EN', 'ABS/PVC edge'),
    ('COUNTERTOP_EDGE.WOOD_EDGE',     'PL', 'Oklejina drewniana'),
    ('COUNTERTOP_EDGE.WOOD_EDGE',     'EN', 'Wood edge'),
    ('COUNTERTOP_EDGE.ALUMINUM_EDGE', 'PL', 'Listewka aluminiowa'),
    ('COUNTERTOP_EDGE.ALUMINUM_EDGE', 'EN', 'Aluminium strip'),
    ('COUNTERTOP_EDGE.POSTFORMED',    'PL', 'Postforming (zaokrąglona)'),
    ('COUNTERTOP_EDGE.POSTFORMED',    'EN', 'Postformed (rounded)'),
    ('COUNTERTOP_EDGE.PROFILED',      'PL', 'Frezowana (profilowa)'),
    ('COUNTERTOP_EDGE.PROFILED',      'EN', 'Profiled (routed)')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 13. Grubość blatu (COUNTERTOP_THICKNESS)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('COUNTERTOP_THICKNESS.28', 'PL', '28 mm'),
    ('COUNTERTOP_THICKNESS.28', 'EN', '28 mm'),
    ('COUNTERTOP_THICKNESS.38', 'PL', '38 mm (standard)'),
    ('COUNTERTOP_THICKNESS.38', 'EN', '38 mm (standard)'),
    ('COUNTERTOP_THICKNESS.40', 'PL', '40 mm'),
    ('COUNTERTOP_THICKNESS.40', 'EN', '40 mm'),
    ('COUNTERTOP_THICKNESS.60', 'PL', '60 mm (gruby)'),
    ('COUNTERTOP_THICKNESS.60', 'EN', '60 mm (thick)')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 14. Materiał cokołu (PLINTH_MATERIAL)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('PLINTH_MATERIAL.PVC',           'PL', 'PVC (standard)'),
    ('PLINTH_MATERIAL.PVC',           'EN', 'PVC (standard)'),
    ('PLINTH_MATERIAL.MDF_LAMINATED', 'PL', 'MDF laminowany'),
    ('PLINTH_MATERIAL.MDF_LAMINATED', 'EN', 'Laminated MDF'),
    ('PLINTH_MATERIAL.ALUMINUM',      'PL', 'Aluminium'),
    ('PLINTH_MATERIAL.ALUMINUM',      'EN', 'Aluminium'),
    ('PLINTH_MATERIAL.CHIPBOARD',     'PL', 'Płyta wiórowa'),
    ('PLINTH_MATERIAL.CHIPBOARD',     'EN', 'Chipboard')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 15. Typ nóżek (FEET_TYPE)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('FEET_TYPE.FEET_100', 'PL', 'Nóżki 100 mm (standard)'),
    ('FEET_TYPE.FEET_100', 'EN', 'Legs 100 mm (standard)'),
    ('FEET_TYPE.FEET_150', 'PL', 'Nóżki 150 mm (wysokie)'),
    ('FEET_TYPE.FEET_150', 'EN', 'Legs 150 mm (tall)')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 16. Mechanizm narożnika (CORNER_MECHANISM)
-- Tłumaczenia w 18-corner-mechanisms.sql (gdzie logicznie należą)

-- 17. Typ segmentu słupka (SEGMENT_TYPE)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('SEGMENT_TYPE.DRAWER',     'PL', 'Szuflady'),
    ('SEGMENT_TYPE.DRAWER',     'EN', 'Drawers'),
    ('SEGMENT_TYPE.DOOR',       'PL', 'Drzwi'),
    ('SEGMENT_TYPE.DOOR',       'EN', 'Door'),
    ('SEGMENT_TYPE.OPEN_SHELF', 'PL', 'Otwarte półki'),
    ('SEGMENT_TYPE.OPEN_SHELF', 'EN', 'Open shelves'),
    ('SEGMENT_TYPE.OVEN',       'PL', 'Piekarnik (wnęka)'),
    ('SEGMENT_TYPE.OVEN',       'EN', 'Oven (slot)'),
    ('SEGMENT_TYPE.MICROWAVE',  'PL', 'Mikrofalówka (wnęka)'),
    ('SEGMENT_TYPE.MICROWAVE',  'EN', 'Microwave (slot)')
ON CONFLICT (translation_key, lang) DO NOTHING;

-- 18. Typ obudowy bocznej (ENCLOSURE_TYPE)
INSERT INTO translation (translation_key, lang, value) VALUES
    ('ENCLOSURE_TYPE.NONE',                   'PL', 'Brak obudowy'),
    ('ENCLOSURE_TYPE.NONE',                   'EN', 'No enclosure'),
    ('ENCLOSURE_TYPE.SIDE_PLATE_WITH_PLINTH',  'PL', 'Płyta boczna + cokół'),
    ('ENCLOSURE_TYPE.SIDE_PLATE_WITH_PLINTH',  'EN', 'Side panel + plinth'),
    ('ENCLOSURE_TYPE.SIDE_PLATE_TO_FLOOR',     'PL', 'Płyta boczna do podłogi'),
    ('ENCLOSURE_TYPE.SIDE_PLATE_TO_FLOOR',     'EN', 'Side panel to floor'),
    ('ENCLOSURE_TYPE.PARALLEL_FILLER_STRIP',   'PL', 'Blenda równoległa'),
    ('ENCLOSURE_TYPE.PARALLEL_FILLER_STRIP',   'EN', 'Parallel filler strip')
ON CONFLICT (translation_key, lang) DO NOTHING;
