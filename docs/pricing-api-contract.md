# Pricing API Contract

Ten dokument opisuje aktualny kontrakt backendowy dla odpowiedzi związanych z cenami i wyceną.

## Zasada główna

- W modułach kalkulacyjnych, takich jak `kitchen`, brak ceny katalogowej oznacza koszt `0`.
- Brak ceny nie może być maskowany sztucznym fallbackiem liczbowym.
- Response powinien jasno sygnalizować, czy pricing jest kompletny.

## Moduł kitchen

W response DTO dla elementów kalkulacyjnych `kitchen` obowiązują pola metadata:

- `pricingComplete`
  Znaczenie: `true`, gdy wszystkie wymagane ceny katalogowe zostały znalezione.
- `missingPriceEntries`
  Znaczenie: lista brakujących wpisów katalogu cen, np. `countertop.cutting.laminate.m`.

Pola te występują obecnie m.in. w:

- `CountertopResponse`
- `PlinthResponse`
- `FillerPanelResponse`
- `EnclosureResponse`
- `UpperFillerResponse`

Kontrakt dla frontendu:

- jeśli `pricingComplete=true`, można prezentować wynik bez ostrzeżenia,
- jeśli `pricingComplete=false`, frontend powinien pokazać ostrzeżenie o niekompletnej wycenie,
- `missingPriceEntries` może zostać użyte do diagnostyki lub wsparcia panelu administracyjnego.

## Endpointy katalogu cen użytkownika

Endpointy:

- `GET /prices/boards`
- `GET /prices/components`
- `GET /prices/jobs`

nie zwracają kosztu obliczeniowego, tylko wpisy katalogowe. Dlatego:

- pole ceny (`pricePerM2` lub `pricePerUnit`) może być `null`, gdy powiązany wpis cenowy nie istnieje lub jest nieaktywny,
- pole `priceConfigured` mówi, czy cena została poprawnie odnaleziona.

Kontrakt:

- `priceConfigured=true`
  Cena istnieje i pole ceny zawiera wartość.
- `priceConfigured=false`
  Cena nie została odnaleziona; frontend powinien traktować rekord jako wymagający konfiguracji, a nie jako rekord z ceną `0`.

## Uwagi integracyjne

- `0` w response kalkulacyjnym nie oznacza darmowego elementu, tylko brak skonfigurowanej ceny wejściowej.
- `null` w response katalogowym nie oznacza błędu walidacji requestu, tylko brak ceny w danych katalogowych.
- Każda zmiana tego kontraktu powinna aktualizować ten dokument, `docs/engineering-guidelines.md` i `docs/CHANGELOG.md`.
