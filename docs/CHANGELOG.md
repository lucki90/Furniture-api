# Changelog

## 2026-04-11

### Security and ownership
- Dodano kontrolę właściciela przy odczycie projektu, breakdown pricing, aktualizacji pricingu i generowaniu PDF oferty.
- Dodano testy HTTP zabezpieczające scenariusze dostępu do cudzego projektu.

### Error handling
- Ujednolicono obsługę błędów dla auth przez wspólny `GeneralRestExceptionHandler`.
- Poprawiono logowanie błędów walidacji, aby `errorId` i `errorMessage` były raportowane poprawnie.

### Pricing integration
- Podłączono kolejne elementy kitchen do katalogu cen z fallbackiem do dotychczasowych stawek:
- blaty: materiał i cięcie
- cokół: materiał i cięcie
- blendy: materiał, cięcie i okleina
- obudowy boczne: materiał i cięcie
- blenda górna: materiał i cięcie

### Documentation
- Dodano `README.md` jako punkt wejścia do dokumentacji repo.
- Dodano `docs/price-catalog-keys.md` z konwencją kluczy katalogu cen.
- Dodano `docs/engineering-guidelines.md` jako żywy zbiór zasad pracy.
- Dopisano operacyjną sekcję opisującą, jak dodawać nowe ceny do modułu kitchen.

### Price key standardization
- Dodano centralną klasę `KitchenPriceCatalogKeys` dla kluczy nazwanych i helperów `BoardPriceKey`.
- Ujednolicono budowanie lookupu płytowego dla `FillerPanelCalculationService`.

### Tall cabinet
- Domknięto walidację `TALL_CABINET` dla segmentów `OVEN`, `MICROWAVE` i `FRIDGE_BUILT_IN`, aby nie przechodziły nieprawidłowe fronty, półki i konfiguracje szuflad.
- Dodano testy regresyjne dla prepare/validate w obszarze `TALL_CABINET`.
- Zostawiono jawne `TODO` przy semantyce `FRIDGE_BUILT_IN` w `TALL_CABINET`, bo wymaga decyzji domenowej na code review.
