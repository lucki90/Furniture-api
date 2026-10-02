--liquibase formatted sql
--changeset furniture:53

-- Łączenie blatów (plan _docs/plan-laczenie-blatow.md, Etap 5) — parametry warsztatu, nie pojedynczego projektu.
-- IF NOT EXISTS: na bazach deweloperskich kolumny mogły powstać pod wcześniejszym numerem tego changesetu (52).
-- Wcięcie łyżwy: o ile blat męski (dochodzący) wchodzi w blat żeński (przechodzący) za jego front.
ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS countertop_lyzwa_recess_mm INTEGER NOT NULL DEFAULT 30;

-- Zapas na docięcie: doliczany do każdego końca formatki blatu w zestawieniu materiałów i wycenie (rysunek bez zmian).
ALTER TABLE user_settings
    ADD COLUMN IF NOT EXISTS countertop_cut_allowance_mm INTEGER NOT NULL DEFAULT 0;
