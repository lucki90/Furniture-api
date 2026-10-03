--liquibase formatted sql
--changeset furniture:62

-- ============================================
-- Słupek (plan _docs/plan-slupek.md, Etap 4b): klapa opadająca w segmencie drzwi.
-- Siłowniki odwrócone (hamujące) GTV to inna część niż podnośnik klapy do góry, więc mają własne modele, ceny
-- i macierz doboru (lift_type = 'GTV_DOWN'). Wartości startowe (decyzja użytkownika 2026-10-03): siły jak w macierzy
-- GTV i ceny jak GTV o tej samej sile — do poprawienia w cenniku i w macierzy bez zmiany kodu.
-- ============================================

SELECT setval('price_entry_id_seq', (SELECT MAX(id) FROM price_entry));
SELECT setval('component_variant_id_seq', (SELECT MAX(id) FROM component_variant));

INSERT INTO price_entry (name, description, unit, currency, current_price)
SELECT entry.name, entry.description, 'GENERAL.UNIT_PIECE', 'PLN', entry.current_price
FROM (VALUES ('lift.gtv_down.50n', 'GTV reverse gas strut 50N (drop-down flap)', 22.00),
             ('lift.gtv_down.60n', 'GTV reverse gas strut 60N (drop-down flap)', 24.00),
             ('lift.gtv_down.80n', 'GTV reverse gas strut 80N (drop-down flap)', 26.00),
             ('lift.gtv_down.100n', 'GTV reverse gas strut 100N (drop-down flap)', 28.00),
             ('lift.gtv_down.120n', 'GTV reverse gas strut 120N (drop-down flap)', 30.00),
             ('lift.gtv_down.150n', 'GTV reverse gas strut 150N (drop-down flap)', 32.00),
             ('lift.gtv_down.180n', 'GTV reverse gas strut 180N (drop-down flap)', 35.00))
         AS entry(name, description, current_price)
WHERE NOT EXISTS (SELECT 1 FROM price_entry existing WHERE existing.name = entry.name);

-- component_id = 2 -> LIFT
INSERT INTO component_variant (component_id, model_code, additional_info, price_entry_id, translation_key)
SELECT 2, variant.model_code, variant.force_label, price.id, 'LIFT_TYPE.' || variant.model_code
FROM (VALUES ('GTV_DOWN_50N', '50N', 'lift.gtv_down.50n'),
             ('GTV_DOWN_60N', '60N', 'lift.gtv_down.60n'),
             ('GTV_DOWN_80N', '80N', 'lift.gtv_down.80n'),
             ('GTV_DOWN_100N', '100N', 'lift.gtv_down.100n'),
             ('GTV_DOWN_120N', '120N', 'lift.gtv_down.120n'),
             ('GTV_DOWN_150N', '150N', 'lift.gtv_down.150n'),
             ('GTV_DOWN_180N', '180N', 'lift.gtv_down.180n'))
         AS variant(model_code, force_label, price_name)
         JOIN price_entry price ON price.name = variant.price_name
WHERE NOT EXISTS (SELECT 1 FROM component_variant existing WHERE existing.model_code = variant.model_code);

INSERT INTO gas_lift_matrix (lift_type, max_width_mm, max_height_mm, quantity, force_newtons, is_available)
SELECT 'GTV_DOWN', gtv.max_width_mm, gtv.max_height_mm, gtv.quantity, gtv.force_newtons, gtv.is_available
FROM gas_lift_matrix gtv
WHERE gtv.lift_type = 'GTV'
ON CONFLICT (lift_type, max_width_mm, max_height_mm) DO NOTHING;

INSERT INTO translation (translation_key, lang, value)
VALUES ('LIFT_TYPE.GTV_DOWN_50N', 'PL', 'Siłownik odwrócony GTV 50N (klapa opadająca)'),
       ('LIFT_TYPE.GTV_DOWN_50N', 'EN', 'GTV reverse gas strut 50N (drop-down flap)'),
       ('LIFT_TYPE.GTV_DOWN_60N', 'PL', 'Siłownik odwrócony GTV 60N (klapa opadająca)'),
       ('LIFT_TYPE.GTV_DOWN_60N', 'EN', 'GTV reverse gas strut 60N (drop-down flap)'),
       ('LIFT_TYPE.GTV_DOWN_80N', 'PL', 'Siłownik odwrócony GTV 80N (klapa opadająca)'),
       ('LIFT_TYPE.GTV_DOWN_80N', 'EN', 'GTV reverse gas strut 80N (drop-down flap)'),
       ('LIFT_TYPE.GTV_DOWN_100N', 'PL', 'Siłownik odwrócony GTV 100N (klapa opadająca)'),
       ('LIFT_TYPE.GTV_DOWN_100N', 'EN', 'GTV reverse gas strut 100N (drop-down flap)'),
       ('LIFT_TYPE.GTV_DOWN_120N', 'PL', 'Siłownik odwrócony GTV 120N (klapa opadająca)'),
       ('LIFT_TYPE.GTV_DOWN_120N', 'EN', 'GTV reverse gas strut 120N (drop-down flap)'),
       ('LIFT_TYPE.GTV_DOWN_150N', 'PL', 'Siłownik odwrócony GTV 150N (klapa opadająca)'),
       ('LIFT_TYPE.GTV_DOWN_150N', 'EN', 'GTV reverse gas strut 150N (drop-down flap)'),
       ('LIFT_TYPE.GTV_DOWN_180N', 'PL', 'Siłownik odwrócony GTV 180N (klapa opadająca)'),
       ('LIFT_TYPE.GTV_DOWN_180N', 'EN', 'GTV reverse gas strut 180N (drop-down flap)'),
       ('ex.front.type.downwards.segment.only', 'PL',
        'Klapa w dół jest dostępna tylko w segmencie drzwi słupka.'),
       ('ex.front.type.downwards.segment.only', 'EN',
        'A drop-down flap is available only in a tall cabinet door segment.')
ON CONFLICT (translation_key, lang) DO NOTHING;
