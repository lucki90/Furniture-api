--liquibase formatted sql
--changeset furniture:46

-- ============================================
-- FRONT WPUSZCZANY — ZESTAW ZAWIASU I WIERCENIE
--
-- Zestaw: Blum CLIP top BLUMOTION 110° 71B3750 na wkręty + prowadnik 173H7100.
-- Cena orientacyjna brutto z 2026-09-25: 13,03 PLN + 2,02 PLN = 15,05 PLN za zestaw.
-- Wiercenie ma tę samą stawkę co HINGE_MILLING (price_entry=44), ale osobny kod technologiczny.
-- ============================================

-- Identyfikatory 327-329 w price_entry są zajęte przez presety płyt MDF (migracja 41),
-- dlatego zestaw zawiasu wpuszczanego dostaje pierwszy wolny numer 330.
INSERT INTO price_entry (id, unit, currency, current_price)
VALUES (330, 'GENERAL.UNIT_PIECE', 'PLN', 15.05)
ON CONFLICT (id) DO NOTHING;

INSERT INTO component_variant (id, component_id, model_code, additional_info, price_entry_id, translation_key)
VALUES (327, 1, 'BLUM_CLIP_TOP_BLUMOTION_110_INSET_SET',
        '71B3750 na wkręty + prowadnik 173H7100; komplet na jeden punkt zawiasowy',
        330, 'HINGE_TYPE.BLUM_CLIP_TOP_BLUMOTION_110_INSET_SET')
ON CONFLICT (id) DO NOTHING;

INSERT INTO job_variant (id, job_id, variant_code, unit, thickness_threshold_mm, material_id, price_entry_id,
                         translation_key)
VALUES (7, 2, 'HINGE_MILLING_INSET', 'piece', NULL, NULL, 44, 'MILLING_TYPE.HINGE_MILLING_INSET')
ON CONFLICT (id) DO NOTHING;

INSERT INTO translation (translation_key, lang, value)
VALUES ('HINGE_TYPE.BLUM_CLIP_TOP_BLUMOTION_110_INSET_SET', 'PL',
        'Blum CLIP top BLUMOTION 110° wpuszczany 71B3750 z prowadnikiem'),
       ('HINGE_TYPE.BLUM_CLIP_TOP_BLUMOTION_110_INSET_SET', 'EN',
        'Blum CLIP top BLUMOTION 110° inset 71B3750 with mounting plate'),
       ('MILLING_TYPE.HINGE_MILLING_INSET', 'PL', 'Otwór pod zawias frontu wpuszczanego'),
       ('MILLING_TYPE.HINGE_MILLING_INSET', 'EN', 'Inset-front hinge milling'),
       ('FRONT_MOUNTING_TYPE.OVERLAY', 'PL', 'Nakładany'),
       ('FRONT_MOUNTING_TYPE.OVERLAY', 'EN', 'Overlay'),
       ('FRONT_MOUNTING_TYPE.INSET', 'PL', 'Wpuszczany'),
       ('FRONT_MOUNTING_TYPE.INSET', 'EN', 'Inset'),
       ('UI.frontMountingType', 'PL', 'Osadzenie frontu'),
       ('UI.frontMountingType', 'EN', 'Front mounting'),
       ('UI.frontMountingOverlayHelp', 'PL', 'Front zakrywa przednie krawędzie boków i wieńców korpusu.'),
       ('UI.frontMountingOverlayHelp', 'EN', 'The front covers the leading edges of the carcass sides and rails.'),
       ('UI.frontMountingInsetHelp', 'PL', 'Front znajduje się między bokami i wieńcami; krawędzie korpusu są widoczne.'),
       ('UI.frontMountingInsetHelp', 'EN', 'The front sits between the sides and rails; carcass edges remain visible.'),
       ('ex.cabinet.front.mounting.legacy.conflict', 'PL',
        'Legacy typ INTERNAL nie może być łączony z osadzeniem nakładanym.'),
       ('ex.cabinet.front.mounting.legacy.conflict', 'EN',
        'Legacy INTERNAL type cannot be combined with overlay mounting.'),
       ('ex.cabinet.front.mounting.carcass.unsupported', 'PL',
        'Front wpuszczany jest obecnie dostępny tylko dla standardowego profilu korpusu.'),
       ('ex.cabinet.front.mounting.carcass.unsupported', 'EN',
        'Inset mounting is currently supported only for the standard carcass profile.'),
       ('ex.cabinet.front.mounting.segments.unsupported', 'PL',
        'Front wpuszczany nie jest jeszcze dostępny dla szafek segmentowych.'),
       ('ex.cabinet.front.mounting.segments.unsupported', 'EN',
        'Inset mounting is not yet supported for segmented cabinets.'),
       ('ex.cabinet.front.mounting.front.type.unsupported', 'PL',
        'Front wpuszczany obsługuje obecnie zwykłe drzwi jedno-/dwuskrzydłowe oraz szuflady.'),
       ('ex.cabinet.front.mounting.front.type.unsupported', 'EN',
        'Inset mounting currently supports one-door, two-door and drawer fronts.'),
       ('ex.cabinet.front.mounting.extended.unsupported', 'PL',
        'Front wpuszczany nie może być jednocześnie frontem przedłużonym.'),
       ('ex.cabinet.front.mounting.extended.unsupported', 'EN',
        'An inset front cannot also be an extended front.'),
       ('ex.cabinet.front.mounting.gap.too.small', 'PL',
        'Szczelina bok–front dla frontu wpuszczanego musi mieć co najmniej 2 mm.'),
       ('ex.cabinet.front.mounting.gap.too.small', 'EN',
        'The side-to-front gap for inset mounting must be at least 2 mm.'),
       ('ex.cabinet.front.mounting.thickness.unsupported', 'PL',
        'W tej iteracji front wpuszczany musi mieć grubość od 16 do 20 mm.'),
       ('ex.cabinet.front.mounting.thickness.unsupported', 'EN',
        'In this iteration an inset front must be between 16 and 20 mm thick.'),
       ('ex.cabinet.front.mounting.drawer.custom.unsupported', 'PL',
        'Niestandardowe wysokości frontów szuflad nie są jeszcze obsługiwane dla frontu wpuszczanego.'),
       ('ex.cabinet.front.mounting.drawer.custom.unsupported', 'EN',
        'Custom drawer-front heights are not yet supported for inset mounting.'),
       ('ex.cabinet.front.dimension.not.positive', 'PL',
        'Po odjęciu szczelin i okleiny wymiar frontu wpuszczanego musi być dodatni.'),
       ('ex.cabinet.front.dimension.not.positive', 'EN',
        'The inset-front dimension must remain positive after gaps and veneer correction.')
ON CONFLICT (translation_key, lang) DO NOTHING;

SELECT setval('price_entry_id_seq', (SELECT MAX(id) FROM price_entry));
SELECT setval('component_variant_id_seq', (SELECT MAX(id) FROM component_variant));
SELECT setval('job_variant_id_seq', (SELECT MAX(id) FROM job_variant));
