--liquibase formatted sql
--changeset furniture:28

-- ============================================
-- BRAKUJĄCE KODY BŁĘDÓW DLA DOMENY BOARD
-- Dotyczy: BoardDto, BoardPricingService, BoardWeightCalculator,
--          BoardPriceKey, AbstractDrawerCalc,
--          DrawerFrontAndBoardsStrategyChooser, SegmentedFrontCalcStrategy,
--          AbstractCabinetTypeCalcFormula, FrontCalcInterface,
--          AbstractFrontCalcStrategy, CabinetStructureCalculator
-- ============================================

-- 1. Walidacja wymiarów płyt (BoardDto, BoardPricingService, BoardWeightCalculator)
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.validation.board.side.x.positive', 'PL', 'Wymiar X płyty musi być dodatni'),
       ('ex.validation.board.side.x.positive', 'EN', 'Board sideX must be positive'),
       ('ex.validation.board.side.y.positive', 'PL', 'Wymiar Y płyty musi być dodatni'),
       ('ex.validation.board.side.y.positive', 'EN', 'Board sideY must be positive'),
       ('ex.validation.board.thickness.positive', 'PL', 'Grubość płyty musi być dodatnia'),
       ('ex.validation.board.thickness.positive', 'EN', 'Board thickness must be positive'),
       ('ex.validation.board.veneer.x.range', 'PL', 'Liczba oklein X musi być w zakresie 0–{{maxVeneer}}'),
       ('ex.validation.board.veneer.x.range', 'EN', 'veneerX must be between 0 and {{maxVeneer}}'),
       ('ex.validation.board.veneer.y.range', 'PL', 'Liczba oklein Y musi być w zakresie 0–{{maxVeneer}}'),
       ('ex.validation.board.veneer.y.range', 'EN', 'veneerY must be between 0 and {{maxVeneer}}'),
       ('ex.validation.board.dimensions.positive', 'PL', 'Wymiary płyty muszą być dodatnie'),
       ('ex.validation.board.dimensions.positive', 'EN',
        'Board dimensions must be positive') ON CONFLICT (translation_key, lang) DO NOTHING;

-- 2. Walidacja klucza cenowego płyty (BoardPriceKey)
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.validation.board.price.key.material.blank', 'PL', 'Materiał płyty nie może być pusty'),
       ('ex.validation.board.price.key.material.blank', 'EN', 'Board material cannot be blank'),
       ('ex.validation.board.price.key.thickness.positive', 'PL', 'Grubość w kluczu cenowym musi być dodatnia'),
       ('ex.validation.board.price.key.thickness.positive', 'EN',
        'Board price key thickness must be positive') ON CONFLICT (translation_key, lang) DO NOTHING;

-- 3. Wymagane obiekty żądań (DrawerFrontAndBoardsStrategyChooser, SegmentedFrontCalcStrategy,
--    AbstractCabinetTypeCalcFormula, FrontCalcInterface, AbstractFrontCalcStrategy)
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.drawer.request.required', 'PL', 'Konfiguracja szuflady jest wymagana'),
       ('ex.drawer.request.required', 'EN', 'Drawer request is required'),
       ('ex.material.frontMaterial.required', 'PL', 'Materiał frontu jest wymagany'),
       ('ex.material.frontMaterial.required', 'EN',
        'Front material is required') ON CONFLICT (translation_key, lang) DO NOTHING;

-- 4. Błędy obliczeń szuflad (AbstractDrawerCalc)
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.validation.drawer.slide.length.map.empty', 'PL', 'Mapa długości prowadnic szuflad jest pusta'),
       ('ex.validation.drawer.slide.length.map.empty', 'EN', 'Drawer slide length map cannot be empty'),
       ('ex.calculation.drawer.slide.depth.too.small', 'PL',
        'Za mała głębokość dla prowadnicy szuflady (min. {{minimumDepth}} mm, było {{actualDepth}} mm)'),
       ('ex.calculation.drawer.slide.depth.too.small', 'EN',
        'Not enough space for drawer slide (minimum {{minimumDepth}} mm, was {{actualDepth}} mm)'),
       ('ex.calculation.drawer.slide.length.not.found', 'PL',
        'Nie znaleziono długości prowadnicy dla głębokości {{actualDepth}} mm'),
       ('ex.calculation.drawer.slide.length.not.found', 'EN',
        'No slide length available for depth {{actualDepth}} mm'),
       ('ex.calculation.drawer.back.height.too.small', 'PL',
        'Za mała wysokość tyłu szuflady (min. {{minimumHeight}} mm, było {{actualHeight}} mm)'),
       ('ex.calculation.drawer.back.height.too.small', 'EN',
        'Not enough space for drawer back (minimum {{minimumHeight}} mm, was {{actualHeight}} mm)'),
       ('ex.calculation.drawer.value.not.found', 'PL', 'Nie znaleziono wartości dla klucza {{requestedKey}}'),
       ('ex.calculation.drawer.value.not.found', 'EN',
        'No value found for key {{requestedKey}}') ON CONFLICT (translation_key, lang) DO NOTHING;



