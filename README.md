# Furniture API

Backend aplikacji do projektowania i wyceny zabudów meblowych, ze szczególnym naciskiem na moduł kuchenny.

## Dokumentacja projektu

- [HELP.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/HELP.md) - bazowe informacje techniczne projektu Spring Boot
- [docs/error-contract-v1.1.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/error-contract-v1.1.md) - kontrakt błędów API
- [docs/pricing-api-contract.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/pricing-api-contract.md) - kontrakt odpowiedzi pricingowych i wycen
- [docs/price-catalog-keys.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/price-catalog-keys.md) - nazewnictwo wpisów katalogu cen
- [docs/kitchen-price-catalog-audit.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/kitchen-price-catalog-audit.md) - audyt kompletności seedów dla kitchen
- [docs/engineering-guidelines.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/engineering-guidelines.md) - wspólne zasady pracy dla programistów i agentów
- [docs/technical-todo-audit.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/technical-todo-audit.md) - przegląd technicznych TODO/FIXME
- [docs/CHANGELOG.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/CHANGELOG.md) - historia istotnych zmian w repo

## Zasady aktualizacji dokumentacji

Przy zmianach domenowych, bezpieczeństwa, kontraktów API albo konwencji cenowych aktualizujemy co najmniej jeden plik `.md`, tak aby historia decyzji i obecne reguły były widoczne w repo.

## Obszary wymagające szczególnej uwagi

- Autoryzacja dostępu do projektów i ofert musi być testowana na poziomie serwisów i endpointów HTTP.
- Klucze katalogu cen dla modułu kitchen powinny korzystać z jednej konwencji i jednej listy referencyjnej.
- Zmiany w walidacji i wyjątkach muszą pozostać zgodne z `error-contract-v1.1`.
