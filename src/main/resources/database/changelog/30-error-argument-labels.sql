--liquibase formatted sql
--changeset furniture:30

-- ============================================
-- TŁUMACZENIA ETYKIET ARGUMENTÓW BŁĘDÓW
-- Kategoria: ARGUMENT_LABEL.*
-- Używane przez frontend do lokalizacji nazw pól w szczegółach błędu
-- ============================================

INSERT INTO translation (translation_key, lang, value)
VALUES
    -- Wymiary
    ('ARGUMENT_LABEL.actual',          'PL', 'Wartość aktualna'),
    ('ARGUMENT_LABEL.actual',          'EN', 'Actual value'),
    ('ARGUMENT_LABEL.max',             'PL', 'Wartość maksymalna'),
    ('ARGUMENT_LABEL.max',             'EN', 'Maximum value'),
    ('ARGUMENT_LABEL.min',             'PL', 'Wartość minimalna'),
    ('ARGUMENT_LABEL.min',             'EN', 'Minimum value'),
    ('ARGUMENT_LABEL.height',          'PL', 'Wysokość'),
    ('ARGUMENT_LABEL.height',          'EN', 'Height'),
    ('ARGUMENT_LABEL.width',           'PL', 'Szerokość'),
    ('ARGUMENT_LABEL.width',           'EN', 'Width'),
    ('ARGUMENT_LABEL.thickness',       'PL', 'Grubość'),
    ('ARGUMENT_LABEL.thickness',       'EN', 'Thickness'),
    ('ARGUMENT_LABEL.actualWidth',     'PL', 'Aktualna szerokość'),
    ('ARGUMENT_LABEL.actualWidth',     'EN', 'Actual width'),
    ('ARGUMENT_LABEL.actualHeight',    'PL', 'Aktualna wysokość'),
    ('ARGUMENT_LABEL.actualHeight',    'EN', 'Actual height'),
    ('ARGUMENT_LABEL.actualDepth',     'PL', 'Aktualna głębokość'),
    ('ARGUMENT_LABEL.actualDepth',     'EN', 'Actual depth'),
    ('ARGUMENT_LABEL.actualWeight',    'PL', 'Aktualna waga frontu'),
    ('ARGUMENT_LABEL.actualWeight',    'EN', 'Actual front weight'),
    ('ARGUMENT_LABEL.actualGap',       'PL', 'Aktualna przestrzeń robocza'),
    ('ARGUMENT_LABEL.actualGap',       'EN', 'Actual workspace gap'),
    ('ARGUMENT_LABEL.minimumWidth',    'PL', 'Minimalna szerokość'),
    ('ARGUMENT_LABEL.minimumWidth',    'EN', 'Minimum width'),
    ('ARGUMENT_LABEL.minimumHeight',   'PL', 'Minimalna wysokość'),
    ('ARGUMENT_LABEL.minimumHeight',   'EN', 'Minimum height'),
    ('ARGUMENT_LABEL.minimumDepth',    'PL', 'Minimalna głębokość'),
    ('ARGUMENT_LABEL.minimumDepth',    'EN', 'Minimum depth'),
    ('ARGUMENT_LABEL.minimumGap',      'PL', 'Minimalna przestrzeń robocza'),
    ('ARGUMENT_LABEL.minimumGap',      'EN', 'Minimum workspace gap'),
    -- Identyfikatory szafek i ścian
    ('ARGUMENT_LABEL.cabinetId',       'PL', 'Szafka'),
    ('ARGUMENT_LABEL.cabinetId',       'EN', 'Cabinet'),
    ('ARGUMENT_LABEL.cabinetId1',      'PL', 'Szafka 1'),
    ('ARGUMENT_LABEL.cabinetId1',      'EN', 'Cabinet 1'),
    ('ARGUMENT_LABEL.cabinetId2',      'PL', 'Szafka 2'),
    ('ARGUMENT_LABEL.cabinetId2',      'EN', 'Cabinet 2'),
    -- Statusy projektu
    ('ARGUMENT_LABEL.from',            'PL', 'Status z'),
    ('ARGUMENT_LABEL.from',            'EN', 'Status from'),
    ('ARGUMENT_LABEL.to',              'PL', 'Status na'),
    ('ARGUMENT_LABEL.to',              'EN', 'Status to'),
    -- Inne
    ('ARGUMENT_LABEL.context',         'PL', 'Kontekst'),
    ('ARGUMENT_LABEL.context',         'EN', 'Context'),
    ('ARGUMENT_LABEL.reason',          'PL', 'Powód'),
    ('ARGUMENT_LABEL.reason',          'EN', 'Reason'),
    ('ARGUMENT_LABEL.rectangle',       'PL', 'Obszar'),
    ('ARGUMENT_LABEL.rectangle',       'EN', 'Rectangle'),
    ('ARGUMENT_LABEL.errors',          'PL', 'Szczegóły błędów'),
    ('ARGUMENT_LABEL.errors',          'EN', 'Error details'),
    ('ARGUMENT_LABEL.requestedKey',    'PL', 'Klucz tłumaczenia'),
    ('ARGUMENT_LABEL.requestedKey',    'EN', 'Translation key'),
    ('ARGUMENT_LABEL.maxVeneer',       'PL', 'Maks. okleina'),
    ('ARGUMENT_LABEL.maxVeneer',       'EN', 'Max veneer'),
    ('ARGUMENT_LABEL.countertopHeight','PL', 'Wysokość blatu'),
    ('ARGUMENT_LABEL.countertopHeight','EN', 'Countertop height'),
    ('ARGUMENT_LABEL.cabinetBottom',   'PL', 'Dół szafki'),
    ('ARGUMENT_LABEL.cabinetBottom',   'EN', 'Cabinet bottom');

-- ============================================
-- BRAKUJĄCE TŁUMACZENIA BŁĘDÓW DOMENOWYCH
-- ============================================

-- Zawiasy
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.validation.hinge.not.found', 'PL', 'Front jest zbyt ciężki lub zbyt wysoki — brak pasującej konfiguracji zawiasów (waga: {{actualWeight}} kg, wysokość: {{actualHeight}} mm)'),
       ('ex.validation.hinge.not.found', 'EN', 'Front door is too heavy or too high — no matching hinge configuration found (weight: {{actualWeight}} kg, height: {{actualHeight}} mm)');

-- Podnośniki gazowe
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.validation.gas.lift.not.found', 'PL', 'Brak podnośnika pasującego do wymiarów frontu (szerokość: {{actualWidth}} mm, wysokość: {{actualHeight}} mm)'),
       ('ex.validation.gas.lift.not.found', 'EN', 'No gas lift matches the front dimensions (width: {{actualWidth}} mm, height: {{actualHeight}} mm)'),
       ('ex.validation.gas.lift.width.out.of.range', 'PL', 'Szerokość frontu {{actualWidth}} mm jest poza dopuszczalnym zakresem (min. {{minimumWidth}} mm)'),
       ('ex.validation.gas.lift.width.out.of.range', 'EN', 'Front width {{actualWidth}} mm is out of allowed range (min. {{minimumWidth}} mm)'),
       ('ex.validation.gas.lift.height.out.of.range', 'PL', 'Wysokość frontu {{actualHeight}} mm jest poza dopuszczalnym zakresem (min. {{minimumHeight}} mm)'),
       ('ex.validation.gas.lift.height.out.of.range', 'EN', 'Front height {{actualHeight}} mm is out of allowed range (min. {{minimumHeight}} mm)');

-- Przestrzeń robocza
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.workspace.gap.too.small', 'PL', 'Szafka {{cabinetId}}: przestrzeń robocza {{actualGap}} mm jest mniejsza niż wymagane minimum {{minimumGap}} mm'),
       ('ex.workspace.gap.too.small', 'EN', 'Cabinet {{cabinetId}}: workspace gap {{actualGap}} mm is below the minimum required {{minimumGap}} mm');

-- Zmiana statusu projektu (aktualizacja istniejących wpisów — dodajemy argumenty)
UPDATE translation
SET value = 'Niedozwolona zmiana statusu projektu: {{from}} → {{to}}'
WHERE translation_key = 'ex.project.status.transition.invalid' AND lang = 'PL';

UPDATE translation
SET value = 'Invalid project status transition: {{from}} → {{to}}'
WHERE translation_key = 'ex.project.status.transition.invalid' AND lang = 'EN';

-- Nieprawidłowa pozycja szafki (aktualizacja — dodajemy cabinetId i reason)
UPDATE translation
SET value = 'Nieprawidłowa pozycja szafki {{cabinetId}}: {{reason}}'
WHERE translation_key = 'ex.cabinet.position.invalid' AND lang = 'PL';

UPDATE translation
SET value = 'Invalid cabinet position for {{cabinetId}}: {{reason}}'
WHERE translation_key = 'ex.cabinet.position.invalid' AND lang = 'EN';
