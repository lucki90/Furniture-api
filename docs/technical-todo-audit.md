# Technical TODO Audit

Data audytu: 2026-04-11

Poniżej znajdują się tylko techniczne `TODO` i `FIXME`, bez tematów wymagających doprecyzowania logiki biznesowej.

## Priorytet wyższy

- `src/main/java/pl/lucki/furniture_api/domain/job/JobService.java`
  `TODO [GROOVE_FOR_HDF]`: obecna implementacja jest oznaczona jako uproszczona i wymaga dopracowania technicznego, zanim stanie się jedyną ścieżką naliczania.
- `src/main/java/pl/lucki/furniture_api/domain/board/structure/BackPanelCalculator.java`
  `TODO`: warto dodać testy regresyjne dla zmiany `defaultBackMaterial`, bo komentarz wskazuje na potencjalny efekt uboczny techniczny przy przełączaniu HDF/CHIPBOARD.
- `src/main/java/pl/lucki/furniture_api/domain/component/gasLift/GasLiftCalculator.java`
  `TODO`: wyjątek powinien przenosić identyfikator szafki lub inny kontekst diagnostyczny.

## Priorytet średni

- `src/main/java/pl/lucki/furniture_api/api/admin/material/MaterialAdminController.java`
  `TODO`: brak importu komponentów przez CSV w panelu admina.
- `src/main/java/pl/lucki/furniture_api/api/prices/UserPriceController.java`
  `TODO`: brak analogicznego importu komponentów przez CSV po stronie użytkownika.
- `src/main/java/pl/lucki/furniture_api/domain/document/excel/ExcelStyle.java`
  `TODO`: warstwa Excela wymaga dalszego ostylowania i przekazywania uwag.
- `src/main/java/pl/lucki/furniture_api/domain/document/pdf/OfferPdfService.java`
  `TODO (logo)`: komentarz wskazuje na potrzebę pełniejszego przekazywania logo przez `OfferContext`.

## Priorytet niższy

- `src/main/java/pl/lucki/furniture_api/api/prices/dto/response/BoardPriceResponse.java`
  `TODO Option C`: ewentualna zamiana `colorHex` na `thumbnailUrl`.
- `src/main/java/pl/lucki/furniture_api/infrastructure/persistence/entity/material/BoardVariantEntity.java`
  `TODO Option C`: analogiczny kierunek dla warstwy encji.
- `src/test/java/pl/lucki/furniture_api/domain/board/calculationFormula/InternalCabinetTypeCalcFormulaTest.java`
  `TODO`: test wymaga przeglądu oczekiwanej wartości.
- `src/test/java/pl/lucki/furniture_api/kitchen/domain/countertop/CountertopCalculationServiceTest.java`
  `TODO`: komentarz wskazuje na możliwie błędne oczekiwanie testowe i warto to doprecyzować technicznie.

## Świadomie pominięte

- `TODO` w `TALL_CABINET`
- `TODO` dotyczące semantyki `FRIDGE_BUILT_IN`
- komentarze, które opisują przyszłe funkcje zależne od decyzji produktowych lub biznesowych
