--liquibase formatted sql
--changeset furniture:13

-- ============================================
-- TŁUMACZENIA KOMUNIKATÓW BŁĘDÓW (PL, EN)
-- ============================================

-- 1. Ogólne błędy
INSERT INTO translation (translation_key, lang, value)
VALUES ('ERROR.VALIDATION', 'PL', 'Błąd walidacji'),
       ('ERROR.VALIDATION', 'EN', 'Validation error'),
       ('ERROR.NOT_FOUND', 'PL', 'Nie znaleziono'),
       ('ERROR.NOT_FOUND', 'EN', 'Not found'),
       ('ERROR.CALCULATION', 'PL', 'Błąd obliczeń'),
       ('ERROR.CALCULATION', 'EN', 'Calculation error'),
       ('ERROR.TRANSLATION', 'PL', 'Błąd tłumaczenia'),
       ('ERROR.TRANSLATION', 'EN', 'Translation error'),
       ('ERROR.INTERNAL', 'PL', 'Wewnętrzny błąd serwera'),
       ('ERROR.INTERNAL', 'EN', 'Internal server error'),
       ('ERROR.BAD_REQUEST', 'PL', 'Nieprawidłowe żądanie'),
       ('ERROR.BAD_REQUEST', 'EN', 'Bad request'),
       ('ERROR.ACCESS_DENIED', 'PL', 'Brak dostępu'),
       ('ERROR.ACCESS_DENIED', 'EN', 'Access denied');

-- 2. Komunikaty walidacji
INSERT INTO translation (translation_key, lang, value)
VALUES ('ERROR.VALIDATION_FAILED', 'PL', 'Walidacja żądania nie powiodła się'),
       ('ERROR.VALIDATION_FAILED', 'EN', 'Request validation failed'),
       ('ERROR.CONSTRAINT_VALIDATION_FAILED', 'PL', 'Walidacja ograniczeń nie powiodła się'),
       ('ERROR.CONSTRAINT_VALIDATION_FAILED', 'EN', 'Constraint validation failed');

-- 3. Błędy JSON
INSERT INTO translation (translation_key, lang, value)
VALUES ('ERROR.JSON_MALFORMED', 'PL', 'Nieprawidłowy format JSON'),
       ('ERROR.JSON_MALFORMED', 'EN', 'Malformed JSON request'),
       ('ERROR.JSON_INVALID_VALUE', 'PL', 'Nieprawidłowy typ wartości w JSON'),
       ('ERROR.JSON_INVALID_VALUE', 'EN', 'Invalid value type in JSON request'),
       ('ERROR.JSON_UNEXPECTED_CHAR', 'PL', 'Nieoczekiwany znak w JSON'),
       ('ERROR.JSON_UNEXPECTED_CHAR', 'EN', 'Malformed JSON: unexpected character'),
       ('ERROR.JSON_INCOMPLETE', 'PL', 'Niekompletny JSON'),
       ('ERROR.JSON_INCOMPLETE', 'EN', 'Malformed JSON: incomplete request body'),
       ('ERROR.JSON_MISSING_FIELD', 'PL', 'Brak wymaganego pola'),
       ('ERROR.JSON_MISSING_FIELD', 'EN', 'Missing required field'),
       ('ERROR.JSON_INVALID_FORMAT', 'PL', 'Nieprawidłowy format JSON'),
       ('ERROR.JSON_INVALID_FORMAT', 'EN', 'Invalid JSON request format');

-- 4. Nieoczekiwany błąd
INSERT INTO translation (translation_key, lang, value)
VALUES ('ERROR.UNEXPECTED', 'PL', 'Wystąpił nieoczekiwany błąd'),
       ('ERROR.UNEXPECTED', 'EN', 'An unexpected error occurred');

-- 5. Nie znaleziono zasobu
INSERT INTO translation (translation_key, lang, value)
VALUES ('ERROR.USER_NOT_FOUND', 'PL', 'Użytkownik nie został znaleziony'),
       ('ERROR.USER_NOT_FOUND', 'EN', 'User not found'),
       ('ERROR.PROJECT_NOT_FOUND', 'PL', 'Projekt nie został znaleziony'),
       ('ERROR.PROJECT_NOT_FOUND', 'EN', 'Project not found'),
       ('ERROR.MATERIAL_NOT_FOUND', 'PL', 'Materiał nie został znaleziony'),
       ('ERROR.MATERIAL_NOT_FOUND', 'EN', 'Material not found'),
       ('ERROR.COMPONENT_NOT_FOUND', 'PL', 'Komponent nie został znaleziony'),
       ('ERROR.COMPONENT_NOT_FOUND', 'EN', 'Component not found'),
       ('ERROR.PRICE_NOT_FOUND', 'PL', 'Cena nie została znaleziona'),
       ('ERROR.PRICE_NOT_FOUND', 'EN', 'Price not found'),
       ('ERROR.CONFIG_NOT_FOUND', 'PL', 'Konfiguracja nie została znaleziona'),
       ('ERROR.CONFIG_NOT_FOUND', 'EN', 'Configuration not found'),
       ('ERROR.DRAWER_SYSTEM_NOT_FOUND', 'PL', 'System szuflad nie został znaleziony'),
       ('ERROR.DRAWER_SYSTEM_NOT_FOUND', 'EN', 'Drawer system not found');

-- 6. Błędy projektu kuchni
INSERT INTO translation (translation_key, lang, value)
VALUES ('ERROR.CABINET_EXCEEDS_WALL_WIDTH', 'PL', 'Szafka przekracza szerokość ściany'),
       ('ERROR.CABINET_EXCEEDS_WALL_WIDTH', 'EN', 'Cabinet exceeds wall width'),
       ('ERROR.CABINET_EXCEEDS_WALL_HEIGHT', 'PL', 'Szafka przekracza wysokość ściany'),
       ('ERROR.CABINET_EXCEEDS_WALL_HEIGHT', 'EN', 'Cabinet exceeds wall height'),
       ('ERROR.CABINETS_OVERLAP', 'PL', 'Szafki nachodzą na siebie'),
       ('ERROR.CABINETS_OVERLAP', 'EN', 'Cabinets overlap on the wall'),
       ('ERROR.INVALID_CABINET_POSITION', 'PL', 'Nieprawidłowa pozycja szafki'),
       ('ERROR.INVALID_CABINET_POSITION', 'EN', 'Invalid cabinet position'),
       ('ERROR.KITCHEN_CABINET_TYPE_REQUIRED', 'PL', 'Typ szafki kuchennej jest wymagany'),
       ('ERROR.KITCHEN_CABINET_TYPE_REQUIRED', 'EN', 'Kitchen cabinet type is required'),
       ('ERROR.PROJECT_ACCESS_DENIED', 'PL', 'Nie jesteś właścicielem tego projektu'),
       ('ERROR.PROJECT_ACCESS_DENIED', 'EN', 'You don''t own this project');

-- 7. Walidacja wymiarów
INSERT INTO translation (translation_key, lang, value)
VALUES ('ERROR.DIMENSION_TOO_SMALL', 'PL', 'Wymiar jest za mały'),
       ('ERROR.DIMENSION_TOO_SMALL', 'EN', 'Dimension is too small'),
       ('ERROR.DIMENSION_TOO_LARGE', 'PL', 'Wymiar jest za duży'),
       ('ERROR.DIMENSION_TOO_LARGE', 'EN', 'Dimension is too large'),
       ('ERROR.DIMENSION_EXCEEDS_SHEET', 'PL', 'Wymiar przekracza maksymalny rozmiar arkusza'),
       ('ERROR.DIMENSION_EXCEEDS_SHEET', 'EN', 'Dimension exceeds maximum sheet size'),
       ('ERROR.HEIGHT_EXCEEDS_MAX', 'PL', 'Wysokość przekracza maksymalną dozwoloną wartość'),
       ('ERROR.HEIGHT_EXCEEDS_MAX', 'EN', 'Height exceeds maximum allowed'),
       ('ERROR.WIDTH_EXCEEDS_MAX', 'PL', 'Szerokość przekracza maksymalną dozwoloną wartość'),
       ('ERROR.WIDTH_EXCEEDS_MAX', 'EN', 'Width exceeds maximum allowed'),
       ('ERROR.DEPTH_EXCEEDS_MAX', 'PL', 'Głębokość przekracza maksymalną dozwoloną wartość'),
       ('ERROR.DEPTH_EXCEEDS_MAX', 'EN', 'Depth exceeds maximum allowed');

-- 8. Błędy obliczeń
INSERT INTO translation (translation_key, lang, value)
VALUES ('ERROR.HINGE_CALCULATION', 'PL', 'Błąd podczas obliczania zawiasów'),
       ('ERROR.HINGE_CALCULATION', 'EN', 'Error calculating hinges'),
       ('ERROR.LIFT_CALCULATION', 'PL', 'Błąd podczas obliczania podnośników'),
       ('ERROR.LIFT_CALCULATION', 'EN', 'Error calculating gas lifts'),
       ('ERROR.DRAWER_CALCULATION', 'PL', 'Błąd podczas obliczania szuflady'),
       ('ERROR.DRAWER_CALCULATION', 'EN', 'Error calculating drawer'),
       ('ERROR.BOARD_CALCULATION', 'PL', 'Błąd podczas obliczania płyty'),
       ('ERROR.BOARD_CALCULATION', 'EN', 'Error calculating board'),
       ('ERROR.FRONT_CALCULATION', 'PL', 'Błąd podczas obliczania frontu'),
       ('ERROR.FRONT_CALCULATION', 'EN', 'Error calculating front'),
       ('ERROR.PRICE_CALCULATION', 'PL', 'Błąd podczas obliczania ceny'),
       ('ERROR.PRICE_CALCULATION', 'EN', 'Error calculating price');

-- 9. Błędy cen
INSERT INTO translation (translation_key, lang, value)
VALUES ('ERROR.PRICE_NOT_AVAILABLE', 'PL', 'Cena niedostępna dla tej konfiguracji'),
       ('ERROR.PRICE_NOT_AVAILABLE', 'EN', 'Price not available for this configuration'),
       ('ERROR.PRICE_ENTRY_MISSING', 'PL', 'Brak wpisu cenowego'),
       ('ERROR.PRICE_ENTRY_MISSING', 'EN', 'Price entry is missing');

COMMIT;
