--liquibase formatted sql
--changeset furniture:45

-- Aktualizacja historycznego seeda bez nadpisywania świadomie skonfigurowanych wartości.
UPDATE sheet_config
SET value_decimal = 1.0,
    description = 'Mnożnik kalibracyjny narzutu hurtowni dla długości cięcia'
WHERE config_key = 'CUTTING_LENGTH_FACTOR'
  AND value_decimal = 0.55;
