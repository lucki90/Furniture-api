--liquibase formatted sql
--changeset furniture:29

-- ============================================
-- KITCHEN NAMED PRICE ENTRIES
-- Musi być po changeset 14 (dodaje kolumny name i description do price_entry).
-- Bazowe ceny startowe dla developmentu/demo.
-- Mogą być później nadpisane w panelu administracyjnym.
-- ============================================

INSERT INTO price_entry (name, description, unit, currency, current_price)
VALUES ('countertop.material.laminate.m2', 'Kitchen countertop laminate material price per m2', 'm2', 'PLN', 180.00),
       ('countertop.material.solid_wood.m2', 'Kitchen countertop solid wood material price per m2', 'm2', 'PLN',
        420.00),
       ('countertop.material.stone.m2', 'Kitchen countertop stone material price per m2', 'm2', 'PLN', 950.00),
       ('countertop.material.quartz_composite.m2', 'Kitchen countertop quartz composite material price per m2', 'm2',
        'PLN', 780.00),
       ('countertop.material.compact.m2', 'Kitchen countertop compact board material price per m2', 'm2', 'PLN',
        520.00),
       ('countertop.cutting.laminate.m', 'Kitchen countertop laminate cutting price per meter', 'm', 'PLN', 4.00),
       ('countertop.cutting.solid_wood.m', 'Kitchen countertop solid wood cutting price per meter', 'm', 'PLN', 7.00),
       ('countertop.cutting.stone.m', 'Kitchen countertop stone cutting price per meter', 'm', 'PLN', 25.00),
       ('countertop.cutting.quartz_composite.m', 'Kitchen countertop quartz composite cutting price per meter', 'm',
        'PLN', 22.00),
       ('countertop.cutting.compact.m', 'Kitchen countertop compact board cutting price per meter', 'm', 'PLN', 16.00),
       ('countertop.edging.m', 'Kitchen countertop edging price per meter', 'm', 'PLN', 8.00),
       ('plinth.material.pvc.m', 'Kitchen plinth PVC material price per meter', 'm', 'PLN', 18.00),
       ('plinth.material.mdf_laminated.m', 'Kitchen plinth laminated MDF material price per meter', 'm', 'PLN', 28.00),
       ('plinth.material.aluminum.m', 'Kitchen plinth aluminum material price per meter', 'm', 'PLN', 45.00),
       ('plinth.material.chipboard.m', 'Kitchen plinth chipboard material price per meter', 'm', 'PLN', 16.00),
       ('plinth.cutting.mdf_laminated.per_cut', 'Kitchen plinth laminated MDF cutting price per cut',
        'GENERAL.UNIT_PIECE', 'PLN', 2.00),
       ('plinth.cutting.chipboard.per_cut', 'Kitchen plinth chipboard cutting price per cut', 'GENERAL.UNIT_PIECE',
        'PLN', 2.00),
       ('enclosure.board.m2', 'Kitchen enclosure board material price per m2', 'm2', 'PLN', 80.00),
       ('enclosure.cutting.m', 'Kitchen enclosure cutting price per meter', 'm', 'PLN', 4.00),
       ('filler.cutting.m', 'Kitchen filler cutting price per meter', 'm', 'PLN', 4.00),
       ('filler.veneer.m', 'Kitchen filler veneer price per meter', 'm', 'PLN', 3.50),
       ('upper.filler.board.m2', 'Kitchen upper filler board material price per m2', 'm2', 'PLN', 80.00),
       ('upper.filler.cutting.m', 'Kitchen upper filler cutting price per meter', 'm', 'PLN', 4.00);
