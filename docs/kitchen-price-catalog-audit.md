# Kitchen Price Catalog Audit

Data audytu: 2026-04-11

## Zakres

Audyt obejmuje named entries wymagane przez moduł `kitchen` po wprowadzeniu kontraktu `price-or-zero`.

## Wynik

- Backend kalkulacyjny `kitchen` jest gotowy na brak ceny i zwraca `0 + metadata`.
- Aby ograniczyć liczbę takich przypadków na świeżej bazie, dodano seed wpisów katalogowych w migracji:
  `src/main/resources/database/changelog/29-kitchen-price-catalog-seed.sql`
- Dodano też test regresyjny:
  `KitchenPriceCatalogSeedCompletenessTest`

## Wymagane grupy kluczy

- `countertop.material.*.m2`
- `countertop.cutting.*.m`
- `countertop.edging.m`
- `plinth.material.*.m`
- `plinth.cutting.*.per_cut`
- `enclosure.board.m2`
- `enclosure.cutting.m`
- `filler.cutting.m`
- `filler.veneer.m`
- `upper.filler.board.m2`
- `upper.filler.cutting.m`

## Uwagi

- Wartości seedujące w migracji są wartościami startowymi dla developmentu/demo i mogą zostać nadpisane przez panel admina.
- Test kompletności sprawdza obecność wszystkich wymaganych named entries w changelogach Liquibase, żeby kolejne rozszerzenia `kitchen` nie zostawiały ukrytych braków katalogowych.
