# Furniture API

Backend aplikacji do projektowania i wyceny zabudów meblowych, ze szczególnym naciskiem na moduł kuchenny.

## Dokumentacja projektu

- [HELP.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/HELP.md) - bazowe informacje techniczne projektu Spring Boot
- [docs/error-contract-v1.1.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/error-contract-v1.1.md) - kontrakt błędów API
- [docs/price-catalog-keys.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/price-catalog-keys.md) - nazewnictwo wpisów katalogu cen
- [docs/engineering-guidelines.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/engineering-guidelines.md) - wspólne zasady pracy dla programistów i agentów
- [docs/CHANGELOG.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/CHANGELOG.md) - historia istotnych zmian w repo

## Zasady aktualizacji dokumentacji

Przy zmianach domenowych, bezpieczeństwa, kontraktów API albo konwencji cenowych aktualizujemy co najmniej jeden plik `.md`, tak aby historia decyzji i obecne reguły były widoczne w repo.

## Obszary wymagające szczególnej uwagi

- Autoryzacja dostępu do projektów i ofert musi być testowana na poziomie serwisów i endpointów HTTP.
- Klucze katalogu cen dla modułu kitchen powinny korzystać z jednej konwencji i jednej listy referencyjnej.
- Zmiany w walidacji i wyjątkach muszą pozostać zgodne z `error-contract-v1.1`.
