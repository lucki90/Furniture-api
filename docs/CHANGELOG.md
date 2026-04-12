# Changelog

## 2026-04-12

### Document and job hardening
- `JobService` przestal maskowac nieoczekiwane bledy pricingu prac jako pusty `PriceEntryDto`; bledny klucz pricingowy albo awaria katalogu cen konczy sie teraz jawnym `JobServiceException`.
- `JobService#getAllJobs(...)` nie splaszcza juz wszystkich problemow do `ex.validation.failed`; istniejace `JobServiceException` sa propagowane, a pozostale runtime exceptions sa opakowywane jako `ex.job.generation.failed`.
- Dodano jawny blad `ex.job.groove.cabinet.type.required`, gdy generowanie frezu pod HDF wymaga `cabinetType`, ale request go nie zawiera.
- `OptimalCuttingCalculator` waliduje komplet metadanych displayowych dla cuttingu i odpadu; brak `color` albo `material` konczy sie kontrolowanym `JobServiceException`, zamiast poznego `NullPointerException`.
- `ExcelDocService` waliduje juz `requestData` i `ExcelRowRequest`, dzieki czemu eksport Excela nie konczy sie technicznym NPE bez kontekstu.
- `OfferPdfService` dostal jawny guard na `OfferContext`, zeby blad pustego wejscia byl jednoznaczny.
- Dodano testy regresyjne dla nowych scenariuszy bledow w `JobService`, `OptimalCuttingCalculator` i `ExcelDocService`.

### Material and pricing key consistency
- `MaterialService` nie podstawia juz sztucznej gestosci `0.7`; brak materialu albo brak `densityKgDm3` jest teraz jawnym bledem konfiguracji `ex.material.density.not.configured`.
- `MaterialService#getAllMaterials()` zwraca stabilnie posortowana liste po `code`, zamiast kolejnosci zaleznej od `ConcurrentHashMap`.
- Poprawiono literowke w `MaterialCode.BOARD_SOFTWOOD`, ktora zawierala zbedne apostrofy.
- Ujednolicono walidacje key-ow pricingowych: `BoardPriceKey`, `ComponentPriceKey` i `JobPriceKey` odrzucaja puste stringi dla wymaganych pol.
- `ComponentPriceKey.fromStrings()` ma teraz jawny, case-insensitive kontrakt bez mylacego pseudo-fallbacku; nieznana kategoria konczy sie kontrolowanym `BaseValidationException`.
- Dodano testy regresyjne dla nowego kontraktu `MaterialService` oraz walidacji kluczy cenowych.

### User and validation cleanup
- `DimensionValidator` odrzuca juz zerowe i ujemne wymiary plyt; niepoprawny wymiar nie moze przejsc ani przez `validateBoardDimensions(...)`, ani przez `canFitOnSheet(...)`.
- `DimensionValidationException` korzysta bezposrednio z `arguments` odziedziczonych po `BaseValidationException`, zamiast duplikowac to samo pole lokalnie.
- Dodano `AppUserRole` jako prosty typ domenowy dla rol uzytkownika i podmieniono `AppUserDto.role` z `String` na enum.
- Dodano testy regresyjne dla walidacji wymiarow plyt, kontraktu `DimensionValidationException` oraz parsowania `AppUserRole`.
- Dodano brakujace tlumaczenia `PL/EN` dla kodu bledu `ex.user.role.invalid` w skrypcie seedujacym tlumaczenia.

### Board domain hardening
- Ujednolicono `equals/hashCode` i `compareTo` w `BoardDto`, dzieki czemu merge plyt nie gubi juz wpisow rozniacych sie tylko metadanymi pricingu.
- Dodano walidacje zgodnosci `drawerFrontDetails` z `drawerQuantity` w `CabinetRequestValidator` oraz defensywnie w `DrawerXFrontsStrategy`.
- `OvenTrayCalculator` przestal zwracac czesciowe wyniki dla `LOW_DRAWER`: brak `drawerModel` albo blad kalkulatora szuflady konczy sie teraz jawnym wyjatkiem.
- `BoardPricingService` przestal maskowac nieoczekiwane bledy runtime jako brak ceny, wiec nieprawidlowe wymiary i podobne regresje sa widoczne od razu.
- Dodano testy regresyjne dla merge, walidacji szuflad, pricingu plyt oraz `OvenTrayCalculator`.

### Cabinet domain cleanup
- Zsynchronizowano walidacje wymiarow szafek z `CabinetConstraints`, zeby domena i kontrakt DTO stosowaly te same limity szerokosci, wysokosci i glebokosci.
- `AloneStandingCabinetService` przestal maskowac wszystkie wyjatki przy ladowaniu ustawien ciecia; fallback dotyczy teraz tylko realnego braku ustawien lub bledu serwisu ustawien.
- Dodano test niepustej agregacji wielu szafek, ktory pilnuje zastapienia lokalnych `SheetWasteDto` i `CuttingDto` globalnym wynikiem cuttingu.
- Usunieto nieuzywana klase `GeneralAloneCabinetException`.

### Component domain hardening
- `ComponentService` nie mutuje juz przekazanej listy roboczej `componentList`; komponenty sa liczone na wewnetrznej kopii i zwracane jako set wynikowy.
- Pricing komponentow przestal maskowac wszystkie runtime exceptions; nieoczekiwane bledy z katalogu sa teraz widoczne zamiast zamieniane na pusty `PriceEntryDto`.
- Usunieto krucha logike aliasu kategorii dla `SHEET_WASTE` i zachowano istniejace ceny komponentow wyliczonych w innych warstwach, np. ceny odpadu z cuttingu.
- Dodano testy regresyjne dla gas lift, bifold hinges, opening `MILLED`, `DRAINER_SYSTEM`, niemutowania `componentList` oraz zachowania pricingu `SheetWasteDto`.

### Components CSV import
- Dodano endpointy CSV dla komponentow po stronie usera (`/prices/components/template`, `/prices/components/import`) oraz admina (`/admin/materials/components/template`, `/admin/materials/components/import`).
- Import userowy dziala w trybie update-only, a import adminowy potrafi tworzyc brakujace warianty komponentow wraz z wpisami cenowymi.

### Gas lift diagnostics
- Rozszerzono `GasLiftCalculator` o dodatkowy kontekst diagnostyczny przekazywany w `logMessage` i `arguments` wyjatku.
- `ComponentService` przekazuje do kalkulatora kontekst szafki/frontu, co ulatwia debugowanie blednych konfiguracji podnosnikow gazowych.

### Tests and technical audit
- Dodano testy regresyjne dla nowego kontekstu bledow `GasLiftCalculator` oraz dla importu CSV komponentow w serwisie i kontrolerach.
- Zaktualizowano `docs/technical-todo-audit.md`, usuwajac juz zrealizowane techniczne `TODO`.

### Infrastructure cleanup
- `DomainConfigService` ignoruje juz niedostepne wpisy `gas_lift_matrix`, wiec kalkulator nie dobiera wylaczonych podnosnikow.
- `PriceHistoryRepository` porzucono nieprzenosny `LIMIT 1` w JPQL na rzecz bezpiecznej metody wyliczanej przez Spring Data.
- `PriceCatalogService` respektuje teraz `activeOnly` takze przy wyszukiwaniu po nazwie.
- Poprawiono kolejnosc pol w logowaniu bledow kalkulacyjnych w `GeneralRestExceptionHandler`.

## 2026-04-11

### Development seed cleanup
- Skonsolidowano seed wpis√≥w katalogu cen `kitchen` do g≈Ç√≥wnego skryptu [09-insert-data.sql], zamiast utrzymywaƒá osobny p√≥≈∫ny changelog tylko dla danych startowych.
- Uproszczono historiƒô Liquibase pod model pracy na czystej bazie developerskiej.

### Technical hardening
- Dodano testy regresyjne dla `BackPanelCalculator`, kt√≥re blokujƒÖ obecne zachowanie paneli HDF dla szafek standardowych i naro≈ºnych.
- UporzƒÖdkowano generowanie `GROOVE_FOR_HDF` w `JobService` i dodano do joba techniczne `additionalInfo`, przydatne do diagnostyki i eksport√≥w.

### Pricing contract consistency
- Ujednolicono userowe endpointy katalogu cen (`/prices/boards`, `/prices/components`, `/prices/jobs`) przez dodanie pola `priceConfigured`.
- Dla response katalogowych brak ceny pozostaje `null`, ale jest ju≈º jawnie oznaczony jako niekompletna konfiguracja zamiast ‚Äûcichej‚Äù niesp√≥jno≈õci.
- Dodano dokument `docs/pricing-api-contract.md`, kt√≥ry opisuje r√≥≈ºnicƒô miƒôdzy `0` w kalkulacjach a `null` w katalogu cen.

### Kitchen seed completeness
- Dodano `KitchenPriceCatalogRequirements` jako centralnƒÖ listƒô wymaganych named entries dla `kitchen`.
- Dodano bazowe wpisy katalogu cen dla `kitchen` bezpo≈õrednio do g≈Ç√≥wnego seeda `09-insert-data.sql`.
- Dodano test `KitchenPriceCatalogSeedCompletenessTest`, kt√≥ry pilnuje kompletno≈õci changelog√≥w Liquibase wzglƒôdem wymaganych kluczy.
- Dodano dokument `docs/kitchen-price-catalog-audit.md` z podsumowaniem audytu seed√≥w.

### Build hygiene
- Usuniƒôto transitive dependency `commons-logging` z `opencsv`, ≈ºeby zniknƒÖ≈Ç warning o konflikcie z `spring-jcl` podczas test√≥w Maven.

### Technical debt visibility
- Dodano `docs/technical-todo-audit.md` z przeglƒÖdem technicznych `TODO/FIXME`, bez temat√≥w wymagajƒÖcych doprecyzowania logiki biznesowej.

### Pricing contract hardening
- Usuniƒôto placeholderowe fallbacki liczbowego pricingu w module `kitchen`: brak ceny katalogowej daje koszt `0`, a nie sztucznƒÖ stawkƒô domy≈õlnƒÖ.
- Rozszerzono response/DTO pricingowe o metadata sygnalizujƒÖce brak konfiguracji cen, w tym `pricingComplete` oraz `missingPriceEntries`.
- Dodano obs≈Çugƒô klucza `countertop.edging.m` i ujednolicono raportowanie brakujƒÖcych wpis√≥w katalogowych.
- Zaktualizowano testy regresyjne, aby pilnowa≈Çy kontraktu `price-or-zero` zamiast starych placeholder√≥w.

### Security and ownership
- Dodano kontrolƒô w≈Ça≈õciciela przy odczycie projektu, breakdown pricing, aktualizacji pricingu i generowaniu PDF oferty.
- Dodano testy HTTP zabezpieczajƒÖce scenariusze dostƒôpu do cudzego projektu.

### Error handling
- Ujednolicono obs≈Çugƒô b≈Çƒôd√≥w dla auth przez wsp√≥lny `GeneralRestExceptionHandler`.
- Poprawiono logowanie b≈Çƒôd√≥w walidacji, aby `errorId` i `errorMessage` by≈Çy raportowane poprawnie.

### Pricing integration
- Pod≈ÇƒÖczono kolejne elementy kitchen do katalogu cen:
- blaty: materia≈Ç i ciƒôcie
- cok√≥≈Ç: materia≈Ç i ciƒôcie
- blendy: materia≈Ç, ciƒôcie i okleina
- obudowy boczne: materia≈Ç i ciƒôcie
- blenda g√≥rna: materia≈Ç i ciƒôcie

### Documentation
- Dodano `README.md` jako punkt wej≈õcia do dokumentacji repo.
- Dodano `docs/price-catalog-keys.md` z konwencjƒÖ kluczy katalogu cen.
- Dodano `docs/engineering-guidelines.md` jako ≈ºywy zbi√≥r zasad pracy.
- Dopisano operacyjnƒÖ sekcjƒô opisujƒÖcƒÖ, jak dodawaƒá nowe ceny do modu≈Çu kitchen.

### Price key standardization
- Dodano centralnƒÖ klasƒô `KitchenPriceCatalogKeys` dla kluczy nazwanych i helper√≥w `BoardPriceKey`.
- Ujednolicono budowanie lookupu p≈Çytowego dla `FillerPanelCalculationService`.

### Tall cabinet
- Domkniƒôto walidacjƒô `TALL_CABINET` dla segment√≥w `OVEN`, `MICROWAVE` i `FRIDGE_BUILT_IN`, aby nie przechodzi≈Çy nieprawid≈Çowe fronty, p√≥≈Çki i konfiguracje szuflad.
- Dodano testy regresyjne dla prepare/validate w obszarze `TALL_CABINET`.
- Zostawiono jawne `TODO` przy semantyce `FRIDGE_BUILT_IN` w `TALL_CABINET`, bo wymaga decyzji domenowej na code review.

### Logging hygiene
- Ograniczono logowanie pe≈Çnych request√≥w w `AloneCabinetController`, `UserPriceController`, `BoardService` i `JobService`.
- ZastƒÖpiono pe≈Çne DTO kr√≥tkimi podsumowaniami operacyjnymi, ≈ºeby zachowaƒá diagnostykƒô bez nadmiernego payloadu w logach.

### Kitchen API consistency
- Ujednolicono kontrakt b≥ÍdÛw dla `POST /settings/logo`: endpoint korzysta teraz ze wspÛlnego `GeneralRestExceptionHandler` i zwraca standardowe `ApiErrorResponse`.
- Dodano kody t≥umaczeÒ `ex.file.empty` i `ex.file.read.failed` do skryptu translacji b≥ÍdÛw.
- `KitchenController` przekazuje jawnie `currentUserId` do endpointÛw pricing/PDF, zamiast polegaÊ wy≥πcznie na ukrytym kontekúcie w serwisie.
- Generowanie PDF korzysta z jednego wywo≥ania serwisu zwracajπcego nazwÍ projektu i bajty dokumentu, bez dodatkowego odczytu nazwy po stronie kontrolera.
- Zaktualizowano testy kontrolerÛw pricingu i settingsÛw, aby pilnowa≥y wspÛlnego handlera b≥ÍdÛw i przekazywania `userId`.

### Kitchen domain consistency
- `KitchenServiceValidationException` przechowuje teraz listÍ szczegÛ≥owych b≥ÍdÛw walidacji, a `GeneralRestExceptionHandler` mapuje je do osobnych pozycji `errors[]`.
- Single-wall `KitchenProjectService.calculateProject(...)` korzysta teraz z tego samego rdzenia kalkulacji úciany co multi-wall i uwzglÍdnia blat, cokÛ≥, blendy, obudowy oraz blendÍ gÛrnπ.
- `KitchenProjectResponse` rozszerzono o szczegÛ≥y i koszty elementÛw dodatkowych, aby wynik single-wall nie by≥ uboøszy od multi-wall.
- Niedozwolona zmiana statusu projektu ma teraz dedykowany kod `ex.project.status.transition.invalid` wraz z t≥umaczeniami `PL/EN`.
- `ProjectPricingService` i `UserSettingsService` rozszerzono o jawne overloady z `userId`, øeby ograniczyÊ ukryty kontekst uøytkownika w warstwie domenowej.

### Resource configuration cleanup
- Ujednolicono konfiguracjÍ logowania Hibernate: pplication.properties steruje loggerem org.hibernate.type.descriptor.sql, a logback-spring.xml nie nadpisuje juø poziomÛw SQL/bind globalnie.
- G≥Ûwny changelog Liquibase przeszed≥ z includeAll na jawne include, aby ustabilizowaÊ kolejnoúÊ migracji.
- UsuniÍto rÍczne COMMIT; z changelogÛw SQL, øeby pozostawiÊ kontrolÍ transakcji po stronie Liquibase.
- Uporzπdkowano komentarze w changelogach, m.in. przy seedzie HDF 3mm WHITE i migracji pricingowej projektu.

### Test contract cleanup
- Testy MaterialAdminController i PriceAdminController sprawdzajπ teraz kontrakt HTTP b≥ÍdÛw przez GeneralRestExceptionHandler, zamiast oczekiwaÊ surowych wyjπtkÛw z MockMvc.perform(...).
- PriceAdminController zwraca teraz BaseNotFoundException dla brakujπcych wpisÛw cenowych, dziÍki czemu API ma spÛjne 404 z kodem b≥Ídu.
- UserPriceControllerTest zosta≥ spiÍty ze wspÛlnym handlerem b≥ÍdÛw, aby walidacja by≥a testowana bliøej realnego kontraktu API.
- Testy BoardPriceKey, ComponentPriceKey i JobPriceKey asertujπ juø code i logMessage zamiast polegaÊ na poúrednich asercjach po message.
- UsuniÍto niepewny TODO z InternalCabinetTypeCalcFormulaTest i doprecyzowano uzasadnienie oczekiwanej rÛønicy 17 mm.
### Test contract sync for infrastructure and kitchen
- `AuthServiceTest` i `CurrentUserProviderTest` asertuja juz `code` oraz `logMessage` zamiast `message` dla wyjatkow security.
- `KitchenProjectChangeStatusTest` i `ProjectPricingServiceTest` zostaly dosynchronizowane z aktualnym kontraktem bledow projektu.
- `BaseOneDoorKitchenCabinetValidatorTest`, `BaseCooktopKitchenCabinetValidatorTest` i null-scenariusz w `TallCabinetKitchenCabinetValidatorTest` pilnuja teraz takze kodu `ex.validation.failed` oraz tresci walidacji.
- Usunieto mylacy komentarz `TODO` z `CountertopCalculationServiceTest` i zastapiono go opisem zgodnym z obecna logika dlugosci blatu.
### Repository metadata and tooling cleanup
- Naprawiono logike `MVNW_REPOURL` w `mvnw.cmd`, aby Windowsowy wrapper poprawnie rozroznial sciezki Apache Maven i mvnd.
- Usunieto zbyt szeroka regule `.txt` z `.gitignore`, zeby repo nie ukrywalo swiadomie dodawanych plikow tekstowych.
- `pom.xml` uzywa teraz czytelniejszej nazwy `maven.compiler.plugin.version` zamiast mylacego `maven.version`.
- `CLAUDE.md` wskazuje teraz `AGENTS.md` jako jedyne zrodlo prawdy dla zasad projektu.
- `HELP.md` i `README.md` zostaly uproszczone i przepisane do czytelnej, aktualnej formy projektowej.
