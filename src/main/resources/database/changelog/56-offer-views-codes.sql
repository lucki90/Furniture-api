--liquibase formatted sql
--changeset furniture:56

-- Widoki poglądowe w ofercie PDF (plan _docs/plan-widoki-oferty.md, Faza 18.6): błędy walidacji obrazów
-- przysyłanych z edytora razem z opcjami oferty.
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.offer.views.too.many', 'PL',
        'Oferta może zawierać najwyżej {{max}} widoków poglądowych (przesłano {{actual}}).'),
       ('ex.offer.views.too.many', 'EN',
        'The offer can contain at most {{max}} project views ({{actual}} were sent).'),
       ('ex.offer.view.invalid', 'PL',
        'Widok poglądowy nr {{index}} nie ma podpisu albo nie jest poprawnym obrazem PNG.'),
       ('ex.offer.view.invalid', 'EN',
        'Project view no. {{index}} has no caption or is not a valid PNG image.')
ON CONFLICT (translation_key, lang) DO NOTHING;
