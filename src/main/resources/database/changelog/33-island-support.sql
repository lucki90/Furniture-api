--liquibase formatted sql
--changeset furniture:33

-- Faza 13.4: Kitchen Island — 2-sided cabinets + 4D enclosure + room clearance

-- Wymiary pomieszczenia (dla walidacji clearance wyspy) — na poziomie projektu
ALTER TABLE kitchen_project
    ADD COLUMN IF NOT EXISTS room_width_mm INTEGER NULL;
ALTER TABLE kitchen_project
    ADD COLUMN IF NOT EXISTS room_depth_mm INTEGER NULL;

-- Konfiguracja wyspy na poziomie ściany (używane tylko gdy wall_type='ISLAND')
ALTER TABLE kitchen_wall
    ADD COLUMN IF NOT EXISTS island_depth_mm INTEGER NULL;
ALTER TABLE kitchen_wall
    ADD COLUMN IF NOT EXISTS adjacent_to_wall VARCHAR (10) NULL;
ALTER TABLE kitchen_wall
    ADD COLUMN IF NOT EXISTS left_side_panel_enabled BOOLEAN DEFAULT FALSE NOT NULL;
ALTER TABLE kitchen_wall
    ADD COLUMN IF NOT EXISTS right_side_panel_enabled BOOLEAN DEFAULT FALSE NOT NULL;
ALTER TABLE kitchen_wall
    ADD COLUMN IF NOT EXISTS back_blenda_enabled BOOLEAN DEFAULT FALSE NOT NULL;

-- Strona szafki (FRONT|BACK) — dla szafek na ścianie typu ISLAND
ALTER TABLE kitchen_cabinet_placement
    ADD COLUMN IF NOT EXISTS cabinet_side VARCHAR (10) DEFAULT 'FRONT' NOT NULL;

-- Backfill: dla istniejących wierszy wyspowych ustaw domyślną głębokość 900mm (2-stronna bezpieczna)
UPDATE kitchen_wall
SET island_depth_mm = 900
WHERE wall_type = 'ISLAND'
  AND island_depth_mm IS NULL;
