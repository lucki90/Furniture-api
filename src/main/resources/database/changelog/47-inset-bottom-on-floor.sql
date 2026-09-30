--liquibase formatted sql
--changeset furniture:47

-- Etap F1: front wpuszczany jest dostępny również dla korpusu z dolnym wieńcem na podłodze.
UPDATE translation
SET value = 'Front wpuszczany jest obecnie dostępny tylko dla standardowego profilu korpusu oraz wieńca dolnego na podłodze.'
WHERE translation_key = 'ex.cabinet.front.mounting.carcass.unsupported'
  AND lang = 'PL';

UPDATE translation
SET value = 'Inset mounting is currently supported only for standard and bottom-on-floor carcass profiles.'
WHERE translation_key = 'ex.cabinet.front.mounting.carcass.unsupported'
  AND lang = 'EN';
