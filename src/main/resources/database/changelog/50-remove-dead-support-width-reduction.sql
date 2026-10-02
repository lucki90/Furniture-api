--liquibase formatted sql
--changeset furniture:50

ALTER TABLE user_settings
    DROP COLUMN IF EXISTS default_support_width_reduction_mm;

--rollback ALTER TABLE user_settings ADD COLUMN default_support_width_reduction_mm INTEGER NOT NULL DEFAULT 50;
