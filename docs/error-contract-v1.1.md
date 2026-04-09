# Kontrakt bledow API v1.1

## Cel
Ujednolicenie odpowiedzi bledow 4xx/5xx w API tak, aby frontend i backend operowaly na jednym stabilnym formacie.

## Status
- Wersja: `v1.1`
- Zakres: wszystkie odpowiedzi bledow z `@ControllerAdvice` i warstwy security
- Konwencja kodow: wszystkie klucze bledow zaczynaja sie od `ex.`

## Struktura odpowiedzi

### Pola top-level
- `title` (wymagane) - kategoria bledu (np. `VALIDATION_ERROR`, `AUTHENTICATION_ERROR`, `INTERNAL_ERROR`)
- `status` (wymagane) - HTTP status
- `path` (wymagane) - sciezka requestu
- `errorId` (wymagane) - identyfikator do logow/supportu
- `timestamp` (wymagane) - czas wygenerowania bledu
- `code` (wymagane) - glowny kod bledu (klucz i18n)
- `message` (wymagane) - fallbackowy komunikat EN
- `errors` (opcjonalne) - lista szczegolow bledow (glownie walidacja)
- `arguments` (opcjonalne) - argumenty dla top-level `code` (uzycie ograniczone)

### Pola w `errors[]`
- `field` (opcjonalne) - pole, ktorego dotyczy blad
- `code` (wymagane) - kod bledu szczegolowego
- `message` (wymagane) - fallbackowy komunikat EN
- `arguments` (opcjonalne) - argumenty do interpolacji

## Przyklady

### 401 AUTH
```json
{
  "title": "AUTHENTICATION_ERROR",
  "status": 401,
  "path": "/api/auth/login",
  "errorId": "FA-AB12CD34",
  "timestamp": "2026-04-09T12:00:00Z",
  "code": "ex.auth.invalid.credentials",
  "message": "Invalid email or password."
}
```

### 400 WALIDACJA
```json
{
  "title": "VALIDATION_ERROR",
  "status": 400,
  "path": "/api/auth/register",
  "errorId": "FA-EF56GH78",
  "timestamp": "2026-04-09T12:01:00Z",
  "code": "ex.validation.failed",
  "message": "Validation failed.",
  "errors": [
    {
      "field": "email",
      "code": "ex.auth.duplicate.email",
      "message": "Email is already in use."
    }
  ]
}
```

### 500 INTERNAL
```json
{
  "title": "INTERNAL_ERROR",
  "status": 500,
  "path": "/api/kitchen/calculate",
  "errorId": "FA-IJ90KL12",
  "timestamp": "2026-04-09T12:02:00Z",
  "code": "ex.internal.error",
  "message": "Unexpected server error."
}
```

## Reguly backendu
1. `code` i `message` musza byc zawsze wypelnione.
2. `message` to fallback EN, nie zamiennik i18n.
3. Front powinien preferowac tlumaczenie po `code`; `message` to fallback.
4. Dla walidacji (`@Valid`, `@Validated`, walidacje domenowe, bledy JSON) zwracamy `errors[]`.
5. Dla 5xx nie wystawiamy szczegolow technicznych do klienta.

## Reguly rzucania wyjatkow
1. Przy rzucaniu wyjatku domenowego podawaj `code` (np. `ex.auth.invalid.refresh.token`).
2. Nie wymagamy recznego przekazywania `message` przy kazdym `throw`.
3. `message` jest wyliczane centralnie przez `ErrorMessageCatalog` na podstawie `code`.
4. Dodatkowe argumenty przekazuj tylko gdy sa potrzebne do interpolacji.

## Plan wdrozenia
1. Wdrozyc DTO (`message` na top-level i w `errors[]`).
2. Uspojnic handlery na jeden wzorzec (`code` + `message`; walidacje z `errors[]`).
3. Utrzymac i rozwijac `ErrorMessageCatalog`.
4. Dodac testy kontraktowe (`MockMvc`) dla 400/401/403/404/409/500.
5. Po stronie frontu przelaczyc renderowanie na: `translate(code) || message`.

## Uwagi
- Kontrakt v1.1 jest kompatybilny semantycznie z obecnym i18n (nadal kluczowe jest `code`).
- `message` sluzy glownie jako czytelny fallback i wsparcie diagnostyczne.

