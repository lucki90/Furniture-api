--liquibase formatted sql
--changeset furniture:43

-- Aktualny snapshot oferty PDF powiązany z projektem kuchni.
-- Trzymamy dokument w osobnej tabeli, żeby zwykłe listowanie projektów nie pobierało bajtów PDF-a.
CREATE TABLE kitchen_project_offer_pdf
(
    id              BIGSERIAL PRIMARY KEY,
    project_id      BIGINT       NOT NULL REFERENCES kitchen_project (id) ON DELETE CASCADE,
    filename        VARCHAR(255) NOT NULL,
    content_type    VARCHAR(100) NOT NULL DEFAULT 'application/pdf',
    file_size_bytes BIGINT       NOT NULL,
    pdf_bytes       BYTEA        NOT NULL,
    generated_at    TIMESTAMP    NOT NULL DEFAULT now(),
    created_at      TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT uk_project_offer_pdf_project UNIQUE (project_id)
);

CREATE INDEX idx_project_offer_pdf_project ON kitchen_project_offer_pdf (project_id);
CREATE INDEX idx_project_offer_pdf_generated_at ON kitchen_project_offer_pdf (generated_at);

INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.project.offer.pdf.not.found', 'PL', 'Dla tego projektu nie zapisano jeszcze oferty PDF'),
       ('ex.project.offer.pdf.not.found', 'EN', 'No offer PDF has been saved for this project');
