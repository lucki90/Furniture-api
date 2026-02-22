--liquibase formatted sql
--changeset furniture:14

-- ============================================
-- DODANIE KOLUMN NAME I DESCRIPTION DO PRICE_ENTRY
-- ============================================

ALTER TABLE price_entry
    ADD COLUMN name VARCHAR(255);
ALTER TABLE price_entry
    ADD COLUMN description TEXT;

-- Indeks dla wyszukiwania po nazwie
CREATE INDEX idx_price_entry_name ON price_entry (name);

COMMIT;
