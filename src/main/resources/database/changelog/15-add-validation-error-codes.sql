--liquibase formatted sql
--changeset furniture:15

-- ============================================
-- TŁUMACZENIA BŁĘDÓW WALIDACJI Z PLACEHOLDERAMI
-- Format: {{nazwaArgumentu}} - frontend podstawia wartości
-- ============================================

-- 1. Walidacja ścian kuchni
INSERT INTO translation (translation_key, lang, value)
VALUES ('wall.type.required', 'PL', 'Typ ściany jest wymagany'),
       ('wall.type.required', 'EN', 'Wall type is required'),
       ('wall.width.min', 'PL', 'Szerokość ściany musi wynosić co najmniej {{min}} mm'),
       ('wall.width.min', 'EN', 'Wall width must be at least {{min}} mm'),
       ('wall.width.max', 'PL', 'Szerokość ściany może wynosić maksymalnie {{max}} mm'),
       ('wall.width.max', 'EN', 'Wall width must be at most {{max}} mm'),
       ('wall.height.min', 'PL', 'Wysokość ściany musi wynosić co najmniej {{min}} mm'),
       ('wall.height.min', 'EN', 'Wall height must be at least {{min}} mm'),
       ('wall.height.max', 'PL', 'Wysokość ściany może wynosić maksymalnie {{max}} mm'),
       ('wall.height.max', 'EN', 'Wall height must be at most {{max}} mm');

-- 2. Ogólne kody walidacji (dla standardowych adnotacji @Min, @Max, @NotNull)
INSERT INTO translation (translation_key, lang, value)
VALUES ('field.min', 'PL', 'Wartość musi wynosić co najmniej {{min}}'),
       ('field.min', 'EN', 'Value must be at least {{min}}'),
       ('field.max', 'PL', 'Wartość może wynosić maksymalnie {{max}}'),
       ('field.max', 'EN', 'Value must be at most {{max}}'),
       ('field.required', 'PL', 'To pole jest wymagane'),
       ('field.required', 'EN', 'This field is required'),
       ('field.not.blank', 'PL', 'To pole nie może być puste'),
       ('field.not.blank', 'EN', 'This field cannot be blank'),
       ('field.size', 'PL', 'Rozmiar musi być pomiędzy {{min}} a {{max}}'),
       ('field.size', 'EN', 'Size must be between {{min}} and {{max}}'),
       ('field.email.invalid', 'PL', 'Nieprawidłowy format adresu email'),
       ('field.email.invalid', 'EN', 'Invalid email address format');

-- 3. Kody błędów JSON
INSERT INTO translation (translation_key, lang, value)
VALUES ('json.malformed', 'PL', 'Nieprawidłowy format JSON'),
       ('json.malformed', 'EN', 'Malformed JSON request'),
       ('json.invalid.value', 'PL', 'Nieprawidłowy typ wartości w polu'),
       ('json.invalid.value', 'EN', 'Invalid value type in field'),
       ('json.unexpected.char', 'PL', 'Nieoczekiwany znak w JSON'),
       ('json.unexpected.char', 'EN', 'Unexpected character in JSON'),
       ('json.incomplete', 'PL', 'Niekompletne żądanie JSON'),
       ('json.incomplete', 'EN', 'Incomplete JSON request'),
       ('json.missing.field', 'PL', 'Brak wymaganego pola: {{field}}'),
       ('json.missing.field', 'EN', 'Missing required field: {{field}}'),
       ('json.invalid.format', 'PL', 'Nieprawidłowy format żądania'),
       ('json.invalid.format', 'EN', 'Invalid request format');

-- 4. Ogólne kody błędów
INSERT INTO translation (translation_key, lang, value)
VALUES ('validation.error', 'PL', 'Błąd walidacji'),
       ('validation.error', 'EN', 'Validation error'),
       ('validation.failed', 'PL', 'Walidacja nie powiodła się'),
       ('validation.failed', 'EN', 'Validation failed'),
       ('resource.not.found', 'PL', 'Zasób nie został znaleziony'),
       ('resource.not.found', 'EN', 'Resource not found'),
       ('translation.not.found', 'PL', 'Tłumaczenie nie zostało znalezione'),
       ('translation.not.found', 'EN', 'Translation not found'),
       ('calculation.failed', 'PL', 'Błąd podczas obliczeń'),
       ('calculation.failed', 'EN', 'Calculation failed'),
       ('internal.error', 'PL', 'Wewnętrzny błąd serwera'),
       ('internal.error', 'EN', 'Internal server error');

COMMIT;
