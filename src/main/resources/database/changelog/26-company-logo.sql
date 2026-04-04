--liquibase formatted sql
--changeset furniture:26

-- ============================================
-- LOGO FIRMY NA OFERCIE PDF (Faza 9.2)
-- Dwie kolumny w user_settings:
--   company_logo          BYTEA  — surowe bajty obrazka (PNG/JPEG, max 500KB)
--   company_logo_content_type  VARCHAR(50) — np. "image/png" lub "image/jpeg"
-- ============================================

ALTER TABLE user_settings
    ADD COLUMN company_logo              BYTEA       DEFAULT NULL,
    ADD COLUMN company_logo_content_type VARCHAR(50) DEFAULT NULL;

COMMIT;
