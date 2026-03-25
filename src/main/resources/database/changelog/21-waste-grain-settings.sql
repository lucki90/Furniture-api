--liquibase formatted sql
--changeset furniture:21

-- ============================================
-- USTAWIENIA KALKULACJI ODPADU I KIERUNKU SŁOI
-- ============================================

ALTER TABLE user_settings
    ADD COLUMN waste_chipboard_enabled  BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN waste_hdf_enabled        BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN waste_mdf_enabled        BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN grain_continuity_enabled BOOLEAN NOT NULL DEFAULT FALSE;
