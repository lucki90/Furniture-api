--liquibase formatted sql
--changeset furniture:64

-- ============================================
-- Faza 19 (plan _docs/plan-faza-19.md), Etap 5: presety szafek.
-- Preset = konfiguracja szafki z kontraktu projektu (ProjectCabinetRequest) bez pozycji i materiałów — materiały
-- pochodzą z projektu, do którego preset jest wstawiany. Własne presety użytkownika mają nazwę; wbudowane należą
-- do użytkownika systemowego (id = 1), mają klucz tłumaczenia i są tylko do odczytu.
-- ============================================

CREATE TABLE cabinet_preset
(
    id                   BIGSERIAL PRIMARY KEY,
    owner_id             BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    name                 VARCHAR(100),
    translation_key      VARCHAR(100),
    kitchen_cabinet_type VARCHAR(60)  NOT NULL,
    configuration_json   TEXT         NOT NULL,
    sort_order           INTEGER      NOT NULL DEFAULT 0,
    is_active            BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at           TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at           TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT ck_cabinet_preset_label CHECK (name IS NOT NULL OR translation_key IS NOT NULL)
);

CREATE INDEX idx_cabinet_preset_owner ON cabinet_preset (owner_id, sort_order);

-- Wbudowane presety: wymiary i wartości jak domyślne preparera typu na froncie, szerokość 600 mm.
-- Każda konfiguracja w jednej linii — test kontraktowy wbudowanych presetów liczy je z tego pliku.
INSERT INTO cabinet_preset (owner_id, translation_key, kitchen_cabinet_type, configuration_json, sort_order)
VALUES (1, 'CABINET_PRESET.BASE_WITH_DRAWERS_600', 'BASE_WITH_DRAWERS',
        '{"kitchenCabinetType":"BASE_WITH_DRAWERS","openingType":"HANDLE","width":600,"height":720,"depth":500,"shelfQuantity":0,"drawerLayoutType":"EQUAL","drawerRequest":{"drawerModel":"ANTARO_TANDEMBOX","drawerQuantity":3,"drawerBaseHdf":false},"frontMountingType":"OVERLAY"}',
        10),
       (1, 'CABINET_PRESET.BASE_ONE_DOOR_600', 'BASE_ONE_DOOR',
        '{"kitchenCabinetType":"BASE_ONE_DOOR","openingType":"HANDLE","width":600,"height":720,"depth":500,"shelfQuantity":1,"frontMountingType":"OVERLAY"}',
        20),
       (1, 'CABINET_PRESET.UPPER_ONE_DOOR_600', 'UPPER_ONE_DOOR',
        '{"kitchenCabinetType":"UPPER_ONE_DOOR","openingType":"HANDLE","width":600,"height":720,"depth":340,"shelfQuantity":1,"frontMountingType":"OVERLAY"}',
        30);

INSERT INTO translation (translation_key, lang, value)
VALUES ('CABINET_PRESET.BASE_WITH_DRAWERS_600', 'PL', 'Dolna 600 z 3 szufladami'),
       ('CABINET_PRESET.BASE_WITH_DRAWERS_600', 'EN', 'Base 600 with 3 drawers'),
       ('CABINET_PRESET.BASE_ONE_DOOR_600', 'PL', 'Dolna 600 z drzwiami'),
       ('CABINET_PRESET.BASE_ONE_DOOR_600', 'EN', 'Base 600 with a door'),
       ('CABINET_PRESET.UPPER_ONE_DOOR_600', 'PL', 'Wisząca 600 z drzwiami'),
       ('CABINET_PRESET.UPPER_ONE_DOOR_600', 'EN', 'Wall 600 with a door'),
       ('ex.cabinet.preset.not.found', 'PL', 'Nie znaleziono presetu szafki'),
       ('ex.cabinet.preset.not.found', 'EN', 'Cabinet preset not found'),
       ('ex.cabinet.preset.system.readonly', 'PL', 'Wbudowanego presetu nie można zmienić ani usunąć'),
       ('ex.cabinet.preset.system.readonly', 'EN', 'A built-in preset cannot be changed or deleted')
ON CONFLICT (translation_key, lang) DO UPDATE SET value = EXCLUDED.value;
