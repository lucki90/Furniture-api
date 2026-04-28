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
- Dla modułu kitchen nie podstawiamy sztucznych stawek "z rękawa", gdy cena katalogowa nie istnieje.
- Jeśli cena nie istnieje w bazie, koszt wraca jako `0`, a response/DTO powinien sygnalizować brak kompletnego pricingu przez metadata.
- Nowe elementy wyceny powinny pobierać ceny bezpośrednio z katalogu, a brak ceny traktować jako brak konfiguracji danych, nie jako pretekst do fallbacku liczbowego.

### Jak dodawać nowe ceny do kitchen

1. Najpierw ustal, czy nowa cena ma być lookupowana po nazwie wpisu katalogowego, czy po typowanym kluczu `BoardPriceKey`.
2. Jeśli cena jest wspólna dla całej kategorii lub operacji, dodaj klucz nazwany do `KitchenPriceCatalogKeys`.
3. Jeśli cena zależy od materiału płyty, grubości i koloru, użyj helpera budującego `BoardPriceKey` z `KitchenPriceCatalogKeys`.
4. Nie buduj nowych kluczy pricingowych przez ręczne stringi lub ręczne `new BoardPriceKey(...)` w serwisach domenowych.
5. Gdy cena katalogowa nie istnieje, zwróć koszt `0` i oznacz brak konfiguracji w metadata response, zamiast dodawać liczbowy fallback.
6. Dla nowego lookupu dopisz albo zaktualizuj wpis w `docs/price-catalog-keys.md`.
7. Dla każdej istotnej zmiany pricingowej dopisz wpis do `docs/CHANGELOG.md`.
8. Dodaj test regresyjny pokazujący, że serwis używa ceny z katalogu, gdy ta jest dostępna.
9. Dodaj test regresyjny pokazujący, że przy braku ceny koszt wynosi `0`, a metadata sygnalizują brak kompletnego pricingu.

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

## Logi aplikacyjne

[//]: # TODO TEEN WPIS DO POPRAWY - KODOWANIE ZEPSUTE I WPIS BEZ SENSU - KONRETNY STANDARD LOGOW TRZEBA PODAC ()
- Nie logujemy hase?, token?w, pe?nych payload?w auth ani du?ych DTO wej?ciowych/wyj?ciowych.
- Preferujemy kr?tkie logi operacyjne z kontekstem, np. `projectId`, `userId`, `wallId`, `cabinetId`, `priceKey`.
- `INFO`:
  - wa?ne operacje biznesowe (`create project`, `update pricing`, `generate PDF`),
  - zdarzenia, kt?re maj? sens operacyjny i b?d? czytane w logach.
- `WARN`:
  - sytuacje nieidealne, ale obs?u?one, np. brak kompletnego pricingu, fallback, wy??czona opcja, niepe?ne dane wej?ciowe mo?liwe do dalszej obs?ugi.
- `ERROR`:
  - realne awarie, niesp?jno?ci, wyj?tki techniczne i przypadki wymagaj?ce interwencji.
- Log powinien m?wi?:
  - **co** si? wydarzy?o,
  - **na czym** (`projectId`, `userId`, itp.),
  - opcjonalnie **jaki by? wynik**, 
  - bez ujawniania wra?liwych danych.
- Przy wolnych operacjach warto logowa? czas wykonania albo korzysta? z istniej?cych mechanizm?w slow-threshold.

## Dokumentacja

- Po istotnych zmianach aktualizujemy `docs/CHANGELOG.md`.
- Jeśli zmiana wprowadza nową konwencję, dopisujemy ją do odpowiedniego pliku w `docs/`.
- `README.md` powinien prowadzić do aktualnych dokumentów referencyjnych.
