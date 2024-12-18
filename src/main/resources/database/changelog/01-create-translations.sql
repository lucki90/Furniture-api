--liquibase formatted sql
--changeset furniture:1

CREATE TABLE translations
(
    id       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    language_code VARCHAR(10) NOT NULL,
    key      VARCHAR(255) NOT NULL,
    value    TEXT NOT NULL,
    created  TIMESTAMP,
    updated  TIMESTAMP
);

CREATE UNIQUE INDEX idx_translations_key_lang
    ON translations (key, language_code);

COMMIT;
END;