--liquibase formatted sql
--changeset furniture:1

-- ============================================
-- TABELA TŁUMACZEŃ Z OBSŁUGĄ WIELU JĘZYKÓW
-- ============================================

CREATE TABLE translation
(
    id              BIGSERIAL PRIMARY KEY,
    translation_key VARCHAR(255) NOT NULL,              -- klucz tłumaczenia np. MATERIAL.CHIPBOARD
    lang            VARCHAR(10)  NOT NULL DEFAULT 'PL', -- kod języka (PL, EN)
    value           TEXT         NOT NULL,              -- wartość tłumaczenia
    created_at      TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT uq_translation_key_lang UNIQUE (translation_key, lang)
);

CREATE INDEX idx_translation_key ON translation (translation_key);
CREATE INDEX idx_translation_lang ON translation (lang);

COMMIT;
