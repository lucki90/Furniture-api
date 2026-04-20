--liquibase formatted sql
--changeset furniture:13

-- ============================================
-- TŁUMACZENIA KOMUNIKATÓW BŁĘDÓW (PL, EN)
-- ============================================

-- 1. Ogólne kody API
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.validation.error', 'PL', 'Błąd walidacji'),
       ('ex.validation.error', 'EN', 'Validation error'),
       ('ex.validation.failed', 'PL', 'Walidacja nie powiodła się'),
       ('ex.validation.failed', 'EN', 'Validation failed'),
       ('ex.not.found', 'PL', 'Nie znaleziono zasobu'),
       ('ex.not.found', 'EN', 'Resource not found'),
       ('ex.resource.not.found', 'PL', 'Nie znaleziono zasobu'),
       ('ex.resource.not.found', 'EN', 'Resource not found'),
       ('ex.translation.not.found', 'PL', 'Tłumaczenie nie zostało znalezione'),
       ('ex.translation.not.found', 'EN', 'Translation not found'),
       ('ex.bad.request', 'PL', 'Nieprawidłowe żądanie'),
       ('ex.bad.request', 'EN', 'Bad request'),
       ('ex.illegal.argument', 'PL', 'Nieprawidłowy argument żądania'),
       ('ex.illegal.argument', 'EN', 'Invalid request argument'),
       ('ex.authentication.required', 'PL', 'Wymagane uwierzytelnienie'),
       ('ex.authentication.required', 'EN', 'Authentication required'),
       ('ex.access.denied', 'PL', 'Brak uprawnień'),
       ('ex.access.denied', 'EN', 'Access denied'),
       ('ex.internal.error', 'PL', 'Wewnętrzny błąd serwera'),
       ('ex.internal.error', 'EN', 'Internal server error');

-- 2. Kody autoryzacji i plików
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.auth.duplicate.email', 'PL', 'Email jest już zajęty'),
       ('ex.auth.duplicate.email', 'EN', 'Email is already in use'),
       ('ex.auth.invalid.credentials', 'PL', 'Nieprawidłowy email lub hasło'),
       ('ex.auth.invalid.credentials', 'EN', 'Invalid email or password'),
       ('ex.auth.account.deactivated', 'PL', 'Konto jest nieaktywne'),
       ('ex.auth.account.deactivated', 'EN', 'Account is inactive'),
       ('ex.auth.invalid.refresh.token', 'PL', 'Nieprawidłowy token odświeżający'),
       ('ex.auth.invalid.refresh.token', 'EN', 'Invalid refresh token'),
       ('ex.auth.user.not.found', 'PL', 'Użytkownik nie został znaleziony'),
       ('ex.auth.user.not.found', 'EN', 'User not found'),
       ('ex.file.type.not.allowed', 'PL', 'Typ pliku jest niedozwolony'),
       ('ex.file.type.not.allowed', 'EN', 'File type is not allowed'),
       ('ex.file.size.exceeds.limit', 'PL', 'Rozmiar pliku przekracza dozwolony limit'),
       ('ex.file.size.exceeds.limit', 'EN', 'File size exceeds allowed limit'),
       ('ex.file.empty', 'PL', 'Plik jest pusty'),
       ('ex.file.empty', 'EN', 'File is empty'),
       ('ex.file.read.failed', 'PL', 'Nie udalo sie odczytac pliku'),
       ('ex.file.read.failed', 'EN', 'Failed to read file');

-- 3. Zasoby nie znalezione
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.user.not.found', 'PL', 'Użytkownik nie został znaleziony'),
       ('ex.user.not.found', 'EN', 'User not found'),
       ('ex.project.not.found', 'PL', 'Projekt nie został znaleziony'),
       ('ex.project.not.found', 'EN', 'Project not found'),
       ('ex.material.not.found', 'PL', 'Materiał nie został znaleziony'),
       ('ex.material.not.found', 'EN', 'Material not found'),
       ('ex.component.not.found', 'PL', 'Komponent nie został znaleziony'),
       ('ex.component.not.found', 'EN', 'Component not found'),
       ('ex.price.not.found', 'PL', 'Cena nie została znaleziona'),
       ('ex.price.not.found', 'EN', 'Price not found'),
       ('ex.config.not.found', 'PL', 'Konfiguracja nie została znaleziona'),
       ('ex.config.not.found', 'EN', 'Configuration not found'),
       ('ex.drawer.system.not.found', 'PL', 'System szuflad nie został znaleziony'),
       ('ex.drawer.system.not.found', 'EN', 'Drawer system not found');

-- 4. Błędy obliczeń i cen
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.calculation.error', 'PL', 'Błąd obliczeń'),
       ('ex.calculation.error', 'EN', 'Calculation error'),
       ('ex.hinge.calculation.error', 'PL', 'Błąd podczas obliczania zawiasów'),
       ('ex.hinge.calculation.error', 'EN', 'Error calculating hinges'),
       ('ex.lift.calculation.error', 'PL', 'Błąd podczas obliczania podnośników'),
       ('ex.lift.calculation.error', 'EN', 'Error calculating lifts'),
       ('ex.drawer.calculation.error', 'PL', 'Błąd podczas obliczania szuflady'),
       ('ex.drawer.calculation.error', 'EN', 'Error calculating drawer'),
       ('ex.board.calculation.error', 'PL', 'Błąd podczas obliczania płyty'),
       ('ex.board.calculation.error', 'EN', 'Error calculating board'),
       ('ex.front.calculation.error', 'PL', 'Błąd podczas obliczania frontu'),
       ('ex.front.calculation.error', 'EN', 'Error calculating front'),
       ('ex.price.calculation.error', 'PL', 'Błąd podczas obliczania ceny'),
       ('ex.price.calculation.error', 'EN', 'Error calculating price'),
       ('ex.price.not.available', 'PL', 'Cena niedostępna dla tej konfiguracji'),
       ('ex.price.not.available', 'EN', 'Price not available for this configuration'),
       ('ex.price.entry.missing', 'PL', 'Brak wpisu cenowego'),
       ('ex.price.entry.missing', 'EN', 'Price entry is missing');

-- 5. Błędy domenowe projektu i wymiarów
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.cabinet.exceeds.wall.width', 'PL',
        'Szafka {{cabinetId}}: {{actual}}mm przekracza dostępną szerokość ściany (max {{max}}mm)'),
       ('ex.cabinet.exceeds.wall.width', 'EN',
        'Cabinet {{cabinetId}}: {{actual}}mm exceeds available wall width (max {{max}}mm)'),
       ('ex.cabinet.exceeds.wall.height', 'PL',
        'Szafka {{cabinetId}}: {{actual}}mm przekracza dostępną wysokość ściany (max {{max}}mm)'),
       ('ex.cabinet.exceeds.wall.height', 'EN',
        'Cabinet {{cabinetId}}: {{actual}}mm exceeds available wall height (max {{max}}mm)'),
       ('ex.cabinets.overlap', 'PL', 'Szafki {{cabinetId1}} i {{cabinetId2}} nachodzą na siebie'),
       ('ex.cabinets.overlap', 'EN', 'Cabinets {{cabinetId1}} and {{cabinetId2}} overlap on the wall'),
       ('ex.cabinet.position.invalid', 'PL', 'Nieprawidłowa pozycja szafki'),
       ('ex.cabinet.position.invalid', 'EN', 'Invalid cabinet position'),
       ('ex.project.access.denied', 'PL', 'Nie jesteś właścicielem tego projektu'),
       ('ex.project.access.denied', 'EN', 'You do not own this project'),
       ('ex.project.status.transition.invalid', 'PL', 'Zmiana statusu projektu jest niedozwolona'),
       ('ex.project.status.transition.invalid', 'EN', 'Project status transition is not allowed'),
       ('ex.dimension.too.small', 'PL', 'Wymiar jest za mały'),
       ('ex.dimension.too.small', 'EN', 'Dimension is too small'),
       ('ex.dimension.too.large', 'PL', 'Wymiar jest za duży'),
       ('ex.dimension.too.large', 'EN', 'Dimension is too large'),
       ('ex.dimension.exceeds.sheet', 'PL', 'Wymiar przekracza maksymalny rozmiar arkusza'),
       ('ex.dimension.exceeds.sheet', 'EN', 'Dimension exceeds maximum sheet size'),
       ('ex.dimension.height.exceeds.max', 'PL', 'Wysokość przekracza maksymalną dozwoloną wartość'),
       ('ex.dimension.height.exceeds.max', 'EN', 'Height exceeds maximum allowed value'),
       ('ex.dimension.width.exceeds.max', 'PL', 'Szerokość przekracza maksymalną dozwoloną wartość'),
       ('ex.dimension.width.exceeds.max', 'EN', 'Width exceeds maximum allowed value'),
       ('ex.dimension.depth.exceeds.max', 'PL', 'Głębokość przekracza maksymalną dozwoloną wartość'),
       ('ex.dimension.depth.exceeds.max', 'EN', 'Depth exceeds maximum allowed value'),
       ('ex.user.role.invalid', 'PL', 'Rola uzytkownika jest nieprawidlowa'),
       ('ex.user.role.invalid', 'EN', 'User role is invalid');


