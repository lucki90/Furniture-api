# Technical TODO Audit

Data audytu: 2026-04-12

Ponizej znajduja sie tylko techniczne `TODO` i `FIXME`, bez tematow wymagajacych doprecyzowania logiki biznesowej.

## Priorytet wyzszy

- Brak otwartych technicznych `TODO` o wysokim priorytecie po wdrozeniu kontekstu bledow `GasLiftCalculator`
  oraz importu CSV komponentow w panelu user/admin.

## Priorytet sredni

- `src/main/java/pl/lucki/furniture_api/domain/document/excel/ExcelStyle.java`
  `TODO`: warstwa Excela wymaga dalszego ostylowania i przekazywania uwag.
- `src/main/java/pl/lucki/furniture_api/domain/document/pdf/OfferPdfService.java`
  `TODO (logo)`: komentarz wskazuje na potrzebe pelniejszego przekazywania logo przez `OfferContext`.

## Priorytet nizszy

- `src/main/java/pl/lucki/furniture_api/api/prices/dto/response/BoardPriceResponse.java`
  `TODO Option C`: ewentualna zamiana `colorHex` na `thumbnailUrl`.
- `src/main/java/pl/lucki/furniture_api/infrastructure/persistence/entity/material/BoardVariantEntity.java`
  `TODO Option C`: analogiczny kierunek dla warstwy encji.
- `src/test/java/pl/lucki/furniture_api/domain/board/calculationFormula/InternalCabinetTypeCalcFormulaTest.java`
  `TODO`: test wymaga przegladu oczekiwanej wartosci.
- `src/test/java/pl/lucki/furniture_api/kitchen/domain/countertop/CountertopCalculationServiceTest.java`
  `TODO`: komentarz wskazuje na mozliwie bledne oczekiwanie testowe i warto to doprecyzowac technicznie.

## Swiadomie pominiete

- `TODO` w `TALL_CABINET`
- `TODO` dotyczace semantyki `FRIDGE_BUILT_IN`
- komentarze, ktore opisuja przyszle funkcje zalezne od decyzji produktowych lub biznesowych
