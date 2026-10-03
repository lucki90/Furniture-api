--liquibase formatted sql
--changeset furniture:58

-- Słupek (plan _docs/plan-slupek.md, Etap 2): wnęki AGD sprawdzane światłem segmentu, szerokość słupka do 900 mm
-- z pojedynczymi drzwiami do 600 mm. Kod ex.segment.oven.height.too.small nie jest już zgłaszany (tłumaczenie zostaje
-- dla starszych komunikatów).
INSERT INTO translation (translation_key, lang, value)
VALUES ('ex.segment.appliance.niche.too.low', 'PL',
        'Segment {{segmentNumber}} ({{segmentType}} {{applianceType}}): wnęka ma {{openingHeight}} mm w świetle, a sprzęt wymaga co najmniej {{minHeight}} mm — zwiększ wysokość segmentu o różnicę'),
       ('ex.segment.appliance.niche.too.low', 'EN',
        'Segment {{segmentNumber}} ({{segmentType}} {{applianceType}}): the niche is {{openingHeight}} mm clear, the appliance needs at least {{minHeight}} mm — increase the segment height by the difference'),
       ('ex.segment.appliance.niche.too.narrow', 'PL',
        'Segment {{segmentNumber}} ({{segmentType}} {{applianceType}}): słupek ma {{openingWidth}} mm szerokości w świetle, a sprzęt wymaga co najmniej {{minWidth}} mm'),
       ('ex.segment.appliance.niche.too.narrow', 'EN',
        'Segment {{segmentNumber}} ({{segmentType}} {{applianceType}}): the tall cabinet is {{openingWidth}} mm wide inside, the appliance needs at least {{minWidth}} mm'),
       ('ex.segment.door.too.wide', 'PL',
        'Segment {{segmentNumber}}: pojedyncze drzwi w słupku o szerokości {{width}} mm są za szerokie (maks. {{maxWidth}} mm) — wybierz dwoje drzwi'),
       ('ex.segment.door.too.wide', 'EN',
        'Segment {{segmentNumber}}: a single door in a {{width}} mm tall cabinet is too wide (max {{maxWidth}} mm) — use two doors')
ON CONFLICT (translation_key, lang) DO NOTHING;
