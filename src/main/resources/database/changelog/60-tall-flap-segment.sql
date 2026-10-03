--liquibase formatted sql
--changeset furniture:60

-- Słupek (plan _docs/plan-slupek.md, Etap 4a): klapa do góry w najwyższym segmencie słupka z podnośnikiem dla
-- pojedynczej klapy (GTV, Aventos HK top, HK-S).
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.segment.lift.not.top', 'PL',
        'Segment {{segmentNumber}}: klapa do góry jest możliwa tylko w najwyższym segmencie słupka — otwierana w górę zahaczyłaby o front powyżej'),
       ('ex.segment.lift.not.top', 'EN',
        'Segment {{segmentNumber}}: a lift-up flap is possible only in the top segment of a tall cabinet — opening upwards it would hit the front above'),
       ('ex.segment.lift.mechanism.unsupported', 'PL',
        'Segment {{segmentNumber}}: podnośnik {{liftMechanismType}} (front składany) nie jest dostępny w segmencie słupka — wybierz podnośnik pojedynczej klapy'),
       ('ex.segment.lift.mechanism.unsupported', 'EN',
        'Segment {{segmentNumber}}: lift mechanism {{liftMechanismType}} (folding front) is not available in a tall cabinet segment — choose a single-flap mechanism')
ON CONFLICT (translation_key, lang) DO NOTHING;
