--liquibase formatted sql
--changeset furniture:41

-- ============================================
-- MATERIAL PRESETS
-- ============================================

INSERT INTO price_entry (id, name, description, unit, currency, current_price)
VALUES (327, 'board.mdf.18.white.varnished', 'MDF 18mm WHITE varnished board', 'm2', 'PLN', 120.00),
       (328, 'board.mdf.18.black.varnished', 'MDF 18mm BLACK varnished board', 'm2', 'PLN', 125.00),
       (329, 'board.mdf.18.red.varnished', 'MDF 18mm RED varnished board', 'm2', 'PLN', 122.00)
ON CONFLICT (id) DO NOTHING;

INSERT INTO board_variant (material_id, thickness_mm, color_code, color_name, color_hex, is_varnished,
                           price_entry_id, translation_key, created_by)
SELECT m.id, v.thickness_mm, v.color_code, v.color_name, v.color_hex, true, v.price_entry_id, v.translation_key, 1
FROM material m
JOIN (VALUES
          (18, 'WHITE', 'Biały', '#F5F5F0', 327, 'BOARD_VARIANT.MDF_18_WHITE_VARNISHED'),
          (18, 'BLACK', 'Czarny', '#2C2C2C', 328, 'BOARD_VARIANT.MDF_18_BLACK_VARNISHED'),
          (18, 'RED', 'Czerwony', '#C0392B', 329, 'BOARD_VARIANT.MDF_18_RED_VARNISHED')
     ) AS v(thickness_mm, color_code, color_name, color_hex, price_entry_id, translation_key)
     ON m.code = 'MDF'
ON CONFLICT ON CONSTRAINT uq_board_variant DO NOTHING;

CREATE TABLE material_preset
(
    id                          BIGSERIAL PRIMARY KEY,
    code                        VARCHAR(100) NOT NULL UNIQUE,
    translation_key             VARCHAR(255) NOT NULL,
    description_translation_key VARCHAR(255),
    box_board_variant_id        BIGINT       NOT NULL REFERENCES board_variant (id),
    front_board_variant_id      BIGINT       NOT NULL REFERENCES board_variant (id),
    back_board_variant_id       BIGINT       NOT NULL REFERENCES board_variant (id),
    box_veneer_color_code       VARCHAR(100),
    front_veneer_color_code     VARCHAR(100),
    varnished_front             BOOLEAN      NOT NULL DEFAULT FALSE,
    is_default                  BOOLEAN      NOT NULL DEFAULT FALSE,
    is_active                   BOOLEAN      NOT NULL DEFAULT TRUE,
    sort_order                  INTEGER      NOT NULL DEFAULT 0,
    created_at                  TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at                  TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_material_preset_active ON material_preset (is_active, sort_order);

INSERT INTO material_preset (code, translation_key, description_translation_key,
                             box_board_variant_id, front_board_variant_id, back_board_variant_id,
                             box_veneer_color_code, front_veneer_color_code,
                             varnished_front, is_default, sort_order)
SELECT 'WHITE_STANDARD',
       'MATERIAL_PRESET.WHITE_STANDARD',
       'MATERIAL_PRESET.WHITE_STANDARD.DESCRIPTION',
       box.id,
       front.id,
       back.id,
       'WHITE',
       'WHITE',
       false,
       true,
       10
FROM board_variant box
JOIN material box_mat ON box.material_id = box_mat.id
JOIN board_variant front ON true
JOIN material front_mat ON front.material_id = front_mat.id
JOIN board_variant back ON true
JOIN material back_mat ON back.material_id = back_mat.id
WHERE box_mat.code = 'CHIPBOARD'
  AND box.thickness_mm = 18
  AND box.color_code = 'WHITE'
  AND box.is_varnished = false
  AND box.created_by = 1
  AND front_mat.code = 'CHIPBOARD'
  AND front.thickness_mm = 18
  AND front.color_code = 'WHITE'
  AND front.is_varnished = false
  AND front.created_by = 1
  AND back_mat.code = 'HDF'
  AND back.thickness_mm = 3
  AND back.color_code = 'NATURAL'
  AND back.is_varnished = false
  AND back.created_by = 1
ON CONFLICT (code) DO NOTHING;

INSERT INTO material_preset (code, translation_key, description_translation_key,
                             box_board_variant_id, front_board_variant_id, back_board_variant_id,
                             box_veneer_color_code, front_veneer_color_code,
                             varnished_front, is_default, sort_order)
SELECT 'BLACK_CONTRAST',
       'MATERIAL_PRESET.BLACK_CONTRAST',
       'MATERIAL_PRESET.BLACK_CONTRAST.DESCRIPTION',
       box.id,
       front.id,
       back.id,
       'WHITE',
       'BLACK',
       false,
       false,
       20
FROM board_variant box
JOIN material box_mat ON box.material_id = box_mat.id
JOIN board_variant front ON true
JOIN material front_mat ON front.material_id = front_mat.id
JOIN board_variant back ON true
JOIN material back_mat ON back.material_id = back_mat.id
WHERE box_mat.code = 'CHIPBOARD'
  AND box.thickness_mm = 18
  AND box.color_code = 'WHITE'
  AND box.is_varnished = false
  AND box.created_by = 1
  AND front_mat.code = 'CHIPBOARD'
  AND front.thickness_mm = 18
  AND front.color_code = 'BLACK'
  AND front.is_varnished = false
  AND front.created_by = 1
  AND back_mat.code = 'HDF'
  AND back.thickness_mm = 3
  AND back.color_code = 'NATURAL'
  AND back.is_varnished = false
  AND back.created_by = 1
ON CONFLICT (code) DO NOTHING;

INSERT INTO material_preset (code, translation_key, description_translation_key,
                             box_board_variant_id, front_board_variant_id, back_board_variant_id,
                             box_veneer_color_code, front_veneer_color_code,
                             varnished_front, is_default, sort_order)
SELECT 'WHITE_LACQUER_PREMIUM',
       'MATERIAL_PRESET.WHITE_LACQUER_PREMIUM',
       'MATERIAL_PRESET.WHITE_LACQUER_PREMIUM.DESCRIPTION',
       box.id,
       front.id,
       back.id,
       'WHITE',
       NULL,
       true,
       false,
       30
FROM board_variant box
JOIN material box_mat ON box.material_id = box_mat.id
JOIN board_variant front ON true
JOIN material front_mat ON front.material_id = front_mat.id
JOIN board_variant back ON true
JOIN material back_mat ON back.material_id = back_mat.id
WHERE box_mat.code = 'CHIPBOARD'
  AND box.thickness_mm = 18
  AND box.color_code = 'WHITE'
  AND box.is_varnished = false
  AND box.created_by = 1
  AND front_mat.code = 'MDF'
  AND front.thickness_mm = 18
  AND front.color_code = 'WHITE'
  AND front.is_varnished = true
  AND front.created_by = 1
  AND back_mat.code = 'HDF'
  AND back.thickness_mm = 3
  AND back.color_code = 'NATURAL'
  AND back.is_varnished = false
  AND back.created_by = 1
ON CONFLICT (code) DO NOTHING;

ALTER TABLE user_settings
    ADD COLUMN default_material_preset_code VARCHAR(100) REFERENCES material_preset (code);

UPDATE user_settings
SET default_material_preset_code = 'WHITE_STANDARD'
WHERE default_material_preset_code IS NULL;

INSERT INTO translation (translation_key, lang, value)
VALUES ('MATERIAL_PRESET.WHITE_STANDARD', 'PL', 'Biały standard'),
       ('MATERIAL_PRESET.WHITE_STANDARD', 'EN', 'White standard'),
       ('MATERIAL_PRESET.WHITE_STANDARD.DESCRIPTION', 'PL', 'Korpus i front z płyty wiórowej 18 mm, biały.'),
       ('MATERIAL_PRESET.WHITE_STANDARD.DESCRIPTION', 'EN', 'White 18 mm chipboard box and front.'),
       ('MATERIAL_PRESET.BLACK_CONTRAST', 'PL', 'Biały korpus, czarny front'),
       ('MATERIAL_PRESET.BLACK_CONTRAST', 'EN', 'White box, black front'),
       ('MATERIAL_PRESET.BLACK_CONTRAST.DESCRIPTION', 'PL', 'Biały korpus z płyty wiórowej i czarny front 18 mm.'),
       ('MATERIAL_PRESET.BLACK_CONTRAST.DESCRIPTION', 'EN', 'White chipboard box with black 18 mm front.'),
       ('MATERIAL_PRESET.WHITE_LACQUER_PREMIUM', 'PL', 'Lakier biały premium'),
       ('MATERIAL_PRESET.WHITE_LACQUER_PREMIUM', 'EN', 'White lacquer premium'),
       ('MATERIAL_PRESET.WHITE_LACQUER_PREMIUM.DESCRIPTION', 'PL', 'Biały korpus z płyty wiórowej i lakierowany front MDF.'),
       ('MATERIAL_PRESET.WHITE_LACQUER_PREMIUM.DESCRIPTION', 'EN', 'White chipboard box with varnished MDF front.')
ON CONFLICT (translation_key, lang) DO NOTHING;

SELECT setval('price_entry_id_seq', (SELECT MAX(id) FROM price_entry));
SELECT setval('board_variant_id_seq', (SELECT MAX(id) FROM board_variant));
SELECT setval('material_preset_id_seq', (SELECT MAX(id) FROM material_preset));
