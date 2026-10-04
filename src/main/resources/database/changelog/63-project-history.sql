--liquibase formatted sql
--changeset furniture:63

-- ============================================
-- Faza 19 (plan _docs/plan-faza-19.md), Etap 1: historia projektu — oś czasu zdarzeń i wersje (migawki).
-- Zdarzenie: zapis, zmiana statusu, wyceny, wygenerowanie oferty, utworzenie (także klonu) z podsumowaniem w JSON.
-- Wersja: migawka utrwalonego stanu projektu w JSON, jedna na numer wersji; tworzona przy utworzeniu i każdym zapisie.
-- ============================================

CREATE TABLE kitchen_project_event
(
    id              BIGSERIAL PRIMARY KEY,
    project_id      BIGINT      NOT NULL REFERENCES kitchen_project (id) ON DELETE CASCADE,
    actor_id        BIGINT REFERENCES app_user (id),
    event_type      VARCHAR(40) NOT NULL,
    project_version INTEGER     NOT NULL,
    summary_json    TEXT,
    created_at      TIMESTAMP   NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP   NOT NULL DEFAULT now()
);

CREATE INDEX idx_project_event_project ON kitchen_project_event (project_id, created_at);

CREATE TABLE kitchen_project_snapshot
(
    id              BIGSERIAL PRIMARY KEY,
    project_id      BIGINT    NOT NULL REFERENCES kitchen_project (id) ON DELETE CASCADE,
    project_version INTEGER   NOT NULL,
    snapshot_json   TEXT      NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT uk_project_snapshot_version UNIQUE (project_id, project_version)
);

INSERT INTO translation (translation_key, lang, value)
VALUES ('PROJECT_EVENT.CREATED', 'PL', 'Utworzenie projektu'),
       ('PROJECT_EVENT.CREATED', 'EN', 'Project created'),
       ('PROJECT_EVENT.SAVED', 'PL', 'Zapis projektu'),
       ('PROJECT_EVENT.SAVED', 'EN', 'Project saved'),
       ('PROJECT_EVENT.RESTORED', 'PL', 'Przywrócenie wersji'),
       ('PROJECT_EVENT.RESTORED', 'EN', 'Version restored'),
       ('PROJECT_EVENT.STATUS_CHANGED', 'PL', 'Zmiana statusu'),
       ('PROJECT_EVENT.STATUS_CHANGED', 'EN', 'Status changed'),
       ('PROJECT_EVENT.PRICING_CHANGED', 'PL', 'Zmiana wyceny'),
       ('PROJECT_EVENT.PRICING_CHANGED', 'EN', 'Pricing changed'),
       ('PROJECT_EVENT.OFFER_GENERATED', 'PL', 'Wygenerowanie oferty'),
       ('PROJECT_EVENT.OFFER_GENERATED', 'EN', 'Offer generated'),
       ('PROJECT_FIELD.name', 'PL', 'nazwa'),
       ('PROJECT_FIELD.name', 'EN', 'name'),
       ('PROJECT_FIELD.description', 'PL', 'opis'),
       ('PROJECT_FIELD.description', 'EN', 'description'),
       ('PROJECT_FIELD.clientName', 'PL', 'klient'),
       ('PROJECT_FIELD.clientName', 'EN', 'client'),
       ('PROJECT_FIELD.clientPhone', 'PL', 'telefon klienta'),
       ('PROJECT_FIELD.clientPhone', 'EN', 'client phone'),
       ('PROJECT_FIELD.clientEmail', 'PL', 'e-mail klienta'),
       ('PROJECT_FIELD.clientEmail', 'EN', 'client e-mail'),
       ('PROJECT_FIELD.plinthHeightMm', 'PL', 'wysokość cokołu'),
       ('PROJECT_FIELD.plinthHeightMm', 'EN', 'plinth height'),
       ('PROJECT_FIELD.countertopThicknessMm', 'PL', 'grubość blatu'),
       ('PROJECT_FIELD.countertopThicknessMm', 'EN', 'countertop thickness'),
       ('PROJECT_FIELD.upperFillerHeightMm', 'PL', 'blenda górna'),
       ('PROJECT_FIELD.upperFillerHeightMm', 'EN', 'upper filler'),
       ('PROJECT_FIELD.roomWidthMm', 'PL', 'szerokość pomieszczenia'),
       ('PROJECT_FIELD.roomWidthMm', 'EN', 'room width'),
       ('PROJECT_FIELD.roomDepthMm', 'PL', 'głębokość pomieszczenia'),
       ('PROJECT_FIELD.roomDepthMm', 'EN', 'room depth'),
       ('PROJECT_FIELD.grainDirections', 'PL', 'kierunek słoja'),
       ('PROJECT_FIELD.grainDirections', 'EN', 'grain direction'),
       ('PROJECT_FIELD.walls', 'PL', 'ściany'),
       ('PROJECT_FIELD.walls', 'EN', 'walls'),
       ('PROJECT_FIELD.cabinets', 'PL', 'szafki'),
       ('PROJECT_FIELD.cabinets', 'EN', 'cabinets'),
       ('PROJECT_FIELD.discountPct', 'PL', 'rabat'),
       ('PROJECT_FIELD.discountPct', 'EN', 'discount'),
       ('PROJECT_FIELD.manualPriceOverride', 'PL', 'cena ręczna'),
       ('PROJECT_FIELD.manualPriceOverride', 'EN', 'manual price'),
       ('PROJECT_FIELD.offerNotes', 'PL', 'notatki oferty'),
       ('PROJECT_FIELD.offerNotes', 'EN', 'offer notes'),
       ('ex.project.version.not.found', 'PL', 'Nie znaleziono wersji {{version}} tego projektu'),
       ('ex.project.version.not.found', 'EN', 'Version {{version}} of this project was not found'),
       ('ex.project.version.conflict', 'PL',
        'Projekt zapisano w międzyczasie w innym miejscu — wczytaj najnowszą wersję albo zapisz zmiany jako nowy projekt'),
       ('ex.project.version.conflict', 'EN',
        'The project was saved elsewhere in the meantime — load the latest version or save your changes as a new project')
ON CONFLICT (translation_key, lang) DO NOTHING;
