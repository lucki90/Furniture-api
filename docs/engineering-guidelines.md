# Engineering Guidelines

Ten plik jest wspólnym zbiorem zasad dla programistów i agentów AI pracujących w tym repo. Rozszerzamy go na bieżąco wraz z dojrzewaniem projektu.

## Zasady ogólne

- Nie wprowadzamy zmian "na skróty" bez śladu w dokumentacji, jeśli wpływają na bezpieczeństwo, kontrakty API, pricing albo proces developmentu.
- Zmiany powinny być małe, weryfikowalne i domknięte testami adekwatnymi do ryzyka.
- Nie nadpisujemy ani nie cofamy cudzych zmian bez wyraźnej potrzeby i świadomej decyzji.

## Bezpieczeństwo

- Każdy endpoint operujący na projekcie użytkownika musi weryfikować własność zasobu.
- Testy bezpieczeństwa nie mogą ograniczać się tylko do ścieżki pozytywnej.
- Gdy brak dostępu ma nie ujawniać istnienia zasobu, utrzymujemy spójny kod błędu i takie zachowanie dokumentujemy.

## Pricing i katalog cen

- Klucze katalogu cen dla modułu kitchen definiujemy centralnie i utrzymujemy w jednej konwencji.
- Jeśli wprowadzamy fallback do stawek domyślnych, fallback ma być świadomy i opisany w kodzie lub dokumentacji.
- Nowe elementy wyceny powinny najpierw próbować korzystać z katalogu cen, a dopiero potem z wartości zapasowych.

### Jak dodawać nowe ceny do kitchen

1. Najpierw ustal, czy nowa cena ma być lookupowana po nazwie wpisu katalogowego, czy po typowanym kluczu `BoardPriceKey`.
2. Jeśli cena jest wspólna dla całej kategorii lub operacji, dodaj klucz nazwany do `KitchenPriceCatalogKeys`.
3. Jeśli cena zależy od materiału płyty, grubości i koloru, użyj helpera budującego `BoardPriceKey` z `KitchenPriceCatalogKeys`.
4. Nie buduj nowych kluczy pricingowych przez ręczne stringi lub ręczne `new BoardPriceKey(...)` w serwisach domenowych.
5. Dodaj fallback tylko wtedy, gdy brak danych katalogowych nie może blokować działania modułu. Fallback powinien być prosty i jawny.
6. Dla nowego lookupu dopisz albo zaktualizuj wpis w `docs/price-catalog-keys.md`.
7. Dla każdej istotnej zmiany pricingowej dopisz wpis do `docs/CHANGELOG.md`.
8. Dodaj test regresyjny pokazujący, że serwis używa ceny z katalogu, gdy ta jest dostępna.
9. Jeśli pozostawiasz fallback, test powinien nadal chronić zachowanie przy braku ceny w katalogu.

### Kiedy używać lookupu po nazwie

- dla robocizny,
- dla cięcia,
- dla cen materiału liczonych globalnie per m² lub per metr,
- dla elementów, które nie zależą od konkretnego wariantu płyty.

### Kiedy używać `BoardPriceKey`

- dla blend, wypełnień i innych elementów opartych o konkretną płytę,
- gdy cena zależy od `materialCode`, `thicknessMm` i `colorCode`,
- gdy docelowo chcemy zachować spójność z wariantami materiałowymi katalogu.

## Testy

- Dla zmian w logice biznesowej dodajemy albo aktualizujemy testy regresyjne.
- Dla zmian w bezpieczeństwie lub ownership dodajemy testy na poziomie HTTP i serwisów, jeśli to uzasadnione.
- Testy powinny jasno wskazywać intencję i sprawdzać zachowanie, nie implementację.

## Dokumentacja

- Po istotnych zmianach aktualizujemy `docs/CHANGELOG.md`.
- Jeśli zmiana wprowadza nową konwencję, dopisujemy ją do odpowiedniego pliku w `docs/`.
- `README.md` powinien prowadzić do aktualnych dokumentów referencyjnych.
