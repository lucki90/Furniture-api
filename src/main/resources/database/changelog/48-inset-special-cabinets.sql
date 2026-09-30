--liquibase formatted sql
--changeset furniture:48

-- Etap F2: rozszerzony zakres frontów wpuszczanych oraz jawna blokada podnośników
-- wymagających dodatkowych klocków/listw montażowych, których obecny BOM nie opisuje.
UPDATE translation
SET value = 'Ten profil korpusu nie obsługuje frontu wpuszczanego.'
WHERE translation_key = 'ex.cabinet.front.mounting.carcass.unsupported' AND lang = 'PL';

UPDATE translation
SET value = 'Inset mounting is not supported for this carcass profile.'
WHERE translation_key = 'ex.cabinet.front.mounting.carcass.unsupported' AND lang = 'EN';

UPDATE translation
SET value = 'Ta konfiguracja segmentów nie obsługuje frontu wpuszczanego.'
WHERE translation_key = 'ex.cabinet.front.mounting.segments.unsupported' AND lang = 'PL';

UPDATE translation
SET value = 'This segment configuration is not supported for inset mounting.'
WHERE translation_key = 'ex.cabinet.front.mounting.segments.unsupported' AND lang = 'EN';

UPDATE translation
SET value = 'Ta konfiguracja frontu nie obsługuje osadzenia wpuszczanego.'
WHERE translation_key = 'ex.cabinet.front.mounting.front.type.unsupported' AND lang = 'PL';

UPDATE translation
SET value = 'This front configuration is not supported for inset mounting.'
WHERE translation_key = 'ex.cabinet.front.mounting.front.type.unsupported' AND lang = 'EN';

INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.cabinet.front.mounting.lift.unsupported', 'PL',
        'Ten podnośnik wymaga dodatkowych elementów montażowych dla frontu wpuszczanego, których nie ma w BOM.'),
       ('ex.cabinet.front.mounting.lift.unsupported', 'EN',
        'This lift mechanism requires dedicated inset mounting blocks that are not part of the BOM.')
ON CONFLICT (translation_key, lang) DO NOTHING;
