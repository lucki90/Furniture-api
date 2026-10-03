--liquibase formatted sql
--changeset furniture:61

-- Słupek (plan _docs/plan-slupek.md, Etap 6): komunikaty wnęk AGD bez surowych kodów typu segmentu i sprzętu
-- (np. „OVEN STANDARD”). Argumenty segmentType i applianceType zostają w kontrakcie błędu.
UPDATE translation
SET value = 'Segment {{segmentNumber}}: wnęka sprzętu ma {{openingHeight}} mm w świetle, a sprzęt wymaga co najmniej {{minHeight}} mm — zwiększ wysokość segmentu o różnicę'
WHERE translation_key = 'ex.segment.appliance.niche.too.low' AND lang = 'PL';
UPDATE translation
SET value = 'Segment {{segmentNumber}}: the appliance niche is {{openingHeight}} mm clear, the appliance needs at least {{minHeight}} mm — increase the segment height by the difference'
WHERE translation_key = 'ex.segment.appliance.niche.too.low' AND lang = 'EN';
UPDATE translation
SET value = 'Segment {{segmentNumber}}: wnęka sprzętu ma {{openingHeight}} mm w świetle, a sprzęt mieści się w najwyżej {{maxHeight}} mm — zmniejsz wysokość segmentu o różnicę'
WHERE translation_key = 'ex.segment.appliance.niche.too.high' AND lang = 'PL';
UPDATE translation
SET value = 'Segment {{segmentNumber}}: the appliance niche is {{openingHeight}} mm clear, the appliance fits at most {{maxHeight}} mm — reduce the segment height by the difference'
WHERE translation_key = 'ex.segment.appliance.niche.too.high' AND lang = 'EN';
UPDATE translation
SET value = 'Segment {{segmentNumber}}: słupek ma {{openingWidth}} mm szerokości w świetle, a sprzęt wymaga co najmniej {{minWidth}} mm'
WHERE translation_key = 'ex.segment.appliance.niche.too.narrow' AND lang = 'PL';
UPDATE translation
SET value = 'Segment {{segmentNumber}}: the tall cabinet is {{openingWidth}} mm wide inside, the appliance needs at least {{minWidth}} mm'
WHERE translation_key = 'ex.segment.appliance.niche.too.narrow' AND lang = 'EN';
UPDATE translation
SET value = 'Segment {{segmentNumber}}: słupek ma {{openingWidth}} mm szerokości w świetle, a wnęka sprzętu może mieć najwyżej {{maxWidth}} mm'
WHERE translation_key = 'ex.segment.appliance.niche.too.wide' AND lang = 'PL';
UPDATE translation
SET value = 'Segment {{segmentNumber}}: the tall cabinet is {{openingWidth}} mm wide inside, the appliance niche can be at most {{maxWidth}} mm'
WHERE translation_key = 'ex.segment.appliance.niche.too.wide' AND lang = 'EN';
