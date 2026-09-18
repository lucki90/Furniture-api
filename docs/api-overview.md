# API Overview

Ten dokument daje szybki przegląd grup endpointów backendu i ich odpowiedzialności.
Nie jest to pełna specyfikacja request/response per endpoint, tylko mapa systemu dla developerów i agentów AI.

## Prefiks API

Wszystkie główne endpointy backendu są wystawione pod:

- `http://localhost:8080/api/furniture`

## Grupy endpointów

### 1. Auth

Ścieżki:
- `POST /auth/register`
- `POST /auth/login`
- `POST /auth/refresh`

Odpowiedzialność:
- rejestracja użytkownika,
- logowanie,
- odświeżanie tokenów JWT.

Uwagi:
- endpointy publiczne,
- zwracają access token + refresh token,
- używane przez frontendowy `AuthService` i interceptor.

### 2. Settings

Ścieżki:
- `GET /settings`
- `PUT /settings`
- `GET /settings/options`
- `POST /settings/logo`
- `GET /settings/logo`
- `DELETE /settings/logo`

Odpowiedzialność:
- ustawienia globalne użytkownika,
- opcje do formularzy ustawień,
- upload i pobieranie logo firmy używanego w PDF oferty.

### 3. Kitchen calculate / layout

Ścieżki:
- `POST /kitchen/add`
- `POST /kitchen/layout`
- `POST /kitchen/project/calculate`
- `POST /kitchen/project/calculate-all`

Odpowiedzialność:
- kalkulacja pojedynczej szafki,
- kalkulacja układu ściany,
- kalkulacja projektu jednej ściany bez zapisu,
- kalkulacja projektu wielościanowego bez zapisu.

Uwagi:
- to są endpointy „preview / calculate”, a nie CRUD projektów,
- backend pozostaje source of truth dla walidacji domenowej i pricingu.

### 4. Kitchen projects

Ścieżki:
- `POST /kitchen/projects`
- `GET /kitchen/projects`
- `GET /kitchen/projects/{projectId}`
- `PUT /kitchen/projects/{projectId}`
- `PATCH /kitchen/projects/{projectId}/status`
- `DELETE /kitchen/projects/{projectId}`

Odpowiedzialność:
- tworzenie projektu,
- lista projektów użytkownika,
- szczegóły projektu,
- aktualizacja projektu,
- zmiana statusu workflow,
- soft delete.

### 5. Kitchen pricing i dokumenty

Ścieżki:
- `GET /kitchen/projects/{projectId}/pricing`
- `PUT /kitchen/projects/{projectId}/pricing`
- `POST /kitchen/projects/{projectId}/offer/pdf`
- `GET /kitchen/projects/{projectId}/offer/pdf/latest`

Odpowiedzialność:
- breakdown pricingu projektu,
- aktualizacja ustawień pricingu projektu,
- generowanie, zapis i pobieranie PDF oferty,
- pobranie ostatniej zapisanej oferty bez ponownego generowania.

### 6. Dictionaries i translations

Ścieżki:
- `GET /dictionaries/*`
- `GET /translation/*`

Odpowiedzialność:
- słowniki opcji dla formularzy,
- tłumaczenia runtime PL/EN.

Uwagi:
- frontend używa tych endpointów do budowania dropdownów i tłumaczeń bez hardcodowania oferty.

### 7. Prices / admin / importy

Ścieżki:
- `GET/PUT /prices/*`
- `POST /admin/*/import`
- endpointy adminowe materiałów i cen

Odpowiedzialność:
- katalog cen użytkownika,
- importy CSV,
- administracja materiałami, komponentami i pricingiem.

### 8. Documents / export

Ścieżki:
- `POST /download/excel`

Odpowiedzialność:
- eksport Excel,
- generowanie list materiałowych do dalszej pracy produkcyjnej.

## Kontrakt błędów

Wszystkie grupy endpointów powinny być zgodne z:

- [error-contract-v1.1.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/error-contract-v1.1.md)

Najważniejsza zasada:
- frontend tłumaczy po `code`,
- `message` jest fallbackiem,
- walidacja wielopolowa używa `errors[]`.

## Co dokumentować dalej

Jeśli któraś grupa endpointów urośnie albo stanie się bardziej złożona, zamiast rozpychać ten plik warto dodać osobny dokument szczegółowy, np.:

- `kitchen-api.md`
- `auth-api.md`
- `admin-pricing-api.md`
