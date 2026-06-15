--liquibase formatted sql
--changeset furniture:35
--validCheckSum: 9:3a8789513f50593afe32179e07417885

-- ==================== BASE_CARGO ====================
-- Mechanizmy cargo per marka, szerokosc nominalna i liczba polek/koszy.
-- Zakres explicit IDs zaczyna sie od 200, zeby nie kolidowac z wczesniejszymi
-- migracjami, ktore uzywaja nizszych zakresow oraz resetuja sekwencje.

-- PRICE ENTRY
INSERT INTO price_entry (id, unit, currency, current_price)
VALUES (200, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (201, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (202, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (203, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (204, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (205, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (206, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (207, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (208, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (209, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (210, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (211, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (212, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (213, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (214, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (215, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (216, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (217, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (218, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (219, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (220, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (221, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (222, 'GENERAL.UNIT_PIECE', 'PLN', 0.00),
       (223, 'GENERAL.UNIT_PIECE', 'PLN', 0.00);

-- COMPONENT CATEGORY
INSERT INTO component (id, code, category, translation_key)
VALUES (12, 'CARGO_MECHANISM', 'CARGO_MECHANISM', 'COMPONENT_CATEGORY.CARGO_MECHANISM');

-- COMPONENT VARIANT
INSERT INTO component_variant (id, component_id, model_code, additional_info, price_entry_id, translation_key)
VALUES (51, 12, 'BLUM_150_2', NULL, 200, 'CARGO_MECHANISM.BLUM_150_2'),
       (52, 12, 'BLUM_150_3', NULL, 201, 'CARGO_MECHANISM.BLUM_150_3'),
       (53, 12, 'BLUM_200_2', NULL, 202, 'CARGO_MECHANISM.BLUM_200_2'),
       (54, 12, 'BLUM_200_3', NULL, 203, 'CARGO_MECHANISM.BLUM_200_3'),
       (55, 12, 'BLUM_300_2', NULL, 204, 'CARGO_MECHANISM.BLUM_300_2'),
       (56, 12, 'BLUM_300_3', NULL, 205, 'CARGO_MECHANISM.BLUM_300_3'),
       (57, 12, 'BLUM_400_2', NULL, 206, 'CARGO_MECHANISM.BLUM_400_2'),
       (58, 12, 'BLUM_400_3', NULL, 207, 'CARGO_MECHANISM.BLUM_400_3'),
       (59, 12, 'BLUM_500_2', NULL, 208, 'CARGO_MECHANISM.BLUM_500_2'),
       (60, 12, 'BLUM_500_3', NULL, 209, 'CARGO_MECHANISM.BLUM_500_3'),
       (61, 12, 'BLUM_600_2', NULL, 210, 'CARGO_MECHANISM.BLUM_600_2'),
       (62, 12, 'BLUM_600_3', NULL, 211, 'CARGO_MECHANISM.BLUM_600_3'),
       (63, 12, 'GTV_150_2', NULL, 212, 'CARGO_MECHANISM.GTV_150_2'),
       (64, 12, 'GTV_150_3', NULL, 213, 'CARGO_MECHANISM.GTV_150_3'),
       (65, 12, 'GTV_200_2', NULL, 214, 'CARGO_MECHANISM.GTV_200_2'),
       (66, 12, 'GTV_200_3', NULL, 215, 'CARGO_MECHANISM.GTV_200_3'),
       (67, 12, 'GTV_300_2', NULL, 216, 'CARGO_MECHANISM.GTV_300_2'),
       (68, 12, 'GTV_300_3', NULL, 217, 'CARGO_MECHANISM.GTV_300_3'),
       (69, 12, 'GTV_400_2', NULL, 218, 'CARGO_MECHANISM.GTV_400_2'),
       (70, 12, 'GTV_400_3', NULL, 219, 'CARGO_MECHANISM.GTV_400_3'),
       (71, 12, 'GTV_500_2', NULL, 220, 'CARGO_MECHANISM.GTV_500_2'),
       (72, 12, 'GTV_500_3', NULL, 221, 'CARGO_MECHANISM.GTV_500_3'),
       (73, 12, 'GTV_600_2', NULL, 222, 'CARGO_MECHANISM.GTV_600_2'),
       (74, 12, 'GTV_600_3', NULL, 223, 'CARGO_MECHANISM.GTV_600_3');

-- TRANSLATIONS
INSERT INTO translation (translation_key, lang, value)
VALUES ('COMPONENT_CATEGORY.CARGO_MECHANISM', 'PL', 'Mechanizm cargo'),
       ('COMPONENT_CATEGORY.CARGO_MECHANISM', 'EN', 'Cargo mechanism'),
       ('CARGO_VARIANT.MECHANISM', 'PL', 'Mechanizm wyciagany'),
       ('CARGO_VARIANT.MECHANISM', 'EN', 'Pull-out mechanism'),
       ('CARGO_VARIANT.DRAWERS', 'PL', 'Szuflady'),
       ('CARGO_VARIANT.DRAWERS', 'EN', 'Drawers'),
       ('BOARD_NAME.CARGO_STRIP', 'PL', 'Listwa cargo'),
       ('BOARD_NAME.CARGO_STRIP', 'EN', 'Cargo strip'),
       ('CARGO_MECHANISM.BLUM_150_2', 'PL', 'Blum cargo 150 mm / 2 polki'),
       ('CARGO_MECHANISM.BLUM_150_2', 'EN', 'Blum cargo 150 mm / 2 shelves'),
       ('CARGO_MECHANISM.BLUM_150_3', 'PL', 'Blum cargo 150 mm / 3 polki'),
       ('CARGO_MECHANISM.BLUM_150_3', 'EN', 'Blum cargo 150 mm / 3 shelves'),
       ('CARGO_MECHANISM.BLUM_200_2', 'PL', 'Blum cargo 200 mm / 2 polki'),
       ('CARGO_MECHANISM.BLUM_200_2', 'EN', 'Blum cargo 200 mm / 2 shelves'),
       ('CARGO_MECHANISM.BLUM_200_3', 'PL', 'Blum cargo 200 mm / 3 polki'),
       ('CARGO_MECHANISM.BLUM_200_3', 'EN', 'Blum cargo 200 mm / 3 shelves'),
       ('CARGO_MECHANISM.BLUM_300_2', 'PL', 'Blum cargo 300 mm / 2 polki'),
       ('CARGO_MECHANISM.BLUM_300_2', 'EN', 'Blum cargo 300 mm / 2 shelves'),
       ('CARGO_MECHANISM.BLUM_300_3', 'PL', 'Blum cargo 300 mm / 3 polki'),
       ('CARGO_MECHANISM.BLUM_300_3', 'EN', 'Blum cargo 300 mm / 3 shelves'),
       ('CARGO_MECHANISM.BLUM_400_2', 'PL', 'Blum cargo 400 mm / 2 polki'),
       ('CARGO_MECHANISM.BLUM_400_2', 'EN', 'Blum cargo 400 mm / 2 shelves'),
       ('CARGO_MECHANISM.BLUM_400_3', 'PL', 'Blum cargo 400 mm / 3 polki'),
       ('CARGO_MECHANISM.BLUM_400_3', 'EN', 'Blum cargo 400 mm / 3 shelves'),
       ('CARGO_MECHANISM.BLUM_500_2', 'PL', 'Blum cargo 500 mm / 2 polki'),
       ('CARGO_MECHANISM.BLUM_500_2', 'EN', 'Blum cargo 500 mm / 2 shelves'),
       ('CARGO_MECHANISM.BLUM_500_3', 'PL', 'Blum cargo 500 mm / 3 polki'),
       ('CARGO_MECHANISM.BLUM_500_3', 'EN', 'Blum cargo 500 mm / 3 shelves'),
       ('CARGO_MECHANISM.BLUM_600_2', 'PL', 'Blum cargo 600 mm / 2 polki'),
       ('CARGO_MECHANISM.BLUM_600_2', 'EN', 'Blum cargo 600 mm / 2 shelves'),
       ('CARGO_MECHANISM.BLUM_600_3', 'PL', 'Blum cargo 600 mm / 3 polki'),
       ('CARGO_MECHANISM.BLUM_600_3', 'EN', 'Blum cargo 600 mm / 3 shelves'),
       ('CARGO_MECHANISM.GTV_150_2', 'PL', 'GTV cargo 150 mm / 2 polki'),
       ('CARGO_MECHANISM.GTV_150_2', 'EN', 'GTV cargo 150 mm / 2 shelves'),
       ('CARGO_MECHANISM.GTV_150_3', 'PL', 'GTV cargo 150 mm / 3 polki'),
       ('CARGO_MECHANISM.GTV_150_3', 'EN', 'GTV cargo 150 mm / 3 shelves'),
       ('CARGO_MECHANISM.GTV_200_2', 'PL', 'GTV cargo 200 mm / 2 polki'),
       ('CARGO_MECHANISM.GTV_200_2', 'EN', 'GTV cargo 200 mm / 2 shelves'),
       ('CARGO_MECHANISM.GTV_200_3', 'PL', 'GTV cargo 200 mm / 3 polki'),
       ('CARGO_MECHANISM.GTV_200_3', 'EN', 'GTV cargo 200 mm / 3 shelves'),
       ('CARGO_MECHANISM.GTV_300_2', 'PL', 'GTV cargo 300 mm / 2 polki'),
       ('CARGO_MECHANISM.GTV_300_2', 'EN', 'GTV cargo 300 mm / 2 shelves'),
       ('CARGO_MECHANISM.GTV_300_3', 'PL', 'GTV cargo 300 mm / 3 polki'),
       ('CARGO_MECHANISM.GTV_300_3', 'EN', 'GTV cargo 300 mm / 3 shelves'),
       ('CARGO_MECHANISM.GTV_400_2', 'PL', 'GTV cargo 400 mm / 2 polki'),
       ('CARGO_MECHANISM.GTV_400_2', 'EN', 'GTV cargo 400 mm / 2 shelves'),
       ('CARGO_MECHANISM.GTV_400_3', 'PL', 'GTV cargo 400 mm / 3 polki'),
       ('CARGO_MECHANISM.GTV_400_3', 'EN', 'GTV cargo 400 mm / 3 shelves'),
       ('CARGO_MECHANISM.GTV_500_2', 'PL', 'GTV cargo 500 mm / 2 polki'),
       ('CARGO_MECHANISM.GTV_500_2', 'EN', 'GTV cargo 500 mm / 2 shelves'),
       ('CARGO_MECHANISM.GTV_500_3', 'PL', 'GTV cargo 500 mm / 3 polki'),
       ('CARGO_MECHANISM.GTV_500_3', 'EN', 'GTV cargo 500 mm / 3 shelves'),
       ('CARGO_MECHANISM.GTV_600_2', 'PL', 'GTV cargo 600 mm / 2 polki'),
       ('CARGO_MECHANISM.GTV_600_2', 'EN', 'GTV cargo 600 mm / 2 shelves'),
       ('CARGO_MECHANISM.GTV_600_3', 'PL', 'GTV cargo 600 mm / 3 polki'),
       ('CARGO_MECHANISM.GTV_600_3', 'EN',
        'GTV cargo 600 mm / 3 shelves') ON CONFLICT (translation_key, lang) DO NOTHING;

-- SEQUENCE RESET
SELECT setval('price_entry_id_seq', (SELECT MAX(id) FROM price_entry));
SELECT setval('component_id_seq', (SELECT MAX(id) FROM component));
SELECT setval('component_variant_id_seq', (SELECT MAX(id) FROM component_variant));
