--liquibase formatted sql
--changeset furniture:59

-- Słupek (plan _docs/plan-slupek.md, Etap 3): zmywarka w zabudowie w segmencie słupka — wnęka 815–875 mm w świetle,
-- szerokość 450–460 / 600–610 mm; front zmywarki mocowany do drzwi sprzętu (bez zawiasów).
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.segment.appliance.niche.too.high', 'PL',
        'Segment {{segmentNumber}} ({{segmentType}} {{applianceType}}): wnęka ma {{openingHeight}} mm w świetle, a sprzęt mieści się w najwyżej {{maxHeight}} mm — zmniejsz wysokość segmentu o różnicę'),
       ('ex.segment.appliance.niche.too.high', 'EN',
        'Segment {{segmentNumber}} ({{segmentType}} {{applianceType}}): the niche is {{openingHeight}} mm clear, the appliance fits at most {{maxHeight}} mm — reduce the segment height by the difference'),
       ('ex.segment.appliance.niche.too.wide', 'PL',
        'Segment {{segmentNumber}} ({{segmentType}} {{applianceType}}): słupek ma {{openingWidth}} mm szerokości w świetle, a wnęka sprzętu może mieć najwyżej {{maxWidth}} mm'),
       ('ex.segment.appliance.niche.too.wide', 'EN',
        'Segment {{segmentNumber}} ({{segmentType}} {{applianceType}}): the tall cabinet is {{openingWidth}} mm wide inside, the appliance niche can be at most {{maxWidth}} mm'),
       ('BOARD_NAME.DISHWASHER_FRONT', 'PL', 'Front zmywarki'),
       ('BOARD_NAME.DISHWASHER_FRONT', 'EN', 'Dishwasher front')
ON CONFLICT (translation_key, lang) DO NOTHING;
