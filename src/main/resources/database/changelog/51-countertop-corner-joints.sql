--liquibase formatted sql
--changeset furniture:51

-- ============================================
-- CENY POŁĄCZEŃ BLATÓW
-- Złącze narożne według typu (łyżwa, cięcie 45°), listwy aluminiowe (narożna i prosta) i śruby blatowe.
-- Połączenie listwą narożną nie ma osobnej pozycji pracy — kosztuje listwa i śruby.
-- Wartości startowe dla developmentu/demo, do potwierdzenia i zmiany w cenniku.
-- Plan: _docs/plan-laczenie-blatow.md (Etap 2).
-- ============================================

INSERT INTO price_entry (name, description, unit, currency, current_price)
SELECT entry.name, entry.description, entry.unit, entry.currency, entry.current_price
FROM (VALUES ('countertop.joint.lyzwa.per_joint', 'Kitchen countertop corner joint: lyzwa milling per joint',
              'GENERAL.UNIT_PIECE', 'PLN', 150.00),
             ('countertop.joint.miter_45.per_joint', 'Kitchen countertop corner joint: 45 degree mitre cut per joint',
              'GENERAL.UNIT_PIECE', 'PLN', 80.00),
             ('countertop.strip.corner.pcs', 'Kitchen countertop aluminium corner joint strip per piece',
              'GENERAL.UNIT_PIECE', 'PLN', 25.00),
             ('countertop.strip.straight.pcs', 'Kitchen countertop aluminium straight joint strip per piece',
              'GENERAL.UNIT_PIECE', 'PLN', 20.00),
             ('countertop.join_bolt.pcs', 'Kitchen countertop join bolt per piece',
              'GENERAL.UNIT_PIECE', 'PLN', 3.00))
         AS entry(name, description, unit, currency, current_price)
WHERE NOT EXISTS (SELECT 1 FROM price_entry existing WHERE existing.name = entry.name);
