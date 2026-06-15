# Furniture API

Backend aplikacji do projektowania i wyceny zabudów meblowych, ze szczególnym naciskiem na moduł kuchenny.

## Dokumentacja projektu

- [HELP.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/HELP.md) - szybki start i podstawowe informacje
  techniczne
- [docs/api-overview.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/api-overview.md) - przegląd grup
  endpointów i ich odpowiedzialności
- [docs/error-contract-v1.1.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/error-contract-v1.1.md) -
  kontrakt błędów API
- [docs/pricing-api-contract.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/pricing-api-contract.md) -
  kontrakt odpowiedzi pricingowych i wycen
- [docs/price-catalog-keys.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/price-catalog-keys.md) -
  nazewnictwo wpisów katalogu cen
- [docs/kitchen-price-catalog-audit.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/kitchen-price-catalog-audit.md) -
  audyt kompletności seedów dla kitchen
- [docs/engineering-guidelines.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/engineering-guidelines.md) -
  wspólne zasady pracy dla programistów i agentów
- [docs/technical-todo-audit.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/technical-todo-audit.md) -
  przegląd technicznych TODO/FIXME
- [docs/CHANGELOG.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/CHANGELOG.md) - historia istotnych
  zmian w repo

## API w skrócie

Backend wystawia API pod prefiksem:

- `http://localhost:8080/api/furniture`

Najważniejsze grupy endpointów:

- `POST /auth/*`
    - rejestracja, logowanie, refresh JWT
- `GET/PUT /settings`
    - ustawienia globalne użytkownika
- `GET /settings/options`
    - opcje dla formularzy ustawień
- `POST /kitchen/add`
    - kalkulacja pojedynczej szafki
- `POST /kitchen/layout`
    - kalkulacja układu jednej ściany
- `POST /kitchen/project/calculate`
    - kalkulacja projektu jednej ściany bez zapisu
- `POST /kitchen/project/calculate-all`
    - kalkulacja projektu wielościanowego bez zapisu
- `GET/POST/PUT/PATCH/DELETE /kitchen/projects/*`
    - CRUD projektów, statusy, pricing i oferta PDF
- `GET /dictionaries/*`
    - słowniki opcji dla frontendu
- `GET /translation/*`
    - tłumaczenia runtime
- `GET/PUT /prices/*`
    - katalog cen użytkownika
- `POST /admin/*/import`
    - importy CSV i operacje administracyjne
- `POST /download/excel`
    - eksport Excel

Pełniejszy opis odpowiedzialności grup endpointów jest
w [docs/api-overview.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/api-overview.md).

## Kontrakt błędów

API używa ujednoliconego formatu błędów:

- `status` - HTTP status
- `code` - stabilny kod błędu (`ex.*`)
- `message` - fallbackowy komunikat EN
- `errorId` - identyfikator do logów i supportu
- `errors[]` - szczegóły walidacji wielopolowej

Frontend powinien preferować tłumaczenie po `code`, a `message` traktować jako fallback.
Szczegóły znajdują się
w [docs/error-contract-v1.1.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/error-contract-v1.1.md).

## Zasady aktualizacji dokumentacji

Przy zmianach domenowych, bezpieczeństwa, kontraktów API albo konwencji cenowych aktualizujemy co najmniej jeden plik
`.md`, tak aby historia decyzji i obecne reguły były widoczne w repo.

## Obszary wymagające szczególnej uwagi

- Autoryzacja dostępu do projektów i ofert musi być testowana na poziomie serwisów i endpointów HTTP.
- Klucze katalogu cen dla modułu kitchen powinny korzystać z jednej konwencji i jednej listy referencyjnej.
- Zmiany w walidacji i wyjątkach muszą pozostać zgodne z `error-contract-v1.1`.
- Logi aplikacyjne powinny być krótkie, kontekstowe i bez wrażliwych payloadów; szczegóły zasad są w
  `docs/engineering-guidelines.md`.
