--liquibase formatted sql

--changeset lucki:27-material-defaults
ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS default_box_material VARCHAR (50) NOT NULL DEFAULT 'CHIPBOARD';
ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS default_box_board_thickness INT NOT NULL DEFAULT 18;
ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS default_box_color VARCHAR (100) NOT NULL DEFAULT 'WHITE';
ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS default_front_material VARCHAR (50) NOT NULL DEFAULT 'CHIPBOARD';
ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS default_front_board_thickness INT NOT NULL DEFAULT 18;
ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS default_front_color VARCHAR (100) NOT NULL DEFAULT 'WHITE';
ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS default_back_material VARCHAR (50) NOT NULL DEFAULT 'HDF';
ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS default_back_board_thickness INT NOT NULL DEFAULT 3;
ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS default_sheet_size_mode VARCHAR (20) NOT NULL DEFAULT 'FULL';
ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS default_varnished_front BOOLEAN NOT NULL DEFAULT FALSE;
