--liquibase formatted sql
--changeset furniture:36

-- ============================================
-- PANTRY_PASSAGE
-- Attached plinth assembly job + board name translations.
-- Explicit IDs continue after BASE_CARGO to avoid collisions.
-- ============================================

INSERT INTO price_entry (id, unit, currency, current_price)
VALUES (230, 'GENERAL.UNIT_PIECE', 'PLN', 0.00);

INSERT INTO job (id, code, category, translation_key)
VALUES (4, 'ASSEMBLY', 'ASSEMBLY', 'JOB_CATEGORY.ASSEMBLY');

INSERT INTO job_variant (id, job_id, variant_code, unit, material_id, thickness_threshold_mm, price_entry_id,
                         translation_key)
VALUES (6, 4, 'ATTACHED_PLINTH_TO_DOOR', 'GENERAL.UNIT_PIECE', NULL, NULL, 230,
        'ASSEMBLY_TYPE.ATTACHED_PLINTH_TO_DOOR');

INSERT INTO translation (translation_key, lang, value)
VALUES ('JOB_CATEGORY.ASSEMBLY', 'PL', 'Montaż'),
       ('JOB_CATEGORY.ASSEMBLY', 'EN', 'Assembly'),
       ('ASSEMBLY_TYPE.ATTACHED_PLINTH_TO_DOOR', 'PL', 'Przykręcenie cokołu do drzwi'),
       ('ASSEMBLY_TYPE.ATTACHED_PLINTH_TO_DOOR', 'EN', 'Attach plinth to door'),
       ('BOARD_NAME.PASSAGE_PLINTH_FACE', 'PL', 'Łącznik cokołu przejścia'),
       ('BOARD_NAME.PASSAGE_PLINTH_FACE', 'EN', 'Passage plinth connector'),
       ('BOARD_NAME.PASSAGE_PLINTH_RECESSED', 'PL', 'Cofnięty cokół przejścia'),
       ('BOARD_NAME.PASSAGE_PLINTH_RECESSED', 'EN',
        'Recessed passage plinth') ON CONFLICT (translation_key, lang) DO NOTHING;

SELECT setval('price_entry_id_seq', (SELECT MAX(id) FROM price_entry));
SELECT setval('job_id_seq', (SELECT MAX(id) FROM job));
SELECT setval('job_variant_id_seq', (SELECT MAX(id) FROM job_variant));
