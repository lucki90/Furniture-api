-- Liquibase changeset: 24-client-company-fields
-- Adds client contact fields to kitchen_project and company info fields to user_settings.

-- ── kitchen_project: dane klienta ────────────────────────────────────────────
ALTER TABLE kitchen_project
    ADD COLUMN IF NOT EXISTS client_name  VARCHAR(255),
    ADD COLUMN IF NOT EXISTS client_phone VARCHAR(50),
    ADD COLUMN IF NOT EXISTS client_email VARCHAR(255);

-- ── user_settings: dane firmy ─────────────────────────────────────────────────
ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS company_name          VARCHAR(255),
    ADD COLUMN IF NOT EXISTS company_address       VARCHAR(500),
    ADD COLUMN IF NOT EXISTS company_phone         VARCHAR(50),
    ADD COLUMN IF NOT EXISTS company_email         VARCHAR(255),
    ADD COLUMN IF NOT EXISTS offer_validity_days   INTEGER NOT NULL DEFAULT 14;
