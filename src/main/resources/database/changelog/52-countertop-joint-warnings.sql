--liquibase formatted sql
--changeset furniture:52

-- Ostrzeżenia połączeń blatów w narożniku (plan _docs/plan-laczenie-blatow.md, Etap 4).
INSERT INTO translation (translation_key, lang, value)
VALUES ('warning.countertop.joint.material.mismatch', 'PL',
        'Blaty łączone w narożniku ({{wallType1}} i {{wallType2}}) różnią się materiałem, grubością albo kolorem.'),
       ('warning.countertop.joint.material.mismatch', 'EN',
        'Countertops joined in the corner ({{wallType1}} and {{wallType2}}) differ in material, thickness or colour.'),
       ('warning.countertop.joint.depth.mismatch', 'PL',
        'Cięcie 45° łączy blaty o różnej głębokości: {{wallType1}} {{depthMm1}} mm i {{wallType2}} {{depthMm2}} mm — przekątna nie trafi w narożnik frontów.'),
       ('warning.countertop.joint.depth.mismatch', 'EN',
        'The 45 degree mitre joins countertops of different depths: {{wallType1}} {{depthMm1}} mm and {{wallType2}} {{depthMm2}} mm; the diagonal will not meet the corner of the fronts.')
ON CONFLICT (translation_key, lang) DO NOTHING;
