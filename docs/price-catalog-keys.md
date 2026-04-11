# Price Catalog Keys

## Cel

Ten dokument opisuje konwencję nazewnictwa wpisów katalogu cen dla modułu `kitchen`. Jest to referencja dla backendu, danych seedujących oraz przyszłych migracji katalogu cen.

## Zasada nazewnictwa

Format:

```text
<obszar>.<element>.<wariant>.<jednostka>
```

Założenia:

- nazwy są małymi literami,
- segmenty oddzielamy kropką,
- typ materiału bierze się z nazwy enuma w formacie `lowercase`,
- jednostka końcowa opisuje sposób naliczania ceny.

## Obecnie używane klucze

W module `kitchen` występują dwa mechanizmy lookupu cen:

- po nazwie wpisu katalogowego, dla elementów typu robocizna, cięcie lub materiał liczony globalnie,
- po typowanym `BoardPriceKey`, dla elementów opartych o konkretną płytę.

### Countertop

- `countertop.material.laminate.m2`
- `countertop.material.solid_wood.m2`
- `countertop.material.stone.m2`
- `countertop.material.quartz_composite.m2`
- `countertop.material.compact.m2`
- `countertop.cutting.laminate.m`
- `countertop.cutting.solid_wood.m`
- `countertop.cutting.stone.m`
- `countertop.cutting.quartz_composite.m`
- `countertop.cutting.compact.m`
- `countertop.edging.m`

### Plinth

- `plinth.material.pvc.m`
- `plinth.material.mdf_laminated.m`
- `plinth.material.aluminum.m`
- `plinth.material.chipboard.m`
- `plinth.cutting.mdf_laminated.per_cut`
- `plinth.cutting.chipboard.per_cut`

### Enclosure

- `enclosure.board.m2`
- `enclosure.cutting.m`

### Filler panel

- `filler.cutting.m`
- `filler.veneer.m`

### Upper filler

- `upper.filler.board.m2`
- `upper.filler.cutting.m`

## Klucze typowane `BoardPriceKey`

Elementy płytowe, które zależą od `materialCode`, `thicknessMm` i `colorCode`, powinny budować lookup przez wspólny helper z `KitchenPriceCatalogKeys`, a nie przez ręczne `new BoardPriceKey(...)`.

Aktualnie:

- `KitchenPriceCatalogKeys.fillerBoard(materialCode, thicknessMm, colorCode)` - dla blend i fillerów opartych o płytę
- `KitchenPriceCatalogKeys.boardKey(materialCode, thicknessMm, colorCode)` - helper ogólny dla przyszłych rozszerzeń

Semantyka:

- `material` = kod materiału płyty, np. `CHIPBOARD`
- `thickness` = grubość płyty w mm, np. `18`
- `color` = kod koloru, np. `WHITE`
- `varnished` = `false`, dopóki kitchen nie wprowadzi osobnej ścieżki dla płyt lakierowanych

## Dobre praktyki

- Jeden klucz powinien oznaczać jedną semantykę ceny.
- Jeśli jednostka się zmienia, tworzymy nowy klucz zamiast zmieniać znaczenie starego.
- Nazwy kluczy backendowych powinny być budowane przez wspólną klasę stałych, a nie przez rozproszone stringi.
- Typowane klucze `BoardPriceKey` również budujemy przez wspólne helpery, żeby nie duplikować reguł tworzenia lookupów.
- Brak ceny katalogowej w module `kitchen` oznacza koszt `0`, a nie fallback do przykładowej stawki.
- Response pricingowy powinien wtedy wystawić metadata, np. `pricingComplete=false` i listę `missingPriceEntries`, żeby frontend mógł to obsłużyć.
- Przy dodaniu nowego klucza aktualizujemy ten dokument i `docs/CHANGELOG.md`.
