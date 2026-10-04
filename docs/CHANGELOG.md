# Changelog

## v0.32.0 — 2026-10-04

### Faza 19: historia projektu, presety szafek, automatyzacje

- Historia projektu (`kitchen/domain/project/history`): zdarzenia `CREATED`, `SAVED`, `RESTORED`, `STATUS_CHANGED`,
  `PRICING_CHANGED`, `OFFER_GENERATED` z podsumowaniem w kodach i liczbach; migawka na każdą wersję, odczyt wersji
  przez bieżący `ProjectResponseMapper`. API `GET /kitchen/projects/{id}/history`, `…/history/versions/{version}`,
  klon z `fromVersion`, zapis z `restoredFromVersion`. Changeset 63.
- Ochrona przed nadpisaniem: `UpdateKitchenProjectRequest.expectedVersion` → 409 `ex.project.version.conflict`.
- Presety szafek (`/kitchen/cabinet-presets`): wbudowane (użytkownik systemowy, tylko do odczytu) i własne;
  konfiguracja bez pozycji i materiałów (`CabinetPresetConfigurationSanitizer`), zapis po udanej kalkulacji.
  Changeset 64.
- `ProjectCabinetCalculator`: kalkulacja szafki z kontraktu projektu poza projektem; `ProjectSettingsDefaults`.
- `POST /kitchen/cabinets/calculate`: przeliczenie listy szafek, wynik albo `errors[]` dla każdej.
- `DomainErrorDetails`: konwersja wyjątku domenowego na `FieldErrorDetail` wydzielona z `GeneralRestExceptionHandler`.
- Refaktor bez zmiany zachowania: `ProjectResponseMapper` wydzielony z `KitchenProjectManagementService`,
  `ProjectCabinetRequestMapper` z `KitchenProjectService`.

## v0.31.0 — 2026-10-03

### Słupek: segmenty AGD, zmywarka i klapa (BE-19, BE-20)

- `SegmentLayout`: położenie segmentów, światło (`wysokość − T − (segment 0 ? T : 0)`) i grupy pleców; z niego
  korzysta `InsetFrontCabinetCalcFormula`.
- Wnęki AGD sprawdzane światłem (`ApplianceNicheSpec`): piekarnik `STANDARD`/`COMPACT`, mikrofala `M38`/`M45`
  (`SegmentRequest.microwaveType`), zmywarka `W45`/`W60` (`SegmentTypeEnum.DISHWASHER`, `dishwasherType`). Kody
  `ex.segment.appliance.niche.too.low/too.high/too.narrow/too.wide`; `ex.segment.oven.height.too.small` nie jest
  już zgłaszany.
- Plecy HDF tylko za grupami segmentów bez wnęk AGD (`BackPanelCalculator`).
- Szerokość słupka 300–900 mm; pojedyncze drzwi segmentu do 600 mm (`ex.segment.door.too.wide`).
- Front zmywarki `DISHWASHER_FRONT`: bez zawiasów, z uchwytem.
- Klapa do góry w najwyższym segmencie (`frontType = UPWARDS`, `SegmentRequest.liftMechanismType`): podnośnik
  dobierany dla segmentu, front oznaczony `BoardDto.segmentIndex`; kody `ex.segment.lift.not.top`,
  `ex.segment.lift.mechanism.unsupported` (bez `AVENTOS_HF_TOP`).
- Klapa w dół (`FrontTypeEnum.DOWNWARDS`) w dowolnym segmencie drzwi: siłowniki odwrócone GTV
  (`GasLiftCalculator.calcGtvDropDown`, macierz `GTV_DOWN`, modele `GTV_DOWN_<siła>N`) i zawiasy na dolnej krawędzi;
  front całej szafki z `DOWNWARDS` daje `ex.front.type.downwards.segment.only`.
- Próg 6 zawiasów do 2600 mm i 30 kg (wcześniej ciężkie wysokie drzwi kończyły się `ex.validation.hinge.not.found`).
- Changesety 57–62; testy kontraktowe liczą zawiasy progami z seeda.

## v0.30.1 — 2026-10-03

### Samodzielna fixture testu rozkroju

- `OptimalCuttingCalculatorTest$ReferenceFixtureProperties` czyta zanonimizowane żądanie referencyjne z classpath
  (`src/test/resources/cutting/request.sanitized.json`); wcześniej z `../_docs/...` poza repozytorium, więc test
  zależał od katalogu wywołania Mavena (`forkCount=0`) i w samodzielnym checkoutcie kończył się `FileNotFoundException`.
- Test sprawdza kompletność fixture (5 pozycji, 26 sztuk, CHIPBOARD i MDF, arkusz 2800 × 2070 mm), żeby pusta lub
  zubożona fixture nie spełniała asercji układu trywialnie. Kod produkcyjny i algorytm rozkroju bez zmian.

## v0.30.0 — 2026-10-02

### Widoki poglądowe w ofercie PDF (Faza 18.6)

- `OfferOptionsRequest.views` — obrazy PNG (Base64) z podpisami: rzut z góry i widoki ścian narysowane w edytorze.
- `OfferViewsDecoder`: najwyżej 8 widoków (`ex.offer.views.too.many`), podpis i poprawny PNG
  (`ex.offer.view.invalid`), najwyżej 3 MB (`ex.file.size.exceeds.limit`); tłumaczenia w changesecie 56.
- `OfferViewsSection`: strona „Widoki poglądowe” na końcu oferty z dopiskiem o charakterze rysunków, dwa widoki
  na stronę. Bez widoków oferta wygląda jak dotąd.

## v0.29.0 — 2026-10-02

### Cena projektu z dodatkami ścian (BE-28)

- Zapis projektu liczy go tak jak `calculate-all`: cena projektu, wycena i oferta obejmują blaty, cokoły, blendy,
  obudowy, blendę górną, łączenia blatów w narożnikach oraz rozkrój i odpad całego projektu (`ProjectCostBreakdown`).
- Koszty szafek w umiejscowieniach pochodzą z kalkulacji projektu (rozkrój i odpad liczone dla całego projektu).
- Pozycje poza szafkami: `kitchen_project.extra_cost_items_json` (changeset 55); w ofercie grupa „Blaty
  i wykończenia” w kompletach, ceny po narzutach sumują się z szafkami do „Sumy netto”.
- Usunięto `KitchenProjectService.calculateSingleCabinetPublic` (zastąpione kalkulacją projektu).

## v0.28.1 — 2026-10-02

### Oferta PDF (Faza 18.5)

- Nowy układ: nagłówek z datą i terminem ważności, klient i projekt w jednym pasie, zestawienie z „Razem netto”,
  podsumowanie ceny pod tabelą, warunki jako lista, miejsce na podpisy, stopka „Strona X z Y”.
- Kwoty w polskim formacie niezależnie od locale serwera (`OfferFormat`).
- Ceny szafek w ofercie zawierają narzuty i sumują się do „Sumy netto” (`OfferPriceAllocator`); wcześniej był to
  koszt netto szafki. Szafki o tej samej nazwie i różnej cenie to osobne wiersze.
- `OfferPdfSampleTest` generuje przykładowe oferty do przeglądu (`-Doffer.pdf.sampleDir`).

## v0.28.0 — 2026-10-02

### Kierunek słoja płyt

- Kierunek słoja frontów, boków i płyt poziomych (`FrontGrainDirectionEnum`, `SideGrainDirectionEnum`,
  `PanelGrainDirectionEnum`, każdy z `ANY`) w ustawieniach użytkownika i jako nadpisanie w projekcie
  (`grainDirections` w zapisie, odczycie i `calculate-all`); changeset 54.
- `GrainDirectionResolver`: projekt → ustawienia użytkownika → domyślne (fronty i boki wzdłuż wysokości, płyty
  poziome wzdłuż szerokości szafki). `BoardService` oznacza płyty `BoardDto.grainAxis`.
- Rozkrój układa wymiar wzdłuż słoja na długiej osi arkusza; `ANY` wolno obracać także przy ciągłości słoi.
- Kontrakty: `grainAxis` na każdej płycie.

## v0.27.4 — 2026-10-02

### Puszki zawiasów na froncie (Faza 18.4)

- `BoardDto.hingeCountPerPiece` i `hingeEdgeLengthMm` — liczba puszek w jednej sztuce frontu i długość krawędzi
  z puszkami (wysokość drzwi, szerokość klapy na klasycznych zawiasach). Ustawiane w `ComponentService` przy doborze
  zawiasów, serializowane tylko dla frontów z zawiasami, poza `equals`.
- Fixture'y kontraktowe `/kitchen/add` i `calculate-all`: nowe pola na frontach z zawiasami, bez innych zmian.

## v0.27.3 — 2026-10-02

### Wierność zapisu ustawień szafek

- `ProjectCabinetRequest.drawerLayoutType` i `drainerFrontType` są zapisywane w konfiguracji szafki, wracają
  w `CabinetPlacementResponse` (z `drawerCustomHeightsMm` dla CUSTOM) i trafiają do kalkulacji projektu.
- Starsze zapisy: lista frontów szuflad bez typu układu → CUSTOM, brak obu → EQUAL, brak frontu ociekacza → OPEN.
- Walidacja głębokości cargo: komentarz zamiast TODO — wariant DRAWERS dopuszcza płytszy korpus (od 300 mm).

## v0.27.2 — 2026-10-02

### Testy kontraktowe w UTF-8

- Testy kontraktowe `/kitchen/add` i `/kitchen/project/calculate-all` dekodują odpowiedź jako UTF-8; wcześniej
  `getContentAsString()` czytał ją jako ISO-8859-1 i 10 fixture'ów utrwaliło polskie teksty jako mojibake.
- `KitchenContractTestSupport` odrzuca odpowiedź ze znakami C1, więc tryb `contract.updateFixtures` nie zapisze
  ponownie błędnie zdekodowanego tekstu. Kod produkcyjny i kontrakt API bez zmian.

## v0.27.1 — 2026-10-02

### Nazwy szafek w projekcie

- `ProjectCabinetRequest.name` (opcjonalna, do 100 znaków) zapisywana w `configuration_json` szafki i zwracana
  w `CabinetPlacementResponse.name`; `cabinetId` pozostaje technicznym identyfikatorem frontu. Zapisy sprzed pola
  zwracają `name: null`. Bez zmiany schematu bazy.

## v0.27.0 — 2026-10-02

### Łączenie blatów w narożniku — Etapy 0–5

- Kontrakt: `CountertopRequest.cornerJoint { type: LYZWA | MITER_45 | ALUMINUM_STRIP, passThrough: AUTO | THIS_WALL |
  NEIGHBOR }` w konfiguracji blatu ściany bocznej narożnika, odczyt w `CountertopResponse.cornerJoint`;
  `CornerCountertopResponse.jointType` ma typ `CornerJointType`. Fallbacki (pole ściany B → starsza podpowiedź
  `WallConnectionRequest.cornerJointType` → łyżwa) rozstrzyga wyłącznie `CornerJointConfigResolver`.
- Geometria: blat przechodzący z wyboru użytkownika albo właściciel narożnika; przy `MITER_45` oba blaty dochodzą do
  ściany; ramię szafki L jest wirtualnym podparciem blatu ściany dostawionej (BE-27).
  `CountertopCalculationService.calculateCountertop(..., CountertopRunConstraints)` zastępuje przeciążenie z `RunTrim`;
  koniec przy złączu nie ma oklejania, a przebieg w całości pod blatem sąsiada oznacza brak blatu na ścianie.
- Wycena: changeset `51-countertop-corner-joints.sql` (łyżwa 150 zł, cięcie 45° 80 zł, listwa narożna 25 zł, listwa
  prosta 20 zł, śruba 3 zł); `CornerCountertopCalculationService` wycenia pracę przy złączu, śruby i listwę narożną,
  a `CountertopCalculationService` — śruby i listwy łączeń na długości.
- Ostrzeżenia: `CountertopJointValidator` dokłada do `layoutWarnings` `warning.countertop.joint.material.mismatch`
  (różny materiał, grubość albo kolor blatów łączonych w narożniku) i `warning.countertop.joint.depth.mismatch`
  (cięcie 45° przy różnych głębokościach); changeset `52-countertop-joint-warnings.sql` z tłumaczeniami PL/EN.
- Łyżwa z wcięciem: blat męski wchodzi za front blatu żeńskiego na `user_settings.countertop_lyzwa_recess_mm`
  (domyślnie 30 mm); zapas na docięcie `countertop_cut_allowance_mm` (domyślnie 0) wydłuża formatkę
  `CountertopSegmentResponse.cutLengthMm` w materiale i cięciu. Changeset `53-countertop-joint-settings.sql`,
  pola w `UserSettingsResponse` / `UpdateUserSettingsRequest` (opcjonalne w requeście).
- Kontrakty `calculate-all`: `cornerJoint: null`, `jointType: LYZWA`, blat nad ramieniem L w
  `l_shape_with_corner_cabinets`, koszt połączeń narożnych, blaty męskie przy łyżwie +30 mm i `cutLengthMm`.

## v0.26.0 — 2026-10-01

### Narożniki — Etap 6: blat i cokół w narożniku

- `CornerRunTrimResolver` (pakiet `kitchen/domain/project/corner`) wyznacza przycięcia przebiegów blatu i cokołu
  (`WallRunTrims`, `RunTrim`). W narożniku z połączeniem blat ściany-właściciela dochodzi do ściany, blat ściany
  dostawionej kończy się na krawędzi blatu właściciela, a cokoły spotykają się w płaszczyznach cokołów (zasięg szafki −
  cofnięcie cokołu). Kwadrat narożny jest liczony raz.
- Przeciążenia `CountertopCalculationService.calculateCountertop(..., RunTrim)` i
  `PlinthCalculationService.calculatePlinth(..., RunTrim)`; wspólna reguła głębokości blatu `CountertopDepthResolver`.
- `CornerCountertopCalculationService` liczy tylko połączenie (bez materiału i bez cennika);
  `CornerCountertopResponse.ownerWallIndex` — ściana-właściciel albo `null`, gdy blaty się nie łączą (wymiary i koszt 0).
- Kontrakty `calculate-all`: zmienione wyceny `l_shape_basic`, `l_shape_with_corner_cabinets`,
  `l_shape_corner_warnings` i `u_shape_right_corner`; nowe pole `ownerWallIndex`.

Weryfikacja: `mvn test` — 3862 testy, 0 failures, 0 errors.

## v0.25.0 — 2026-10-01

### Narożniki — Etap 3: walidacja kolizji między ścianami

- `CrossWallPlacementValidator` (pakiet `kitchen/domain/project/corner`) działa w `POST /kitchen/project/calculate-all`
  oraz przy tworzeniu i aktualizacji projektu. Kolizja szafek z dwóch ścian w narożniku
  (`ex.cabinets.overlap.cross.wall`) i dwie szafki narożne w jednym narożniku (`ex.corner.cabinet.duplicate`) zwracają
  `VALIDATION_ERROR` (HTTP 400) z argumentami `cabinetId1`, `wallType1`, `cabinetId2`, `wallType2`, `level`.
- `MultiWallCalculateResponse.layoutWarnings` (`LayoutWarningResponse { code, arguments }`) przenosi ostrzeżenia
  `warning.corner.*`; null, gdy brak.
- `calculateMultiWall` waliduje najpierw każdą ścianę, potem narożniki, a dopiero później liczy szafki.
- Changeset `49-corner-cross-wall-codes.sql`: tłumaczenia PL/EN kodów narożników i brakujących `ex.wall.connection.*`.
- Kontrakty `calculate-all`: nowe przypadki `l_shape_corner_warnings`, `u_shape_right_corner`, `l_shape_cross_wall_overlap`.

Weryfikacja: `mvn test` — 3851 testów, 0 failures, 0 errors; `mvn verify -Pdb-migration-local` — 4/4 PASS.

## v0.24.1 — 2026-10-01

### Narożniki — Etap 1: rdzeń geometrii narożnika

- Pakiet `kitchen/domain/project/corner` dostał czyste klasy geometrii: `CornerLevel`, `CornerGeometrySettings`
  (fallbacki: front 18 mm, luz narożny = `defaultFillerWidthMm`, domyślnie 50 mm), `CornerReachResolver`,
  `CornerRect`, `CornerFootprint`, `CornerFootprintFactory`, `CornerOwnershipResolver` i `CornerIssueDetector` z
  kodami `CornerIssueCodes`. Detektor zgłasza błędy `ex.cabinets.overlap.cross.wall` i
  `ex.corner.cabinet.duplicate` oraz ostrzeżenia `warning.corner.*`. Klasy nie są jeszcze podpięte do kalkulacji ani
  zapisu (Etap 3).
- Szerokość obudowy bocznej wzdłuż ściany liczy wspólna reguła `EnclosureOuterWidth`; `EnclosureCalculationService`
  deleguje do niej bez zmiany wyniku.

Weryfikacja: `mvn test` — 3839 testów, 0 failures, 0 errors.

## v0.24.0 — 2026-09-30

### Narożniki — Etap 0: strefa górnego narożnika i topologia ścian

- Nowy `KitchenCabinetZoneResolver` wyznacza strefę szafki projektu (`BOTTOM`/`TOP`/`FULL`) oraz wymaganie blatu
  i cokołu z szafki, a nie z samego `KitchenCabinetTypeEnum`. Górna szafka narożna (`CORNER_CABINET` +
  `cornerRequest.upperCabinet`) jest teraz szafką wiszącą w `PlacementValidator` (kolizje z `UPPER_*`, kotwice
  słupków, odstęp roboczy, zakaz na wyspie), `CabinetPositionCalculator`, `CountertopCalculationService`,
  `PlinthCalculationService`, `UpperFillerCalculationService` i `EnclosureCalculationService`. Ściana z samą górną
  szafką narożną nie dostaje już blatu, cokołu ani nóżek.
- Nowy pakiet `kitchen/domain/project/corner`: `WallTopologyResolver` wyznacza narożniki projektu z typów ścian
  (`MAIN.START ↔ LEFT.END`, `MAIN.END ↔ RIGHT.START`; bez MAIN — `CORNER_LEFT`/`CORNER_RIGHT`). Blaty narożne są
  liczone dla narożników z topologii, także gdy request nie zawiera `connections` lub ściany wróciły posortowane po
  typie. `connections` są podpowiedzią `cornerJointType`; ich walidacja strukturalna pozostaje bez zmian.

Weryfikacja: `mvn test` — 3800 testów, 0 failures, 0 errors; fixture'y kontraktowe `calculate-all` bez zmian.

## v0.23.9 — 2026-07-05

### CR-fix walidacji segmentów słupka

- `TallCabinetKitchenCabinetValidator` zwraca teraz kody `ex.*|key=value` zamiast angielskiej prozy przed `|`.
- Wszystkie dynamiczne wartości segmentów są argumentami błędu: m.in. `segmentNumber`, `actual`, `expected`,
  `min`, `max`, `segmentType`, `frontType`, `requiredSlot`.
- Dodano tłumaczenia PL/EN w changesecie `42-tall-cabinet-error-codes.sql` oraz fallbacki EN w
  `ErrorMessageCatalog`.
- Testy walidatora słupka sprawdzają kody i argumenty, a `GeneralRestExceptionHandlerTest` potwierdza, że argumenty
  z formatu pipe trafiają do odpowiedzi JSON.

Weryfikacja: `TallCabinetKitchenCabinetValidatorTest,GeneralRestExceptionHandlerTest` — 100 PASS.

## v0.23.8 — 2026-06-20

### Domknięcie TODO BE-18 — PricingBreakdown jako źródło danych PDF

- zweryfikowano istniejący przepływ `ProjectPricingService.getBreakdown()` → `OfferContext.pricing` →
  `OfferPdfService`,
- `PricingBreakdownResponse` jest kanonicznym źródłem subtotalu, rabatu, nadpisania ceny, ceny końcowej i notatek
  renderowanych w ofercie PDF,
- nieaktualny TODO w DTO zastąpiono opisem rzeczywistego kontraktu,
- dodano test z `ArgumentCaptor<OfferContext>`, który chroni przekazanie aktualnego breakdown do generatora PDF.

Weryfikacja: `3249` testów Java PASS.

## v0.23.7 — 2026-06-11

### Hardening profilu `db-migration-local` — koniec z hasłem w `pom.xml`

Przegląd kodu wskazał, że profil migracyjny trzymał login/hasło testowej bazy jako jawne wartości w `pom.xml`
(`db.migration.local.username=postgres`, `db.migration.local.password=root`). Mimo że to lokalna, jednorazowa baza
nieprodukcyjna, jawny credential w build-config to zbędny zapach.

- usunięte z `pom.xml` jawne `db.migration.local.username` / `db.migration.local.password` (zostały tylko
  niewrażliwe URL-e połączenia),
- `LiquibaseMigrationTestSupport` rozwiązuje teraz login/hasło w kolejności: system property
  (`-Ddb.migration.local.username/password`) → zmienna środowiskowa (`DB_MIGRATION_LOCAL_USERNAME` /
  `DB_MIGRATION_LOCAL_PASSWORD`) → udokumentowany lokalny fallback dev (`postgres`/`root`),
- nierozwinięte placeholdery Mavena (`${...}`) i wartości puste są traktowane jak „brak" → fallback nadal działa,
- zero-config `mvn verify -Pdb-migration-local` działa bez zmian; CI / inne środowiska mogą nadpisać dane przez env.

Uwaga z przeglądu o brakujących wersjach `org.testcontainers:*` została zweryfikowana jako **nie-problem**: wersje są
zarządzane przez BOM `spring-boot-starter-parent:3.3.5` (ręczne przypięcie byłoby gorsze — ryzyko rozjazdu z wersją
testowaną przez Spring Boot). Bez zmian.

## v0.23.6 — 2026-06-11

### Osobny profil testów migracji Liquibase

Dodany został mały, odseparowany lane testowy dla budowania bazy danych z changelogów Liquibase.

- nowe zależności testowe: `org.testcontainers:junit-jupiter`, `org.testcontainers:postgresql`
- nowy profil Maven: `db-migration`
- nowa komenda: `cd furniture-api && mvn verify -Pdb-migration`
- zwykłe `mvn test` pozostaje szybkie i nie uruchamia testów bazy
- profil `db-migration` wyłącza unit testy (`skip.unit.tests=true`) i odpala tylko failsafe `*IT`
- nowe testy:
  - `LiquibaseMigrationSmokeTest` — czy czysta baza PostgreSQL składa się z pełnego changelogu i zawiera wpis `DATABASECHANGELOG` dla changesetu `40`
  - `LiquibaseSeedSanityTest` — czy krytyczne seedy katalogowe (Aventos `component_variant`, `translation`, `price_entry`) oraz sekwencje po explicit-id insertach są poprawne

Na tej maszynie walidacja profilu zakończyła się sukcesem, ale same IT zostały `skipped`, bo lokalnie nie ma aktywnego środowiska Docker/Testcontainers.

### Lokalny profil migracji bez Dockera

Dodany został drugi wariant uruchamiania tych samych testów: `db-migration-local`.

- komenda: `cd furniture-api && mvn verify -Pdb-migration-local`
- backend używa lokalnego PostgreSQL zamiast Testcontainers
- domyślna baza testowa: `furnitio_db-migration`
- profil sam:
  - tworzy bazę, jeśli nie istnieje,
  - resetuje schema `public`,
  - odpala te same 2 klasy IT

Weryfikacja lokalna: `3 tests, 0 failures`.

## v0.23.5 — 2026-06-11

### Liquibase seed dla katalogu Blum Aventos

Dodany changeset `40-aventos-component-catalog.sql`, który domyka brakujący seed DB dla realnego doboru
`UPPER_LIFT_UP`.

- nowe `component_variant` dla:
  - `AVENTOS_HK_TOP` (`22K2300`, `22K2500`, `22K2700`, `22K2900`)
  - `AVENTOS_HK_S` (`20K2B00.06`, `20K2B00T06`, `20K2C00.06`, `20K2C00T06`, `20K2E00.06`, `20K2E00T06`)
  - `AVENTOS_HF_TOP` (`22F2201`, `22F2501`, `22F2801`)
  - ramion HF top (`22F3201`, `22F3501`, `22F3901`)
  - zawiasow HF top (`BLUM_CLIP_TOP_120`, `BLUM_CENTER_FINGER_SAFETY`)
- nowe wpisy `translation` PL/EN dla wszystkich powyzszych SKU
- nowe `price_entry` z placeholderowa cena `0.00 PLN`

To zamyka luke techniczna po wdrozeniu logiki Aventos: aplikacja ma juz nie tylko silnik doboru, ale tez wpisy
katalogowe i tlumaczenia potrzebne do poprawnego renderu BOM. Otwarty temat biznesowy: podmiana placeholderowych cen
na realny cennik.

## v0.23.4 — 2026-06-11

### CR-fix (Codex review) — 4 domknięcia po realnym doborze Aventos (komentarz + 3 testy)

Kolejny przegląd Codex wskazał 1 nieaktualny komentarz produkcyjny i 3 luki pokrycia. Naprawione; **NIE commitowano**.

- **[P3] Nieaktualny komentarz (FE)**: w `cabinet-form.component.ts` komentarz nad `liftMechanismTypes` mówił, że
  warianty HK są „w przygotowaniu", choć produkcja + testy realnie je wspierają. Skorygowany na opis realnego doboru
  Blum Aventos (HK top / HK-S / HF top).
- **[P2] Brak e2e dla `AVENTOS_HF_TOP` z opt-in trzeciego mechanizmu (BE)**: produkcja wspiera trzeci mechanizm także
  dla HF top (`AventosCatalog` HF_TOP `supportsThirdMechanism=true`), ale e2e przez realny `ComponentService` istniał
  tylko dla HK-S. Dodana para w `ComponentServiceTest$LiftMechanismEndToEnd`: ciężki front HF top z
  `allowThirdLiftMechanism=false` → **422** (`ex.lift.aventos.not.compatible`, `mechanism=AVENTOS_HF_TOP`); z `=true` →
  przechodzi i emituje **osobny** wiersz BOM trzeciego mechanizmu (ten sam SKU `22F2801`,
  `additionalInfo=[THIRD_MECHANISM_NOTE]`, qty=1). Filtr po modelu SKU mechanizmu (nie po kategorii LIFT — HF top
  emituje też ramię jako LIFT). `AventosHfTopLiftMechanismStrategy` dopięty do realnego `LiftMechanismResolver` w teście.
- **[P3] Brak FE DOM-testu widoczności checkboxa dla `AVENTOS_HF_TOP`**: dodany test w `cabinet-form.component.spec.ts`
  potwierdza, że checkbox „Zezwól na trzeci mechanizm Aventos" jest renderowany (zakładka „Opcje") i
  `visibility.allowThirdLiftMechanism=true` dla HF top — zabezpieczenie przed regresją „HF top znika z UI".
- **[P3] Brak FE testu sanityzacji zapisanego `AVENTOS_HK_TOP + allowThirdLiftMechanism=true`**: warstwa stanu celowo
  zachowuje surowy zapisany opt-in, a komponent zeruje go przy odświeżeniu widoczności. Dodany test (UI-level)
  dowodzi, że formularz ukrywa checkbox, zeruje kontrolkę (`allowThirdLiftMechanism=false`) i nie przepuszcza martwego
  opt-inu dla mechanizmu, który go nie wspiera (HK top `supportsThirdMechanism=false`).

Testy: **3215 PASS** (3213 + 2) na BE, **604 SUCCESS** (602 + 2) na FE. `ng build` SUCCESS.

## v0.23.3 — 2026-06-11

### Testy domykające CR-fix Aventos (round-trip + end-to-end + patch FE) — bez zmian produkcyjnych

Domknięcie pokrycia testowego dwóch znalezisk Codex z v0.23.2 ([P1] martwa ścieżka „trzeciego mechanizmu",
[P3] widoczność checkboxa tylko dla HK-S / HF top). **Pliki produkcyjne NIETKNIĘTE** — testy potwierdzają istniejące
zachowanie; **NIE commitowano**.

- **Round-trip persystencji (BE)**: zapis i odczyt `liftMechanismType` + `allowThirdLiftMechanism` przez
  `configuration_json` (`KitchenProjectManagementService` / `KitchenProjectService`) — flaga `allowThirdLiftMechanism`
  i typ mechanizmu wracają z bazy bez utraty.
- **End-to-end przez realny `ComponentService` (BE)**: front HK-S zbyt ciężki dla pary mechanizmów →
  `allowThirdLiftMechanism=false` kończy się **422** (`ex.lift.aventos.not.compatible`), a `=true` przechodzi i emituje
  **osobny** wiersz BOM trzeciego mechanizmu (`LiftComponent` z `additionalInfo=[THIRD_MECHANISM_NOTE]`, ten sam SKU,
  qty = `frontQuantity()`) — dowód, że opt-in faktycznie uruchamia ścieżkę `effectiveLf = LF / 1.5`.
- **Patch / render FE**: `cabinet-form-editing.service.spec.ts` (+2 — restore `liftMechanismType`/`allowThirdLiftMechanism`
  dla HK-S, fallback legacy → `GAS_GTV`/`false`), `cabinet-form.component.spec.ts` (+4 — checkbox „Zezwól na trzeci
  mechanizm Aventos" ukryty dla `GAS_GTV`/`AVENTOS_HK_TOP`, widoczny dla `AVENTOS_HK_S`; sekcja „Mechanizm podnosnika"
  renderowana na zakładce „Opcje"), skorygowany `upper-lift-up-cabinet-preparer.spec.ts` (domyślny `GAS_GTV` →
  `visibility.allowThirdLiftMechanism=false`).

Testy: **3213 PASS** (3208 + 5) na BE, **602 SUCCESS** (596 + 6) na FE. `ng build` SUCCESS.

## v0.23.2 — 2026-06-11

### CR-fix (Codex review) — 2 znaleziska po CR realnego doboru Aventos

Drugi przegląd Codex wskazał 2 usterki (P1 + P2). Naprawione + dopisane UT brzegowe; **NIE commitowano**.

- **[P1] Martwa ścieżka „trzeciego mechanizmu"**: `AventosLiftCalculator` wspiera `allowThirdMechanism`
  (`effectiveLf = LF / 1.5` gdy mechanizm `supportsThirdMechanism()` — realnie HK-S / HF top), ale
  `ComponentService.buildLiftInput` hardkodował `allowThirdMechanism(false)`, więc każdy front zbyt ciężki dla
  pojedynczej pary mechanizmów zawsze kończył się **422** — ścieżka trzeciego mechanizmu była nieosiągalna. Fix:
  nowe **opt-in** pole `allowThirdLiftMechanism` (domyślnie `false` → zachowane dotychczasowe 422; `true` → dobór
  próbuje trzeciego mechanizmu). Przewleczone pełnym round-tripem FE↔BE: `CabinetRequest`, `ProjectCabinetRequest`,
  `CabinetPlacementResponse` + mapowanie w `KitchenProjectService` / `KitchenProjectManagementService` (persystuje
  w `configuration_json` — bez migracji DB). Flaga **nie zmienia liczby sztuk w BOM** (qty = `frontQuantity()`),
  wpływa wyłącznie na akceptację frontu i `effectiveLf` doboru → opt-in jest uczciwy. UI: checkbox
  „Zezwól na trzeci mechanizm Aventos" (`visibility.allowThirdLiftMechanism`, tylko `UPPER_LIFT_UP`).
- **[P2] HK top traktowany jako Tip-On**: `AventosCatalog` miał `supportsTipOn = true` dla `HK_TOP`, mimo że V2A
  ogranicza Tip-On do HK-S. Zmienione na `false` (wszystkie warianty `HK_TOP` mają `tipOnSku = null`), więc front
  push-to-open na HK top dostaje standardowy SKU zamiast wariantu `…T06`.

Testy edge-case (pozytywne i negatywne): **3208 PASS** (3203 + 5): `AventosLiftCalculatorTest` (+2 — over-max front
uratowany trzecim mechanizmem przy `allowThirdMechanism(true)`, HK top nigdy Tip-On mimo `preferTipOn(true)`),
`ComponentServiceTest` (+2 `ArgumentCaptor` — domyślnie `allowThirdMechanism=false`, przekazanie `true` przy opt-in),
`AventosHkLiftMechanismStrategyTest` (+1 — HK top push-to-open → model bez `…T06`). Frontend **596 SUCCESS**
(593 + 3 — `upper-lift-up-request-mapper`/`upper-lift-up-cabinet-preparer` round-trip `allowThirdLiftMechanism`,
factory). `ng build` SUCCESS.

## v0.23.1 — 2026-06-11

### CR-fix (Codex review) — realny dobór Blum Aventos `UPPER_LIFT_UP` (5 znalezisk)

Przegląd Codex wskazał 5 usterek (4×P1, 1×P3) po wdrożeniu realnego silnika doboru. Wszystkie naprawione; **NIE
commitowano**.

- **[P1 #1] Niespójność zakresu FE↔BE**: walidator BE poszerzono do `H 180–1200`, ale FE trzymał sztywne `300–600`
  (`kitchen-cabinet-constants.ts`), blokując poprawne fronty Aventos HF. FE zsynchronizowany do `H 180–1200`
  (mechanizm-agnostyczna suma zakresów; źródłem prawdy pozostaje BE).
- **[P1 #2] Błędna głębokość wewnętrzna**: `ComponentService.buildLiftInput` podawał zewnętrzny `cabinetRequest.getDepth()`
  jako `internalDepthMm`, fałszywie przepuszczając walidację minimalnej `LT`. Teraz liczy kanoniczną głębokość
  z formuły typu szafki (`cabinetType.createCalculator(dimSettings).internalDepth(request)`, null-safe fallback do
  `getDepth()`).
- **[P1 #3] Błędny Tip-On HK-S**: `handleWeightKg(0.0)` zawsze przepuszczał front jako bezuchwytowy → wariant `…T06`
  nawet dla frontu z uchwytem. Tip-On sterowany teraz **wyłącznie** jawnym push-to-open: `resolvePreferTipOn`
  (`openingType==CLICK`) + `resolveHandleWeightKg` (`HANDLE→0.1 kg`, reszta `0.0`). `AventosLiftCalculator` odcięty
  od `handleWeightKg==0` — `MILLED` (uchwyt-wgłębienie) nie jest już traktowany jako Tip-On.
- **[P1 #4] HF top jako „production-ready"**: HF V1 liczy fronty symetryczne (1 płyta = łączna waga 2 skrzydeł).
  Uproszczenie opisane uczciwie w UI (label + hint) zamiast ryzykownego splitu 2-frontowego BOM.
- **[P3] Nieaktualny hint formularza**: usunięto „Warianty Aventos HK są w przygotowaniu — wybór spowoduje błąd
  kalkulacji" (strategie są realne).

Testy edge-case (pozytywne i negatywne): **3203 PASS** (3197 + 6): Tip-On pozytyw/negatyw (handled vs handleless),
walidacja minimalnej `LT` (poniżej/na granicy), derywacja przez `ArgumentCaptor` (`internalDepthMm==280`,
`handleWeightKg==0.1` dla `HANDLE`, `preferTipOn==true` dla `CLICK`). Frontend **593 SUCCESS** (591 + 2, zakres
`H 180/1200`). `ng build` SUCCESS.

## v0.23.0 — 2026-06-10

### V2A `UPPER_LIFT_UP` — realny dobór Blum Aventos (HK top / HK-S / HF top)

Po dostarczeniu danych katalogowych (`_systems_doc/aventos_v1.md`) strażone stuby HK zostały zastąpione realnym
silnikiem doboru. **`AVENTOS_HK_XS` zastąpiony przez `AVENTOS_HK_S`**; dodano typ **`AVENTOS_HF_TOP`** (front
składany z 2 skrzydeł, jeden nad drugim). `LiftMechanismTypeEnum`: `GAS_GTV` (domyślny) | `AVENTOS_HK_TOP` |
`AVENTOS_HK_S` | `AVENTOS_HF_TOP`.

- **Silnik doboru** `AventosLiftCalculator` (czysta klasa `@Component`) + statyczny `AventosCatalog`, algorytm wg §5
  dokumentacji: waga frontu (gęstość MDF=760 / płyta=680, `frontWeightOverrideKg` wygrywa) → efektywna waga `FG`
  (HK: `front + 2×uchwyt`; HF: `front + uchwyt`) → `LF = KH × FG` → walidacja `KH`/`KB`/`LT` → wybór **mocniejszego**
  mechanizmu z nakładających się zakresów (najwyższy `minLF`) → ostrzeżenia graniczne 5% → opcjonalny trzeci
  mechanizm (`LF/1.5`) → Tip-On dla frontów bezuchwytowych (HK-S, SKU `…T06`). HF dodatkowo: **ramię** wg `KH`
  (SKU `22F3201/3501/3901`) + **zawiasy** `2/3/4` szt. wg `KB` (≥1200/1800) i `FG` (≥12/20).
- **Warstwa strategii**: `LiftMechanismResolver` zna teraz 4 strategie; strategie Aventos dziedziczą po wspólnej
  bazie `AbstractAventosLiftMechanismStrategy`, która mapuje `AventosSelectionResult` na komponenty BOM (mechanizm
  `LiftComponent` z `force=LF=…`; HF: + ramię `LIFT` + zawiasy `HINGE` CLIP top 120° / środkowy z zabezpieczeniem).
- **Niezgodna konfiguracja → HTTP 422**: `compatible=false` → `BaseCalculationException`
  (`ex.lift.aventos.not.compatible`, `userInputError=true`, argument `mechanism`). HK-S z `LF` ponad `hardMax 2215`
  jest **warning-only** (brak mechanizmu + ostrzeżenie → 422). Stary kod `ex.lift.mechanism.not.available` usunięty.
- **Kody modeli są, ceny NIE**: `AventosCatalog` niesie poprawne numery modeli/ramion, ale SKU nie są jeszcze
  zaszczepione w cenniku (`ComponentCatalogService.getVariant → Optional.empty`), więc komponenty mają poprawny
  model/ilość, ale **zerową cenę** (`translationKey=null`) do czasu dostarczenia SKU do bazy.
- **Walidator wymiarowy** `UpperLiftUpKitchenCabinetValidator` poszerzony: wysokość **180–1200 mm** (suma zakresów
  mechanizmów Aventos), mechanizm-agnostyczny — twarde limity per-mechanizm liczy warstwa strategii.
- **HF top V1**: fronty **symetryczne** (pojedyncza płyta `FRONT_NAME` reprezentuje łączną wagę dwóch skrzydeł).
  NIE wdrożono: trajektorii `HS`/`HL`, frontów asymetrycznych (`TKH`), `SERVO-DRIVE`, cen SKU Aventos.
- **`requiresClassicHinges()`**: GAS_GTV=true; AVENTOS_HK_TOP/HK_S/HF_TOP=false (montaż tylko na froncie).

### Testy

- Backend: **3197 PASS** (3179 + 18 net): nowy `AventosLiftCalculatorTest` (12 — waga MDF/płyta/override, `LF`,
  wybór mocniejszego, walidacja wymiaru, ostrzeżenie graniczne, HK-S Tip-On/trzeci mechanizm/over-max warning-only,
  HF ramię + 2/3/4 zawiasy), przepisany `AventosHkLiftMechanismStrategyTest` (HkTop/HkS/HfTop nested — realny
  kalkulator + mock `ComponentCatalogService`), zaktualizowane `ComponentServiceTest` (stub
  `calculateLift(LiftCalculationInput)`) + `UpperLiftUpKitchenCabinetValidatorTest` (H 180–1200).
- Frontend: **591 PASS** (0 net — `LIFT_MECHANISM_TYPES` zaktualizowane HK_XS→HK_S + nowy HF_TOP, specs
  przemianowane), `ng build` SUCCESS.

## v0.22.0 — 2026-06-08

### V2A `UPPER_LIFT_UP` — wybór mechanizmu podnośnika klapy (BE + FE)

Szafka otwierana do góry (`UPPER_LIFT_UP`, 1 klapa) dostaje wybór mechanizmu podnośnika przez nowe pole
`liftMechanismType` (`LiftMechanismTypeEnum`): `GAS_GTV` (domyślny) | `AVENTOS_HK_XS` | `AVENTOS_HK_TOP`.

- **Warstwa strategii** (`domain/component/lift/`): interfejs `LiftMechanismStrategy` (`type()`,
  `requiresClassicHinges()`, `calculateLift(frontWidthMm, frontHeightMm, context)`) + `LiftMechanismResolver`
  (EnumMap, wstrzykiwana `List<strategie>`, wykrywa duplikaty, null→`GAS_GTV`).
  - `GasGtvLiftMechanismStrategy` — deleguje do `GasLiftCalculator.calcGTV(...)`; macierz `gas_lift_matrix` BEZ zmian.
  - `AventosHkXsLiftMechanismStrategy` / `AventosHkTopLiftMechanismStrategy` — **strażone TODO-stuby**: rzucają
    `BaseCalculationException("ex.lift.mechanism.not.available", ..., {mechanism}, userInputError=true)` → **HTTP 422**
    (NIE 500, NIE zmyślony komponent), do czasu dostarczenia danych katalogowych Aventos HK.
- **`requiresClassicHinges()`**: GAS_GTV=true, AVENTOS_HK_XS=true, AVENTOS_HK_TOP=false (montaż tylko na froncie).
  `ComponentService` dolicza podnośnik per płyta `FRONT_NAME` i pomija zawiasy gdy `upwards && !requiresClassicHinges`.
- **Nowy kod błędu**: `ex.lift.mechanism.not.available` (HTTP 422, user-input error, argument `mechanism`).
- **Migracja legacy**: zapisany `UPPER_ONE_DOOR + isLiftUp=true` → `UPPER_LIFT_UP` + domyślny `GAS_GTV`.
- **Round-trip**: `liftMechanismType` w `CabinetRequest`/`ProjectCabinetRequest`/`CabinetPlacementResponse` (BE)
  oraz pełny tor FE (state factory, editing service, builder, request-mapper, select w formularzu).
- **Zakres V2A = tylko 1 klapa** (W 300–900, H 300–600, D 250–400, półki 0–4). NIE wdrożono: 2 klap, partycji,
  trajektorii HF/HS/HL, szerokości >900.
- **BLOCKER danych HK**: w DB/kodzie nie ma żadnych danych Aventos HK-XS/HK-top (macierz sił, kody modeli, ceny,
  reguły ilości, Tip-On). Warianty HK pozostają strzeżonymi 422 do czasu dostarczenia danych przez użytkownika.

### Testy

- Backend: **3179 PASS** (3148 + 16: `LiftMechanismTypeEnumTest` 3, `LiftMechanismResolverTest` 4,
  `GasGtvLiftMechanismStrategyTest` 3, `AventosHkLiftMechanismStrategyTest` 6).
- Frontend: **591 PASS** (576 + 15: `upper-lift-up-cabinet-preparer.spec.ts`, `upper-lift-up-request-mapper.spec.ts`,
  rozszerzony `kitchen-cabinet-state.factory.spec.ts`).

## v0.21.0 — 2026-06-05

### Ostrzeżenie o braku blendy bocznej dla szafek skrajnych (FE-only)

Nieblokujące ostrzeżenie w panelu informacyjnym widoku od frontu: gdy szafka skrajna na ścianie
styka się z boczną ścianą (odstęp < 50 mm) i nie ma obudowy bocznej (blendy), użytkownik dostaje
sugestię dodania blendy bocznej. To **nota pozycyjna**, NIE zmiana metody kalkulacji — formuły
szafek pozostają bez zmian.

- **Zakres**: dotyczy WSZYSTKICH szafek skrajnych (lewa i prawa krawędź ściany), nie tylko ślepego narożnika.
- **Frontend** (wzorzec `cooktopGapWarning`):
  - `kitchen-layout-metrics.ts`: `buildSideFillerWarning(selectedWall, spans, wallWidthMm)` → `{ sides, message } | null`,
    stała `SIDE_WALL_CLEARANCE_MM = 50`. Null dla ISLAND / pustego layoutu. Supresja boku przy istniejącej
    obudowie (`leftEnclosureType`/`rightEnclosureType` ≠ NONE) lub połączeniu ze ścianą (`CORNER_LEFT`/`CORNER_RIGHT`).
  - `kitchen-layout.component.ts`: `computed sideFillerWarning`.
  - `kitchen-layout-info-panel.component.ts/html`: `@Input sideFillerWarning` + ikona `straighten`.
  - `TODO(uklad-L-U)`: heurystyka krawędzi LEFT/RIGHT przy narożniku wewnętrznym uproszczona (docelowo
    wymaga świadomości `connections` układu L/U).
- **Backend**: NIETKNIĘTY (źródło prawdy formuł bez zmian) — **3110 testów Java PASS**.

### TODO: dokładane dno zewnętrzne (wycięcia CNC) — świadomie odłożone

Dodano `TODO(dno-zewnetrzne)` w dwóch miejscach na poczet przyszłej implementacji dokładanego dna
zewnętrznego („płyta dolna pod wieloma szafkami", książka Wasiak v.2.3 str. 185–186):

- `CornerBlindPanelFrontCalcStrategy.java` — wycięcie CNC **40×20 mm** we froncie ślepym (BLIND_PANEL).
- `BlindCornerFillerCalculator.java` — wycięcie CNC **20×20 mm** w blendzie narożnej (BLIND_FILLER_OUTER).

Dno zewnętrzne to element wielo-szafkowy (nie per-szafka), więc i tak wymaga osobnej iteracji (decyzja 7 Fazy 3).
Komentarze są tylko TODO — brak zmian logiki produkcyjnej.

### Testy

- Frontend: **546 PASS** (541 + 5 `kitchen-layout-metrics.spec.ts` dla `buildSideFillerWarning`).
- Backend: **3110 PASS** (bez zmian — edycje BE to wyłącznie komentarze TODO).

## v0.20.0 — 2026-06-03

### Wymiary książkowe wiszącego ślepego narożnika (upper BLIND_CORNER) — Faza 3 (książka Wasiak v.2.3)

Wiszący ślepy narożnik (`BLIND_CORNER`, Type B, upper) dostosowany do wymiarów i konstrukcji z książki.
Wcześniej wariant wiszący dziedziczył geometrię dolnego (depth 510, width 800–1200); teraz ma własne
ograniczenia i własny próg blendy. Zrealizowano 10 decyzji użytkownika.

#### Decyzje (1–10)
1. **Głębokość** wg książki: wiszący ślepy = **320 mm** (dolny pozostaje 510 mm).
2. **Szerokość** wg książki: **660–960 mm** (krok 1).
3. **Wysokość** wg książki: **300–1200 mm**.
4. **Półki**: zakres **0–4** (NIE książkowe 2–4 — świadoma decyzja).
5. **Zawiasy**: bez zmian — liczy istniejący algorytm.
6. **Wieniec górny** wg książki: pełny wieniec ×2 (NIE paski 100 mm). **Bez zmian w kodzie produkcyjnym** —
   `WreathCalculator` już generuje pełny wieniec ×2 dla wiszącego ślepego (`!isCornerLShaped() && !isCoveredWithCounterTop()`);
   dodano test regresyjny.
7. **„Dno LED"**: pominięte (roadmap).
8. **„Blenda narożna" próg** wg książki, identyczny dla dolnego i wiszącego:
   `min = Math.max(handle.fillerWidthMm, frontThickness)`. Bez wystającego uchwytu = grubość frontu (domyślnie 18 mm,
   materiałowy `frontBoardThickness` jako podłoga gdy większy); z wystającym uchwytem SCREWED = 50 mm.
   Nie zmienia auto-kalkulacji szerokości.
9. **„Osadzenia 20/40 min"**: pominięte.
10. **`isFrontExtended`**: zostaje (przedłużany front wiszącego).

#### Backend (źródło prawdy)
- `CornerCabinetKitchenCabinetValidator`: stałe `UPPER_BLIND_WIDTH_MIN=660/MAX=960`, `UPPER_BLIND_HEIGHT_MIN=300/MAX=1200`,
  `UPPER_BLIND_DEPTH=320`, `UPPER_BLIND_SHELF_MAX=4`, `UPPER_BLIND_FRONT_UCHYLNY_MIN=296`, `DEFAULT_FRONT_THICKNESS_MM=18`.
  Próg blendy: `minVisibleWidth = Math.max(handleType.getFillerWidthMm(), frontThicknessFloor)` (gated na `!= null`).
- `CornerCabinetKitchenCabinetPreparer`: `UPPER_DEPTH_TYPE_B = 320`; depth = `upperBlind ? 320 : 510`.
- Formuła `BlindCornerCabinetCalcFormula` **bez zmian**.

#### Frontend
- `UPPER_BLIND_CORNER_CONSTRAINTS` (`corner-cabinet.model.ts`): width 660–960, height 300–1200, depth 320,
  shelf 0–4, frontUchylny min 296.
- `corner-cabinet-validator.ts`: `resolveBlindPanelMinWidth` = `Math.max(handleFloor, frontThicknessFloor≥18)`;
  `validateTypeB`/`getDimensionErrors` wybierają `UPPER_BLIND_CORNER_CONSTRAINTS` dla upperBlind.
- `corner-cabinet-preparer.ts`: upper-blind depth 320, default width 800.

#### Testy
- Backend **3110 PASS** (3068 + 42): `WreathCalculatorLShapeTest$BlindCornerWreathTests` (wieniec górny),
  `CornerCabinetKitchenCabinetValidatorTest$TypeBUpperBlindDimensionTests` + przepisany `TypeBBlindPanelVisibleWidthTests`,
  `CornerCabinetKitchenCabinetPreparerTest$TypeBUpperConfigTests` (depth 320/510).
- Frontend **541 PASS** (522 + 19): `corner-cabinet-validator.spec.ts` (blenda book-floor, wymiary upper),
  `corner-cabinet-preparer.spec.ts` (depth 320/510), `corner-form.component.spec.ts`. `ng build` SUCCESS.

## v0.19.0 — 2026-06-02

### Wiszący ślepy narożnik (upper BLIND_CORNER) — Faza 2, end-to-end

Ślepy narożnik (mechanizm `BLIND_CORNER`, Type B) zyskał wariant wiszący. Zasada tworzenia jest **identyczna
jak w wersji dolnej** (depth 510 mm, width 800–1200 mm, te same płyty i formuła `BlindCornerCabinetCalcFormula`);
różnice: (1) brak nóżek / blatu — montaż wiszący na szynie, (2) wszystkie opcje szafki wiszącej typu „przedłużany
front" (pozycjonowanie `RELATIVE_TO_CEILING`/`RELATIVE_TO_COUNTERTOP` + `isFrontExtended`). Magic Corner / Le Mans
pozostają wyłącznie dolne (nie mają wariantu wiszącego).

#### Backend (źródło prawdy)
- `CornerMechanismTypeEnum.isAllowedForUpperCabinet()` = `FIXED_SHELVES || NONE || BLIND_CORNER`.
- `CornerCabinetKitchenCabinetValidator#validateTypeB` dopuszcza `isUpperCabinet()` tylko dla `BLIND_CORNER`
  (Magic/Le Mans upper → `MSG_TYPE_B_UPPER_NOT_ALLOWED`).
- `CornerCabinetKitchenCabinetPreparer#prepareTypeB`: `upperBlind` →
  `setHanging(true)/setHangingOnRail(true)/setStandingOnFeet(false)/setCoveredWithCounterTop(false)`; nie-BLIND upper
  koercowany do `setUpperCabinet(false)`. `prepare()` ustawia `setFrontExtended(upperBlind && req.frontExtended)`.
- Formuła `BlindCornerCabinetCalcFormula` **bez zmian** — `frontHeight` już dolicza przedłużany front przy
  `isHanging && isFrontExtended`, a logika tylnego HDF kluczuje na `isHangingOnRail`.

#### Frontend
- `UPPER_CORNER_MECHANISMS = [FIXED_SHELVES, BLIND_CORNER]`.
- `corner-cabinet-preparer.ts`: koercja Magic/Le Mans → FIXED_SHELVES gdy `wantsUpper`; widoczność opcji wiszących
  (`positioningMode/gapFromCountertopMm/gapFromAnchorMm/extendedFront`, `blockUpperAbove=!upperBlind`).
- `corner-cabinet-request-mapper.ts#mapTypeB`: `isUpper = BLIND_CORNER && isUpperCorner` →
  `upperCabinet/isHanging/isHangingOnRail=true`, `isStandingOnFeet/isCoveredWithCounterTop=false`,
  `isFrontExtended = isUpper ? form.isFrontExtended : false`.
- `corner-form.component.ts#onCornerTypeChange`: dla Type B odświeża listę mechanizmów wg montażu
  (`mechanismCards` → `[BLIND_CORNER]` dla upper). `cabinet-form.component.ts#refreshCornerHangingVisibility`
  reaktywnie aktualizuje widoczność przy zmianie mechanizmu.

#### Testy
- Backend **3068 PASS** (3061 + 7): `CornerCabinetKitchenCabinetValidatorTest$TypeBUpperEligibilityTests`,
  `CornerCabinetKitchenCabinetPreparerTest$TypeBUpperConfigTests`.
- Frontend **522 PASS** (516 + 6): `corner-cabinet-preparer/-request-mapper/-validator.spec.ts`,
  `corner-form.component.spec.ts`. `ng build` SUCCESS.

## v0.18.7 — 2026-06-01

### Poprawki wizualne formularza narożnika (4 uwagi, FE)

Drobne korekty prezentacji formularza szafki narożnej po przeglądzie wizualnym. Czysto FE —
domena/walidacja/model bez zmian, backend nietknięty (3061 Java PASS).

- **① → ② filtr rodziny**: karty „System organizacji" (krok ②) ograniczone wyłącznie do mechanizmów
  dedykowanych wybranej rodzinie narożnika (krok ①). Getter `mechanismCards` filtruje
  `availableCornerMechanisms` po `isBlindType(value) === isCornerTypeB` (L-kształt → FIXED_SHELVES /
  CAROUSEL_270 / CAROUSEL_360; ślepy → BLIND_CORNER / Magic Comfort+Standard / Le Mans I+II).
  `availableCornerMechanisms` celowo zostaje pełną listą (dropdown nigdy pusty) — filtr tylko w prezentacji.
- **④ dwie kolumny**: sekcja „Konstrukcja" — `cornerOpeningType` + `wreathConstructionType` + „Liczba półek"
  scalone w jeden `.form-row` (flex two-column) zamiast osobnych wierszy jednopolowych.
- **Sticky podgląd nie zasłania nagłówka**: `.corner-preview-sticky` z-index 6→1 i `top` 0→40px, dzięki
  czemu podgląd parkuje pod nagłówkiem panelu „Dodaj/Edytuj szafkę" (sticky, z-index 2, min-height 40px),
  zamiast go zasłaniać przy przewijaniu.
- **Usunięty `<app-corner-preview>`** z zakładki „Opcje" (`cabinet-form.component.html`) + nieużywany
  import i wpis w `imports` w `cabinet-form.component.ts`.

#### Pliki
- `corner-form.component.ts` (filtr `mechanismCards`), `corner-form.component.html` (two-column krok ④),
  `corner-form.component.css` (`.corner-preview-sticky` z-index/top), `cabinet-form.component.html` +
  `cabinet-form.component.ts` (usunięcie corner-preview), `corner-form.component.spec.ts` (+2 testy filtra
  rodziny ②, -1 stary test count-parity).

#### Testy
- Frontend: **491 PASS** (490 → +1 net). Backend nietknięty: **3061 Java PASS**. `ng build` SUCCESS.

## v0.18.6 — 2026-05-31

### Redesign layoutu zakładki „Podstawowe" formularza narożnika (handoff variant A „Prowadzony", FE)

Przeprojektowanie prezentacji zakładki „Podstawowe" sekcji szafki narożnej wg materiałów handoff
(prototyp HTML „variant A · Prowadzony" + spec MD). Czysty refactor prezentacji — zakładki
„Pozycja"/„Opcje" oraz logika domenowa (model, formuły, constraints, walidacja) bez zmian.
Backend nietknięty.

#### Nowy układ „prowadzony" (Definition of Done)
- Sticky podgląd schematyczny (widok z góry) — SVG `viewBox 0 0 220 160`, proporcjonalny (`clampMap`),
  L-kształt (polygon + 2 ramiona + glif mechanizmu) lub ślepy korpus (front uchylny + ślepa część +
  pasek blendy + oś zawiasu z mirrorem `handedness`). Stopka: skrót mechanizmu + nazwa + wymiary.
- ① Karty rodziny: „L-kształt" vs „Ślepy narożnik" (`selectFamily` → FIXED_SHELVES / BLIND_CORNER).
- ② Radio-karty mechanizmów (`mechanismCards` z `availableCornerMechanisms` + `CORNER_MECHANISM_META`:
  skrót mono, glif półki/karuzela/fasolka, opis), `selectMechanism` patchuje `cornerMechanism`.
- ③ Wymiary: wbudowany `<app-corner-dimensions>` (przeniesiony z parenta — koniec duplikatu).
- ④ Konstrukcja: zachowane selecty `cornerOpeningType` / `wreathConstructionType`, liczba półek,
  front uchylny + typ uchwytu.
- ▸ Collapse „Zaawansowane": parametry systemowe (Magic/Le Mans) + split FS1/FS2; auto-rozwijany,
  gdy aktywne ostrzeżenie pola zaawansowanego (kąt poza zakresem / FS1 ≥ front).
- Paski ostrzeżeń inline (`cornerWarnings`) — mirror walidatora: front uchylny < min systemu,
  kąt otwarcia poza zakresem, FS1 ≥ front uchylny. Sam disable „Dodaj szafkę" bez zmian.

#### Pliki
- `corner-form.component.ts` — gettery prezentacyjne (rodzina/karty/podgląd/zaawansowane/ostrzeżenia),
  `corner-form.component.html` — pełny rewrite na guided layout, `corner-form.component.css` — tokeny +
  style kart/podglądu/kroków/collapse. Parent `cabinet-form.component.{ts,html}` — usunięty samodzielny
  `<app-corner-dimensions>` i jego import (teraz w kroku ③).

#### Testy
- +11 `corner-form.component.spec.ts` (karty rodziny i mechanizmów, selectFamily L↔BLIND, selectMechanism,
  ostrzeżenia inline front/kąt/FS1 + render `.corner-warning-bar`). **490 Angular PASS** (479 + 11),
  `ng build` SUCCESS. Backend: **3061 Java PASS** (bez zmian).

## v0.18.4 — 2026-05-30

### Domyślne parametry systemowe narożnika Type B + ujednolicenie stylów zakładki „Podstawowe" (FE)

Dwuczęściowe zgłoszenie użytkownika: (A) dodać domyślne wartości dla każdego typu mechanizmu narożnika
zgodne z zakresami walidacji, (B) poprawić rozjechane style (różne czcionki, przesunięte inputy/labelki)
w sekcji „Dodaj szafkę" → „Podstawowe" dla szafki narożnej.

#### A — Domyślne parametry systemowe (Magic Corner / Le Mans)
- `corner-cabinet.model.ts`: nowy helper `defaultCornerSystemParams(mechanism)` zwracający domyślne
  `systemLine` / `openingAngleDeg` / `frontThicknessMm` zgodne z walidacją per-system:
  - Le Mans I/II → `{ line: null, angle: 90, thickness: 18 }` (≥85° wymagane, 16–19mm)
  - Magic Comfort → `{ line: LINE_450, angle: 90, thickness: 18 }` (≤90°, min. LINE_450)
  - Magic Standard → `{ line: LINE_400, angle: 75, thickness: 18 }` (≤75°, od LINE_400)
  - oraz `isCornerOpeningAngleValid(mechanism, angle)` (mirror walidacji kąta na FE).
- `corner-form.component.ts`: `onCornerMechanismChange` wstawia domyślne przez `applySystemParamDefaults()`
  — tylko dla pól pustych lub niespełniających zakresów nowego systemu. Dzięki temu:
  nowa szafka dostaje od razu poprawny zestaw; w trybie edycji zapisane (i poprawne) wartości nie są
  nadpisywane; przy zmianie Comfort(90)→Standard kąt poza zakresem (maks. 75) jest korygowany.

#### B — Style zakładki „Podstawowe"
- `cabinet-form.component.css`: `.form-label` ujednolicone z `app-form-field` (11px/600,
  `--text-secondary`, letter-spacing 0.3px) — koniec z dwiema różnymi typografiami labelek.
- `shared/section-base.css`: `.form-row` gap 12px→10px (parytet z `cabinet-form.component.css`),
  żeby wiersze sub-komponentów narożnika równały się ze standardowymi wymiarami.
- `corner-dimensions.component.css` + `corner-form.component.css`: pojedyncze pole w wierszu
  (`:only-child`) ograniczone do `calc(50% - 5px)` — „Szerokość A" (Type B) i pola jednokolumnowe
  nie rozciągają się już na całą szerokość. Zmiana zakresowana wyłącznie do sub-komponentów narożnika.

#### Testy
- `corner-form.component.spec.ts` (+6): domyślne Magic Comfort (LINE_450/90/18), Magic Standard (LINE_400/75/18),
  Le Mans (90/18, line null), korekta kąta Comfort(90)→Standard(75), zachowanie kąta 100° w trybie edycji
  (LE_MANS_II), czyszczenie parametrów przy powrocie do BLIND_CORNER.
- Frontend: **474 PASS** (468 + 6). `ng build` SUCCESS. Backend: **3061 PASS** (nietknięty).

## v0.18.3 — 2026-05-30

### Naprawa zablokowanego przycisku „Dodaj szafkę" dla narożnika + komunikat o powodzie (FE)

Zgłoszenie użytkownika: przy dodawaniu szafki narożnej przycisk „Dodaj szafkę" był na stałe zablokowany,
bez żadnego widocznego powodu.

#### Root cause
Po przełączeniu z typu standardowego (np. `BASE_ONE_DOOR`, `width` max=600) na `CORNER_CABINET` ukryte, ale
wciąż `enabled` pole `width` zachowywało walidatory poprzedniego typu. Preparer narożnika patchuje `width=900/1000`
→ `width` invalid → `form.invalid` → przycisk zablokowany. Panel podsumowania błędów był pusty, bo
`CabinetFormValidationErrorsService` nie pokrywał pól Type B.

#### Naprawa (FE-only, BE nietknięty)
- **Fix 1 (root cause)** — `corner-cabinet-validator.ts` `validate()` czyści walidatory pola `width`
  (`clearValidators()` + `updateValueAndValidity({ emitEvent: false })`), bo narożnik używa własnego `cornerWidthA/B`.
- **Fix 2** — `cabinet-form-validation-errors.service.ts` `collectCornerErrors` rozszerzone o `height`, `depth`,
  `cornerShelfQuantity`, `cornerFrontUchylnyWidthMm`, `cornerOpeningAngleDeg`, `blindPanelVisibleWidthMm` oraz
  komunikat „Wybierz system organizacji wewnetrznej"; `pushRangeError` obsługuje też błąd `required`.
- **Fix 3 (UX)** — gettery `isAddDisabled` + `addDisabledReason` w `cabinet-form.component.ts`; HTML: tooltip
  (`[attr.title]` na `<span>`-wrapperze, bo disabled `<button>` nie odbiera hover) + inline hint
  `.add-disabled-hint` gdy brak szczegółowych błędów w podsumowaniu.

#### Testy
- `corner-cabinet-validator.spec.ts` (+2): czyszczenie `width` dla Type A i Type B.
- `cabinet-form-validation-errors.service.spec.ts` (+3): błąd frontu uchylnego / required mechanizmu / brak błędów dla poprawnego Type B.
- Frontend: **468 PASS** (463 + 5). `ng build` SUCCESS. Backend: **3061 PASS** (nietknięty).

## v0.18.2 — 2026-05-30

### Usunięcie legacy wariantów Antaro bez typu wysokości (DB)

Czyszczenie seedu po migracji 37 (warianty N/M/K/C/D, id 250-289). Stare 8 wariantów
`ANTARO_TANDEMBOX_{270..600}_mm` (bez typu wysokości, id 33-40) były martwym kodem — kalkulator dobiera
prowadnice wyłącznie przez warianty z typem wysokości. Usunięto je z seedu.

- `09-insert-data.sql` — usunięte `price_entry` id 53-60 + `component_variant` id 33-40.
- `10-insert-translations.sql` — usunięte 8 par tłumaczeń PL+EN `DRAWER.ANTARO_TANDEMBOX_{270..600}_mm`.
- `37-antaro-height-variants.sql` — zaktualizowany komentarz nagłówkowy (legacy usunięte, nie „pozostają").
- `setval(...MAX(id))` liczone dynamicznie → usunięcie rekordów nie wpływa na sekwencje (MAX nadal = 289).
- **Wymaga resetu lokalnej bazy** (edycja zastosowanych changesetów formatted SQL).

#### Testy
- Bez zmian w kodzie/teście. Backend: **3061 PASS**. `mvn test` SUCCESS.

## v0.18.1 — 2026-05-30

### Testy jednostkowe ślepego narożnika Type B — split FS1/FS2 (BE)

Follow-up jakościowy: domknięcie ostatniej luki regresyjnej Type B. Walidacja per-system i handle-type były już
pokryte, ale matematyka kalkulacji oraz produkcja płyt ślepego narożnika nie miały żadnego dedykowanego UT.
Zmiana wyłącznie testowa — kod produkcyjny nietknięty.

- **`CornerBlindCabinetCalcFormulaTest`** (15) — `singleFrontWidth` (varnished/veneered/fallback gdy frontUchylny null),
  `blindPanelWidth` (total), split `blindPanelVisibleWidth` (FS1) / `blindPanelHiddenWidth` (FS2) z clampem `Math.max(0,…)`,
  fs1≤0 = brak splitu, `frontHeight`, `sideDepth`/`wreathDepth` (z/bez pleców), flagi typu + `topStripWidthMm==100`.
- **`CornerBlindPanelFrontCalcStrategyTest`** (6) — split włączony → 3 płyty (FRONT_NAME + BLIND_PANEL/FS1 z materiału
  frontu + BLIND_PANEL_HIDDEN/FS2 z materiału **korpusu**, veneerX/Y=0); split wyłączony → 2 płyty (FRONT_NAME +
  pojedynczy BLIND_PANEL z frontu); clamp gdy fs1 ≥ panel; wariant okleinowany na froncie.

#### Testy
- +21 testów BE. Backend: **3061 PASS** (3040 + 21). Frontend: **463 PASS** (bez zmian). `mvn test` SUCCESS.

## v0.18.0 — 2026-05-29

### Faza 11.4 — UPPER_CORNER (wariant) + elewacja narożnika (FE)

Domknięcie ostatniej pozycji Fazy 11. Zmiana wyłącznie frontendowa — backend nietknięty.

#### Decyzja architektoniczna (opcja B)
- `UPPER_CORNER` pozostaje **wariantem** `CORNER_CABINET` przez flagę `isUpperCorner`, bez dedykowanego typu —
  zgodnie z celem Fazy 11 (domykać warianty bez rozdmuchiwania modelu).
- `getCabinetZone()` zwraca `TOP` dla `CORNER_CABINET && isUpperCorner` (brak nóżek/cokołu/blatu).
- Walidacja górnego narożnika już istniała w `CornerCabinetKitchenCabinetValidator#validateTypeAUpperCabinet`
  (W/H 600–900, D 300–350, shelf 0–3, tylko FIXED_SHELVES) — bez zmian na BE.

#### Renderer elewacji (widok od frontu)
- Nowy plik `kitchen-layout/strategies/renderers/corner.renderer.ts` (`renderCorner`) — wcześniej narożnik
  renderował się jako zwykłe pojedyncze drzwi (`renderSingleDoor` + `// TODO: kształt L`).
- Type A `TWO_DOORS` → dwoje drzwi spotykających się w środku (zawiasy zewnątrz), 2 uchwyty.
- Type A `BIFOLD` → dwa skrzydła harmonijki (oba zawiasy po jednej stronie) + `VERT_DIVIDER`, 1 uchwyt.
- Type B `blind` → front uchylny (zawiasy wg `handedness`) + ślepy panel stały + `VERT_DIVIDER`, 1 uchwyt;
  szerokość uchylnego = proporcja `frontUchylnyWidthMm/cornerWidthA` (clamp 15–85%, default 45%).
- `cabinet-render-context.ts` (+`cornerConfig?`), `cabinet-render-registry.ts` (`[CORNER_CABINET]: renderCorner`),
  `kitchen-layout-view-model.builder.ts` buduje `cornerConfig` (`isBlindType(cornerMechanism)`).

#### Testy
- +4 testy w `kitchen-layout-view-model.builder.spec.ts` (TWO_DOORS / BIFOLD / blind / upper-corner zone=TOP).
- Frontend: **454 PASS** (450 + 4). Backend: **3040 PASS** (bez zmian). `ng build` SUCCESS.

### CR-fix (Codex review) — parytet walidacji Type B FE↔BE (FE)

Wyłącznie frontend — backend (`CornerCabinetKitchenCabinetValidator`) był już źródłem prawdy; FE go nie odzwierciedlał.

- **[P1] Dynamiczna min. szerokość frontu uchylnego (Y)** — FE blokował poprawne fronty Magic Corner stałą `400 mm`.
  Teraz `corner-cabinet-validator.ts` (validateTypeB + getDimensionErrors) i `corner-form` używają
  `effectiveFrontMinWidthMm(mechanism, systemLine)` (mirror BE): Magic Corner → Y-min wybranej linii (lub domyślnej
  systemu: Comfort 446, Standard 396), Le Mans/blind → 400. HTML: `[attr.min]="currentFrontUchylnyMin"` + dynamiczny
  hint; subskrypcja `cornerSystemLine.valueChanges` → rewalidacja.
- **[P2] Walidacja parametrów systemu na FE** — dodano twarde limity kąta otwarcia (mirror BE, walidacja tylko gdy kąt
  podany): Le Mans ≥ 85°, Magic Comfort ≤ 90°, Magic Standard ≤ 75°. Magic Corner Comfort: opcja `LINE_400` odfiltrowana
  z dropdownu (siatka producenta od 450) + czyszczenie nieaktualnej wartości + komunikat w `getDimensionErrors`.
- **[P2] Spójność z DTO** — `cornerFrontThicknessMm` w HTML `max` poprawione `30 → 25` (zgodne z `@Max(25)`).
- **[P1] Doprecyzowanie pola "Grubość frontu"** — hint informuje, że wiążąca jest grubość frontu z materiałów (BOM,
  `materialRequest.frontBoardThickness`); pole systemowe to tylko fallback. Bez usuwania kontrolki (persystencja).
- **Świadomie bez zmian**: brak kompatybilności wstecznej starej `MAGIC_CORNER`/`LE_MANS` — udokumentowana decyzja
  (hard-migration, baza lokalna do resetu, `JacksonConfig READ_UNKNOWN_ENUM_VALUES_AS_NULL` → mechanism=null).

#### Testy
- +9 testów w `corner-cabinet-validator.spec.ts` (dynamiczne Y-min: Magic Standard 396 / Comfort 446 / LINE_500 496 /
  Le Mans 400; kąty per system; pusty kąt = OK; Magic Comfort LINE_400 error).
- Frontend: **463 PASS** (454 + 9). Backend: **3040 PASS** (bez zmian — zmiana FE-only). `ng build` SUCCESS.

## v0.17.0 — 2026-05-29

### Systemy narożne Type B — Faza 1

Domknięcie rodziny `CORNER_CABINET` Type B zgodnie z referencją producenta
(`_cabinets_doc/07-corner-systems-manufacturer-reference.md`, sekcja 17).

#### Split enumów (hard migration, bez aliasów deprecated)
- `MAGIC_CORNER` → `MAGIC_CORNER_COMFORT` + `MAGIC_CORNER_STANDARD`
- `LE_MANS` → `LE_MANS_I` + `LE_MANS_II`
- `CAROUSEL_270/360`, `BLIND_CORNER`, `FIXED_SHELVES`, `NONE` — bez zmian
- Changeset `18-corner-mechanisms.sql` zmieniony in-place → **lokalna baza wymaga resetu przy starcie**
- `CornerMechanismTypeEnum`: helpery `isMagicCorner()`, `isLeMans()` (obok istniejącego `isBlindType()`)

#### Nowe pola systemowe (opcjonalne, tylko Magic/Le Mans)
- `handedness` (LEFT | RIGHT | null), `openingAngleDeg`, `frontThicknessMm`,
  `systemLine` (LINE_400 | LINE_450 | LINE_500 | LINE_550 | LINE_600)
- `CornerSystemLine` Y-min frontu: 400→396, 450→446, 500→496, 550→546, 600→596

#### Walidacja per-system (`CornerCabinetKitchenCabinetValidator`)
- Le Mans I/II: `openingAngle ≥ 85°`, `frontThickness ∈ 16..19 mm`
- Magic Comfort: `openingAngle ≤ 90°`, `frontWidth ≥ linia` (min. LINE_450, nie LINE_400)
- Magic Standard: `openingAngle ≤ 75°`, `frontWidth ≥ linia` (od LINE_400)
- Soft FE-warning + `TODO(corner-phase-2)` dla `min. 730 / front 600mm` (Magic Standard LINE_600); BE nie blokuje

#### Auto-uwagi BOM/Excel (§13)
- Dopisywane do płyty `FRONT_NAME` w `project-details-wall-aggregator.ts`
- Plumbing: `CabinetSummary.cornerMechanism` (BE) → `CabinetSummary.cornerMechanism?` (FE) → aggregator

#### CR-fixes (Codex review, 2026-05-29)
- **Round-trip persystencji 4 pól systemowych** (`handedness/openingAngleDeg/frontThicknessMm/systemLine`) —
  wcześniej docierały do BE tylko w preview `/add` i znikały po kalkulacji/zapisie/edycji. Teraz krążą pełną pętlą:
  FE state (`KCabinetCorner`, `CabinetFormData`, `kitchen-cabinet-state.factory.ts`, `cabinet-form-editing.service.ts`),
  FE request (`CornerRequest`, `project-wall-cabinets.builder.ts` gated `isMagicCorner||isLeMans`),
  FE response (`CabinetPlacementResponse`), BE (`CabinetPlacementResponse.java` + `applyCornerConfiguration`).
  Skutek: walidacja per-system odpala się w głównym flow projektu, nie tylko w `/add`.
- **Le Mans grubość frontu** — walidacja 16–19 mm czyta `materialRequest.frontBoardThickness` (fizyczny front w BOM)
  jako źródło prawdy; fallback do `corner.frontThicknessMm` gdy materiał nieustawiony
  (`CornerCabinetKitchenCabinetValidator#resolveFrontThicknessMm`). +2 testy.
- **Stara konfig `MAGIC_CORNER`/`LE_MANS`** w zapisanych projektach → `mechanism=null` bez wyjątku dzięki
  `JacksonConfig` (`READ_UNKNOWN_ENUM_VALUES_AS_NULL`); akceptowana migracja (baza lokalna do resetu, projekt nieprodukcyjny).
- **Słownik fallback FE** (`dictionary.service.ts`) — kody `cornerMechanisms` rozdzielone (COMFORT/STANDARD, I/II).
- **Untracked enumy** (`CornerHandednessEnum`, `CornerSystemLineEnum`) dodane do gita.

#### Świadomie poza zakresem Fazy 1
- `LE_MANS_II_HIGH`, nowe archetypy geometrii `CORNER_90X90` (Revo 90) / `CHAMFERED_45` (do Fazy 2)

**Wynik: 3040 testów Java PASS | 450 Angular SUCCESS | Build Angular SUCCESS**

---

## v0.16.8 — 2026-05-17

### Faza 14.3: Skróty klawiszowe + Faza 16: Redesign ekranów auth

#### Faza 14.3 — `Delete` i `Ctrl+S`

- **`Delete` — `KitchenLayoutComponent`** — nowy `@HostListener('document:keydown.delete')` usuwa aktywnie zaznaczoną szafkę z widoku frontu; guard ignoruje zdarzenie gdy focus jest w `INPUT`/`TEXTAREA`/`SELECT`; clearuje `selectedFrontCabinetId` po usunięciu; bez zaznaczonej szafki — brak akcji
- **`Ctrl+S` — `KitchenPageComponent`** — nowa gałąź `else if (event.key === 's')` w istniejącym handlerze `onKeyDown`; wywołuje `onSaveProject()` (ten sam flow co przycisk "Zapisz"); guard: blokada gdy `isSavingProject === true`, blokada gdy focus w polu tekstowym

#### Faza 16 — Auth screens redesign

- **`register.component.html`** — pełny rewrite do split-screen showcase layout spójnego z ekranem logowania: lewy panel z badge "Konto w 30 sekund", h1, metryki (∞/<30s/0), 3 karty feature, 3 flow steps; prawy panel z kicker "Pierwsze logowanie", h2 "Rejestracja", dwukolumnowy wiersz imię/nazwisko, 3 pola hasła, error z `role="alert"`, `spinner-btn`, security note, footer
- **`register.component.css`** — przepisany z ~300 linii do 38 (tylko CSS specyficzny dla komponentu: `:host`, `.form-group label` uppercase, `.form-group .hint`, `.form-row` 2-kolumnowy grid)
- **`login.component.css`** — przepisany z 422 linii do 22 (tylko CSS specyficzny: `.form-group label`, `.auth-card--login` centering)
- **`styles.css`** — dodano ~290 linii wspólnych klas `.auth-*` (jedyne źródło prawdy dla obu komponentów): `.auth-page-shell`, `.auth-showcase`, `.auth-showcase-panel`, `.auth-card`, `.auth-header`, `.auth-form`, `.auth-error`, `.auth-submit`, `.auth-side-note`, `.auth-footer` + responsive breakpoints (1180/860/640px)
- **Bug fix: spinner w przycisku** — `class="spinner-btn"` (14px) zamiast `class="spinner spinner-sm"` (klasa `spinner-sm` nie istnieje); fix w obu komponentach
- **Bug fix: semantyka HTML** — `<section>` zamiast `<aside>` dla panelu formularza logowania; `role="alert"` na kontenerze errorów
- **Bug fix test: diacritics** — `kitchen-layout-info-panel.component.spec.ts` zaktualizowany: oczekiwanie `'h/d = roznica wys./gleb.'` (bez polskich znaków, zgodnie z overhaulem 79 plików)

#### Testy frontend
- `kitchen-layout.component.spec.ts` — +3 testy (Delete: usuwa zaznaczoną szafkę, brak akcji bez selekcji, ignoruje INPUT)
- `kitchen-page.component.spec.ts` — nowy plik; 7 testów (4× Ctrl+S: happy path, guard saving, guard INPUT, guard bez Ctrl; 3× regresja Ctrl+Z/Ctrl+Y)

**Wynik: 2800 testów Java PASS (bez zmian) | 413 Angular SUCCESS (+10) | Build Angular SUCCESS**

---

## v0.16.6 — 2026-05-10

### Cennik — odświeżanie tabeli, stylizacja inputów, "Ustaw cenę", filtrowanie

#### Frontend — `board-prices-section.component.ts/html/css`
- **Fix: tabela nie odświeżała się po edycji** — `submitEditBoard()` i `submitBulkForSelected()` zmieniły lokalny map-update na `loadBoardPrices()` po sukcesie; konieczne dla płyt GLOBAL (backend tworzy nowy OWN record z innym id, co sprawiało że local map nic nie znajdował)
- **Fix: stylizacja inputów w trybie edycji** — zamieniono inline `style="width:80px; font-size:12px;"` na dedykowane klasy CSS: `board-edit-input`, `board-edit-input--hex`, `board-edit-input--name`, `board-edit-input--price`, `board-color-picker`; wszystkie inputy mają teraz `form-control` + klasy rozmiaru
- **Feature: "Ustaw cenę"** — dla płyt z `pricePerM2 === null` kolumna Cena/m² pokazuje klikalny link "Ustaw cenę →" zamiast "—"; kliknięcie otwiera standardowy tryb edycji wiersza; klasa `.btn-set-price` (link style)
- **Feature: filtrowanie tabeli płyt** — nowy pasek filtrów nad tabelą:
  - pole tekstowe "Kolor" (`colorFilter`) — przeszukuje `colorCode` i `colorName` (case-insensitive)
  - select "Materiał" (`materialFilter`) — opcje dynamiczne z `distinctMaterials`
  - select "Gr." (`thicknessFilter`) — opcje dynamiczne z `distinctThicknesses`
  - select "Lak." (`varnishedFilter`) — Tak / Nie / wszystkie
  - przycisk "✕ Wyczyść filtry" i licznik wyników `filteredBoardPrices.length / boardPrices.length`
  - paginacja działa na przefiltrowanej liście; `onFilterChange()` resetuje do strony 1
  - osobny komunikat "Brak wyników dla wybranych filtrów" gdy boardPrices > 0 ale filteredBoardPrices = 0

#### Frontend — `settings.component.ts/html` (Komponenty i Prace)
- **Feature: filtrowanie modelu dla Komponentów** — dodano `componentModelFilter`; getter `componentModels` zwraca unikalne `modelCode` dla aktywnej kategorii (lub wszystkich); `onComponentCategoryChange()` resetuje `componentModelFilter` przy zmianie kategorii; toolbar rozszerzony o select "Model"
- **Feature: filtrowanie wariantu dla Prac** — dodano `jobVariantFilter`; getter `jobVariants` zwraca unikalne `variantCode` dla aktywnej kategorii (lub wszystkich); `onJobCategoryChange()` resetuje `jobVariantFilter` przy zmianie kategorii; toolbar rozszerzony o select "Wariant"
- `emptyText` zaktualizowany by uwzględniał oba filtry per tabela

#### Testy frontend
- `board-prices-section.component.spec.ts` — +19 testów (4 `submitEditBoard`, 15 `filtering`) + przebudowane `submitBulkForSelected` by weryfikowały reload zamiast local map

**Wynik: 2884 testów Java PASS (bez zmian) | 354 Angular SUCCESS (+71) | Build Angular SUCCESS**

---

## v0.16.5 — 2026-05-10

### Bugfixy: 405 DELETE + 401→logout przy edycji cennika

#### Backend
- `ForbiddenException.java` — nowa klasa wyjątku (extends `BaseIdException`) dla odmowy dostępu do konkretnego zasobu (HTTP 403 Forbidden); semantycznie odróżniona od `AuthenticationException` (401 = brak sesji)
- `GeneralRestExceptionHandler` — dodany handler `@ExceptionHandler(ForbiddenException.class)` → `HTTP 403 FORBIDDEN`
- `UserBoardPriceService.validateOwnership()` — zmieniono `throw new AuthenticationException(...)` na `throw new ForbiddenException(...)` — brak własności do płyty to `403`, nie `401` (401 = nieautentykowany, 403 = autentykowany ale brak uprawnień do zasobu)
- `UserPriceController` — zmieniono `@DeleteMapping("/boards/bulk")` z `@RequestBody` na `@PostMapping("/boards/deactivate")` — DELETE z body jest problematyczne w różnych HTTP stackach (proxy mogą strip body); POST jest bardziej konwencjonalne dla bulk operations
- Testy: `UserBoardPriceServiceTest` — zaktualizowane 2 testy (oczekują `ForbiddenException` zamiast `AuthenticationException`); `GeneralRestExceptionHandlerTest` — dodany `ForbiddenHandling.shouldReturn403WithForbiddenTitle()`

#### Frontend
- `board-price.service.ts` — `deactivateBulk()`: zmieniono z `http.delete(url/bulk, { body: ids })` na `http.post(url/deactivate, ids)` — odpowiada nowym endpointowi backendu
- `auth.interceptor.ts` — poprawka: na 403 interceptor teraz **tylko pokazuje toast** bez nawigacji do `/`; wcześniej 403 zawsze przekierowywał na stronę główną (np. po nieudanej edycji cudzej płyty); 401 nadal → logout + `/login`
- `board-price.service.spec.ts` — nowy plik; 3 testy weryfikujące metody HTTP: `deactivateBulk → POST /deactivate`, `deactivate → DELETE /{id}`, `update → PUT /{id}`

**Wynik: 2884 testów Java PASS (+1) | 333 Angular SUCCESS (+3) | Build Angular SUCCESS**

---

## v0.16.4 — 2026-05-10

### Cennik — checkboxy, edycja płyt systemowych, wybór paginacji

#### Backend — `UserBoardPriceService` (clone-on-write dla GLOBAL boards)
- `update(id)` na płycie GLOBAL: tworzy/aktualizuje OWN override dla bieżącego użytkownika (clone-on-write); nie wymaga własności
- `deactivate(id)` na płycie GLOBAL: tworzy shadow record (OWN, `active=false`) ukrywający systemową płytę dla tego użytkownika
- `deactivateBulk(ids)`: GLOBAL płyty teraz też są obsługiwane (shadow creation); OWN są soft-deletowane jak dotychczas
- `createOrUpdateUserOverride()`: prywatny helper — szuka istniejącego OWN (ignoring `active`), aktualizuje lub tworzy nowy z odrębnym `PriceEntry`; reactivates shadow gdy istnieje
- `createGlobalShadow()`: prywatny helper — tworzy OWN z `active=false` i własnym (dummy) `PriceEntry`, żeby nie mutować globalnego price entry
- `isGlobalVariant()`: prywatny helper — `createdBy==null || SYSTEM_USER_ID.equals(createdBy.id)`
- `BoardVariantRepository.findAllForUser()`: rozszerzony o `NOT EXISTS` subquery — GLOBAL płyty wykluczone gdy user ma jakikolwiek OWN shadow (active lub inactive)
- `BoardVariantRepository.findOwnByMaterialCodeAndParams()`: nowa metoda bez filtra `active=true` — używana do wykrywania shadow records
- Testy: `userId` poprawiony z `1L` → `3L` (unikał kolizji z `SYSTEM_USER_ID=1L`); +5 testów: `UpdateGlobalBoardTests` (3) + `DeactivateGlobalBoardTests` (2); `skipsSystemVariants` → `createsShadorForGlobalVariants`

#### Frontend — `PriceEditTableComponent` (komponenty, prace)
- Usunięty `@Input() enableBulkSet` i stary bulk set bar
- Dodany checkbox column: `<input type="checkbox">` w `<th>` (zaznacz wszystkich na stronie) + per `<tr>`
- `selectedIds = new Set<number>()` — stan zaznaczenia; `selectedCount`, `allCurrentPageSelected`, `toggleAllCurrentPage()`, `toggleSelection(id)`, `clearSelection()`
- Action bar: widoczny gdy `selectedCount > 0` — pole ceny + „Ustal cenę zaznaczonym" + „Odznacz wszystkie"
- `submitBulkForSelected()`: emituje `BulkSaveEvent` z `ids=Array.from(selectedIds)`; `complete(true)` czyści zaznaczenie
- Domyślny `pageSize = 10` (było 25); selector paginacji 10/25/50/100 w stopce
- `setPageSize(size)`: zmienia `internalPageSize`, resetuje do str. 1, czyści zaznaczenie
- `ngOnChanges`: sync `internalPageSize ← pageSize` + reset strony + clear selection przy zmianie rows

#### Frontend — `BoardPricesSectionComponent` (płyty)
- Checkboxy: `selectedBoardIds = new Set<number>()` + `toggleBoardSelection`, `clearBoardSelection`, `toggleAllCurrentPageBoards`, `allCurrentPageBoardsSelected`, `selectedBoardCount`
- Action bar (gdy `selectedBoardCount > 0`): „Ustal cenę zaznaczonym" + „🗑 Usuń zaznaczone" + „Odznacz wszystkie"
- `deactivateSelected()`: wywołuje `deactivateBulk(selectedIds)` → reload listy (GLOBAL shadowed, OWN soft-deleted)
- `submitBulkForSelected()`: `forkJoin(update per id)` → clear selection
- `deleteBoard(id)`: teraz reloaduje listę (zamiast lokalnego filtra) — bo GLOBAL deactivation zmienia widoczność
- Edytuj/🗑 dostępne dla WSZYSTKICH płyt (OWN i GLOBAL); tooltip wskazuje "zmiana w Twoim kontekście"
- Domyślny `boardPageSize = 10`; selector 10/25/50/100 zawsze widoczny (gdy są dane)
- Usunięty: `bulkSetMode`, `startBulkSet/cancelBulkSet/submitBulkSet()`, `deleteAllOwn()`, `ownBoardCount`

#### Frontend — `settings.component.html`
- Usunięty `[enableBulkSet]="true"` (nie ma już takiego @Input w `PriceEditTableComponent`)

**Wynik: 2883 testów Java PASS (+5) | 330 Angular SUCCESS (+17) | Build Angular SUCCESS**

---

## v0.16.3 — 2026-05-10

### Cennik — paginacja, bulk set cen, dezaktywacja płyt własnych

#### Backend
- `UserBoardPriceService.deactivate(Long id)` — soft-delete (set `active=false`) płyty OWN; walidacja własności (`validateOwnership`)
- `UserBoardPriceService.deactivateBulk(List<Long> ids)` — bulk soft-delete; globalne (GLOBAL) warianty w liście są po cichu pomijane; zwraca liczbę faktycznie dezaktywowanych
- `UserPriceController`: dwa nowe endpointy:
  - `DELETE /prices/boards/{id}` → 204 No Content
  - `DELETE /prices/boards/bulk` (body: `List<Long>`) → `{ deactivated: N }`
- +7 testów Java: `DeactivateTests` (3) + `DeactivateBulkTests` (4) w `UserBoardPriceServiceTest`

#### Frontend — `PriceEditTableComponent` (komponenty, prace)
- Paginacja: `pageSize=25` (input), `paginatedRows` getter, `ngOnChanges` resetuje stronę przy zmianie `rows`; stopka z przyciskami stron i info "X–Y z N"
- Bulk set: `[enableBulkSet]="true"` input → pasek z przyciskiem „💰 Ustal cenę wszystkim (N)"; po kliknięciu — pole cenowe + Zastosuj / Anuluj; `BulkSaveEvent { ids, price, complete }` emitowany przez `(bulkSave)`
- `settings.component.ts`: `onComponentBulkSave()` + `onJobBulkSave()` — `forkJoin` równoległych `update()`; obie tabele mają `[enableBulkSet]="true"` i `(bulkSave)="..."` w HTML

#### Frontend — `BoardPricesSectionComponent` (płyty)
- Paginacja: 25 wierszy/stronę; `boardPaginatedPrices`, `goToBoardPage()`; stopka widoczna gdy >25 rekordów
- Dezaktywacja: przycisk 🗑 per wiersz OWN (wywołuje `DELETE /prices/boards/{id}`); przycisk „🗑 Usuń wszystkie własne (N)" (bulk)
- Bulk set cen: pasek „💰 Ustal cenę własnym (N)" → pole + Zastosuj/Anuluj — `forkJoin` PUT per OWN board
- Przycisk Edytuj działał i wcześniej — tylko dla OWN, teraz sąsiaduje z nowym 🗑
- +30 testów Frontend: `price-edit-table.component.spec.ts` (15) + `board-prices-section.component.spec.ts` (15)

**Wynik: 2878 testów Java PASS | 313 Angular SUCCESS | Build Angular SUCCESS**

---

## v0.16.2 — 2026-05-10

### Faza 16 / R — Redesign ekranu Ustawienia + UX fixes

#### Redesign settings (panel-card visual language)
- Usunięto `MatExpansionModule` i `MatIconModule` z `SettingsComponent`, `BoardPricesSectionComponent`,
  `CompanyInfoSectionComponent`; zastąpiono natywnymi panel-card (jak Koszty/Konfigurator)
- Nowy 2-kolumnowy układ: sticky sidebar nav (11 linków, 4 grupy) + 10 sekcji merytorycznych
- `<mat-icon>` zastąpione emoji; stylizacja przez lokalne CSS bez zależności od Material

#### UX fixes (nagłówek, scroll, pasek)
- `settings.component.css`: `:host { height: calc(100vh - 46px); overflow: hidden }` tworzy viewport-relative
  kontener — `settings-body` scrolluje wewnętrznie, `settings-header` siedzi poza scroll containerem i nie znika
- Sidebar nav opisany „📋 Spis treści"
- `scrollTo()` w `SettingsComponent` używa `getBoundingClientRect` + `bodyEl.scrollTo()` dla precyzyjnego
  trafienia nagłówka sekcji (zamiast `scrollIntoView`, który przy body-scroll trafiał za topnav)
- `styles.css`: pasek przewijania (`-webkit-scrollbar-thumb`) zmieniony na `var(--primary-color)`;
  dodana obsługa Firefox (`scrollbar-color: var(--primary-color) var(--bg-hover)`)

#### Testy
- Naprawiono 4 pre-existing błędy w `KitchenCostsSectionComponent` spec (selektory CSS po redesignie Koszty)

**Wynik: 2800 testów Java PASS | 283 Angular SUCCESS | Build Angular SUCCESS**

---

## v0.15.3 - 2026-04-27

### Follow-up po Fazie 15 - spojno?? cokolu i obudow

#### Frontend `wall-config`
- `plinthHeightMm` jest clampowane do backendowego zakresu `90-170`
- wylaczenie sekcji `Cokol` przywraca domyslna wysokosc z ustawien uzytkownika

#### Backend `EnclosureCalculationService`
- `SIDE_PLATE_TO_FLOOR` liczy wysokosc z realnego `wall.plinth.heightMm`, a nie z globalnego defaultu
- `SIDE_PLATE_WITH_PLINTH` uzywa realnej wysokosci cokolu dla plyty `Cokol prostopadly`
- to domyka spojno?? FE/BE po redesignie modelu cokolu z Fazy 15

#### Testy
- backend: `EnclosureCalculationServiceTest` rozszerzony o scenariusze z `wall.plinth.heightMm`
- frontend: `wall-config.component.spec.ts` rozszerzony o clamp i reset do defaultu

**Wynik: 2800 testow Java PASS | 204 Angular SUCCESS | Build Angular SUCCESS**

---

## v0.15.2 — 2026-04-23

### blockUpperAbove rozszerzony na wszystkie szafki dolne i słupki

#### Rozszerzenie zakresu `blockUpperAbove`
- Checkbox "Brak szafki wiszącej powyżej" dostępny teraz dla WSZYSTKICH typów BOTTOM i FULL zone
  (nie tylko TALL_CABINET i BASE_FRIDGE)
- Dotyczy: BASE_ONE_DOOR, BASE_TWO_DOOR, BASE_WITH_DRAWERS, BASE_SINK, BASE_COOKTOP, BASE_DISHWASHER,
  BASE_DISHWASHER_FREESTANDING, BASE_OVEN, BASE_OVEN_FREESTANDING, BASE_FRIDGE_FREESTANDING, CORNER_CABINET

#### Zmiany implementacyjne
- Frontend preparery (9 plików): dodano `v.blockUpperAbove = true`
- Anchor pre-scan (`project-wall-cabinets.builder.ts`, `kitchen-geometry.service.ts`, `floor-plan-layout.builder.ts`):
  BOTTOM cabs z `blockUpperAbove=true` dodawane do anchors (tallTop ≈ 820mm << ceilingY — geometry check
  nigdy nie zadziała, tylko explicit block wymusza repositioning)
- Backend `PlacementValidator.validateUpperAboveTallFits()` rozbity na 2 niezależne fazy:
  - Faza 1: `blockedCabinets` (wszystkie non-UPPER z `blockUpperAbove=true`) → `ex.upper.above.blocked`
  - Faza 2: `fullHeightAnchors` (TALL/BASE_FRIDGE) → geometria overlap/gap/ceiling (bez zmian)

#### Testy
- `PlacementValidatorTest.BlockUpperAboveTests`: +2 (`baseCabinet_throws`, `baseCabinet_noXOverlap_passes`)
- `project-wall-cabinets.builder.spec.ts`: +2 (`BASE_ONE_DOOR blockUpperAbove` scenarios)

**Wynik: 2745 testów Java PASS | Build Angular SUCCESS | 159/164 Angular PASS (5 pre-existing)**

---

## v0.15.1 — 2026-04-22

### Faza 13.3b — blockUpperAbove: blokada szafek wiszących powyżej

#### Nowe pole `blockUpperAbove`
- `blockUpperAbove: boolean` (default false) na TALL_CABINET i BASE_FRIDGE
- Gdy `true`: UPPER jest wymuszona obok elementu nawet jeśli geometrycznie by się zmieściła powyżej
- Backend: `KitchenCabinetPlacementEntity.blockUpperAbove`, `ProjectCabinetRequest.blockUpperAbove`, `CabinetPlacementResponse.blockUpperAbove`
- Walidacja backendu: `ex.upper.above.blocked` (check #0 w `PlacementValidator.validateUpperAboveTallFits`)
- Algorytm frontend: jeden warunek w `skipPastConflictingAnchors()`: `|| anchor.blockUpperAbove`
- DB changeset 32: `kitchen_cabinet_placement.block_upper_above BOOLEAN DEFAULT FALSE NOT NULL`
- UI: checkbox "Brak szafki wiszącej powyżej" widoczny dla TALL_CABINET i BASE_FRIDGE
- Preparery: `TallCabinetPreparer` + `BaseFridgeCabinetPreparer` → `v.blockUpperAbove = true`
- Full data flow: form → KitchenCabinet → ProjectCabinetRequest → entity → response → form

**Wynik: 2738 testów Java PASS | Build Angular SUCCESS**

---

## v0.15.0 — 2026-04-22

### Faza 13.3 — Szafki wiszące nad słupkami (pełna implementacja)

#### `gapFromAnchorMm` — walidacja minimalnego odstępu
- Nowe pole `gapFromAnchorMm` (0–500mm, nullable) na szafkach wiszących (UPPER_*) — wyłącznie walidacyjne
- `PlacementValidator.validateUpperAboveTallFits()` — 3 scenariusze błędów:
  - `ex.upper.above.tall.overlap` — UPPER nachodzi geometrycznie na kotwicę (TALL/BASE_FRIDGE)
  - `ex.upper.above.tall.gap.too.small` — odstęp mniejszy niż wymagany `gapFromAnchorMm`
  - `ex.upper.above.tall.exceeds.ceiling` — UPPER wykracza ponad blendę górną
- CEILING mode zawsze: `positionY = wallH - filler - cabinetH` — brak auto-detect kotwicy
- DB changeset 31: `kitchen_cabinet_placement.gap_from_anchor_mm`
- Testy: 19 nowych (razem 2731 PASS po 13.3 core)

#### Auto-repositioning UPPER obok TALL (frontend)
- `skipPastConflictingAnchors()` — algorytm przesuwający UPPER obok kotwicy gdy `ceilingY < tallTop`
- Implementacja w 3 plikach: `project-wall-cabinets.builder.ts`, `kitchen-geometry.service.ts`, `floor-plan-layout.builder.ts`
- Body-based overlap check: `[candidateX + leftBodyOffset, ...]` zamiast kursorowego — eliminacja fałszywych konfliktów przy lewej obudowie
- Warunek: CEILING mode + `tallTop > ceilingY` (strict — równość = mieści się)
- Kotwice (isFullHeightAnchor): TALL_CABINET + BASE_FRIDGE

#### Bugfixy i label
- FULL zone NIE przesuwa `currentXTop` → UPPER X niezależny od TALL X (floor plan + geometry + builder)
- `buildCountertopsForWall()`: tylko `currentXBottom` (usunięto `currentXTop`) — blaty nie rozjeżdżają się z szafkami
- `FloorPlanCabinetsSettings` — nowy interface, `plinthHeightMm + upperFillerHeightMm` do `buildCabinetsForWall()`
- Label pola: "Odstęp od słupka" → "Min. odległość od słupka" (semantyka walidacyjna, nie offset)
- 10 nowych testów Angular (auto-reposition + boundary cases)

**Wynik: 2738 testów Java PASS | 153/158 Angular PASS (5 pre-existing) | Build Angular SUCCESS**

---

## v0.14.1 — 2026-04-15

### Poprawki bugów po fazie 13 (testy manualne)

#### Bug 1 — Łuk drzwi przeniesiony do rzutu z góry
- Łuk otwarcia drzwi usunięty z widoku frontalnego (`kitchen-layout`) → przeniesiony do **rzutu z góry** (`kitchen-floor-plan`)
- Architektura: `buildFloorPlanArc()` — private method z formułami SVG dla każdego typu ściany (MAIN, LEFT, RIGHT)
  - MAIN: `M cx+r,frontY A r 0 0 0 cx,frontY-r L cx,frontY Z` (sweepFlag=0, LEFT hinge); sweepFlag=1 dla RIGHT
  - LEFT: drzwi otwierają się w prawo; RIGHT: drzwi otwierają się w lewo
  - `wallType` dodane do `CabinetOnFloorPlan` — potrzebne do wyboru formuły łuku
- Detekcja kolizji AABB: `rectsOverlap()` (inline, bez importów) — `hasCollision=true` gdy bounding box łuku ∩ sąsiednia szafka
- Toggle "🚪 Otwarcie drzwi" przeniesiony do toolbar pod SVG rzutu z góry
- `showDoorArcs = signal(false)` — lokalne w `KitchenFloorPlanComponent` (niezależne od elevation view)
- `door-arc.utils.ts` zachowany (nadal używany jako architektura referencyjna), importy z elevation view usunięte

#### Bug 2 — Blat narożny obliczany gdy jeden z blatów wyłączony
- `CornerCountertopCalculationService`: zmiana `!aEnabled && !bEnabled` → `!aEnabled || !bEnabled`
- Semantyka: narożnik wymaga blatu na **OBU** ścianach — jeśli choćby jedna ma wyłączony blat, narożnik jest pomijany
- Zaktualizowano 4 testy: 2 w `Dimensions`, 1 w `Thickness`, 1 w `MaterialType`
- Dodano nową klasę `OneWallDisabled` (3 testy) — jawne pokrycie scenariuszy jednostronnego wyłączenia

#### Bug 3/5 — Prostokąt blatu narożnego po zewnętrznej stronie ściany
- `kitchen-floor-plan.component.ts → buildCornerViz()`: naprawiono koordynaty x (były odwrócone)
  - Strona LEWA: `x = cornerX` (było `cornerX - depthPx`) → prostokąt wewnątrz kuchni, po prawej stronie lewej ściany
  - Strona PRAWA: `x = cornerX - depthPx` (było `cornerX`) → prostokąt wewnątrz kuchni, po lewej stronie prawej ściany
  - Linia miter skorygowana tak samo: wskazuje przez wnętrze kuchni (a nie na zewnątrz)

**Wynik: 2712 testów Java PASS (+2 nowe) | Build Angular SUCCESS**

---

## v0.14.0 — 2026-04-14

### Faza 13 — Połączenia ścian, blat narożny, promień otwarcia drzwi

#### 13.0 — Model połączeń ścian
- `WallConnectionType` — enum L_CORNER_LEFT / L_CORNER_RIGHT
- `WallConnectionRequest` — DTO z walidacją (wallIndexA, wallIndexB, connectionType, cornerJointType)
- `WallConnectionValidator` — walidacja: zakres indeksów, kompatybilność typów ścian, duplikaty, self-loop
- `MultiWallCalculateRequest` rozszerzony o `connections: List<WallConnectionRequest>` (nullable → backward compat)
- `MultiWallCalculateResponse` rozszerzony o `cornerCountertops: List<CornerCountertopResponse>`
- Testy: `WallConnectionValidatorTest` 18 testów (7 @Nested klas)

#### 13.1 — Blat narożny (45° miter joint)
- `CornerCountertopCalculationService` — @Service, brak @Autowired deps, czysto testowalny
  - geometria: `cornerWidthMm = depthB`, `cornerDepthMm = depthA` (wymiary prostopadłe do danej ściany)
  - koszt: `area [m²] × cena materiału`; jointCost = ZERO; components = [COUNTERTOP_JOIN_BOLT qty=2]
  - NULL PriceCatalogFacade → pricingComplete=false, cost=ZERO; disabled countertop → fallback 600mm
- `CornerCountertopResponse` — pełny DTO z kosztami, wymiarami, komponentami, pricingComplete
- `KitchenProjectService.calculateMultiWall()` — iteruje connections, agreguje narożne blatyny do totalProjectCost
- Frontend: BOM sekcja 7 (blat narożny + śruby), floor-plan SVG (kwadrat + linia miter 45°), pricing warnings
- Testy: `CornerCountertopCalculationServiceTest` 24 testy (9 @Nested klas)

#### 13.2 — Promień otwarcia drzwi (czysto frontendowy)
- `door-arc.utils.ts` — pure functions: `calculateDoorArc`, `detectArcCollisions`, `rectsOverlap`
  - arc = sektor 90°: `M sx,sy A r,r 0 0 sf ex,ey L cx,cy Z`; centrum = dolny narożnik zawiasów; r = szerokość frontu
  - kolizja AABB: arcBoundingBox ∩ prostokąt szafki ≠ ∅ (touching = nie jest kolizją)
- `kitchen-layout.component.ts` — `showDoorArcs = signal(false)`, `doorArcData = computed(...)` (lazy)
- Template — `@if (showDoorArcs())` + `@for` + `<path class="door-arc arc-clear|arc-collision">`
- CSS — `.arc-clear` (zielony), `.arc-collision` (czerwony); toggle checkbox w toolbar
- Zero zmian w backendzie

**Wynik: 2710 testów Java PASS (+42 nowe) | Build Angular SUCCESS**

---

## v0.13.0 — 2026-04-12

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

## v0.12.0 — 2026-04-11

### Development seed cleanup
- Skonsolidowano seed wpisów katalogu cen `kitchen` do głównego skryptu [09-insert-data.sql], zamiast utrzymywać osobny późny changelog tylko dla danych startowych.
- Uproszczono historię Liquibase pod model pracy na czystej bazie developerskiej.

### Technical hardening
- Dodano testy regresyjne dla `BackPanelCalculator`, które blokują obecne zachowanie paneli HDF dla szafek standardowych i narożnych.
- Uporządkowano generowanie `GROOVE_FOR_HDF` w `JobService` i dodano do joba techniczne `additionalInfo`, przydatne do diagnostyki i eksportów.

### Pricing contract consistency
- Ujednolicono userowe endpointy katalogu cen (`/prices/boards`, `/prices/components`, `/prices/jobs`) przez dodanie pola `priceConfigured`.
- Dla response katalogowych brak ceny pozostaje `null`, ale jest już jawnie oznaczony jako niekompletna konfiguracja zamiast „cichej” niespójności.
- Dodano dokument `docs/pricing-api-contract.md`, który opisuje różnicę między `0` w kalkulacjach a `null` w katalogu cen.

### Kitchen seed completeness
- Dodano `KitchenPriceCatalogRequirements` jako centralną listę wymaganych named entries dla `kitchen`.
- Dodano bazowe wpisy katalogu cen dla `kitchen` bezpośrednio do głównego seeda `09-insert-data.sql`.
- Dodano test `KitchenPriceCatalogSeedCompletenessTest`, który pilnuje kompletności changelogów Liquibase względem wymaganych kluczy.
- Dodano dokument `docs/kitchen-price-catalog-audit.md` z podsumowaniem audytu seedów.

### Build hygiene
- Usunięto transitive dependency `commons-logging` z `opencsv`, żeby zniknął warning o konflikcie z `spring-jcl` podczas testów Maven.

### Technical debt visibility
- Dodano `docs/technical-todo-audit.md` z przeglądem technicznych `TODO/FIXME`, bez tematów wymagających doprecyzowania logiki biznesowej.

### Pricing contract hardening
- Usunięto placeholderowe fallbacki liczbowego pricingu w module `kitchen`: brak ceny katalogowej daje koszt `0`, a nie sztuczną stawkę domyślną.
- Rozszerzono response/DTO pricingowe o metadata sygnalizujące brak konfiguracji cen, w tym `pricingComplete` oraz `missingPriceEntries`.
- Dodano obsługę klucza `countertop.edging.m` i ujednolicono raportowanie brakujących wpisów katalogowych.
- Zaktualizowano testy regresyjne, aby pilnowały kontraktu `price-or-zero` zamiast starych placeholderów.

### Security and ownership
- Dodano kontrolę właściciela przy odczycie projektu, breakdown pricing, aktualizacji pricingu i generowaniu PDF oferty.
- Dodano testy HTTP zabezpieczające scenariusze dostępu do cudzego projektu.

### Error handling
- Ujednolicono obsługę błędów dla auth przez wspólny `GeneralRestExceptionHandler`.
- Poprawiono logowanie błędów walidacji, aby `errorId` i `errorMessage` były raportowane poprawnie.

### Pricing integration
- Podłączono kolejne elementy kitchen do katalogu cen:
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

### Logging hygiene
- Ograniczono logowanie pełnych requestów w `AloneCabinetController`, `UserPriceController`, `BoardService` i `JobService`.
- Zastąpiono pełne DTO krótkimi podsumowaniami operacyjnymi, żeby zachować diagnostykę bez nadmiernego payloadu w logach.

### Kitchen API consistency
- Ujednolicono kontrakt b��d�w dla `POST /settings/logo`: endpoint korzysta teraz ze wsp�lnego `GeneralRestExceptionHandler` i zwraca standardowe `ApiErrorResponse`.
- Dodano kody t�umacze� `ex.file.empty` i `ex.file.read.failed` do skryptu translacji b��d�w.
- `KitchenController` przekazuje jawnie `currentUserId` do endpoint�w pricing/PDF, zamiast polega� wy��cznie na ukrytym kontek�cie w serwisie.
- Generowanie PDF korzysta z jednego wywo�ania serwisu zwracaj�cego nazw� projektu i bajty dokumentu, bez dodatkowego odczytu nazwy po stronie kontrolera.
- Zaktualizowano testy kontroler�w pricingu i settings�w, aby pilnowa�y wsp�lnego handlera b��d�w i przekazywania `userId`.

### Kitchen domain consistency
- `KitchenServiceValidationException` przechowuje teraz list� szczeg�owych b��d�w walidacji, a `GeneralRestExceptionHandler` mapuje je do osobnych pozycji `errors[]`.
- Single-wall `KitchenProjectService.calculateProject(...)` korzysta teraz z tego samego rdzenia kalkulacji �ciany co multi-wall i uwzgl�dnia blat, cok�, blendy, obudowy oraz blend� g�rn�.
- `KitchenProjectResponse` rozszerzono o szczeg�y i koszty element�w dodatkowych, aby wynik single-wall nie by� ubo�szy od multi-wall.
- Niedozwolona zmiana statusu projektu ma teraz dedykowany kod `ex.project.status.transition.invalid` wraz z t�umaczeniami `PL/EN`.
- `ProjectPricingService` i `UserSettingsService` rozszerzono o jawne overloady z `userId`, �eby ograniczy� ukryty kontekst u�ytkownika w warstwie domenowej.

### Resource configuration cleanup
- Ujednolicono konfiguracj� logowania Hibernate: pplication.properties steruje loggerem org.hibernate.type.descriptor.sql, a logback-spring.xml nie nadpisuje ju� poziom�w SQL/bind globalnie.
- G��wny changelog Liquibase przeszed� z includeAll na jawne include, aby ustabilizowa� kolejno�� migracji.
- Usuni�to r�czne COMMIT; z changelog�w SQL, �eby pozostawi� kontrol� transakcji po stronie Liquibase.
- Uporz�dkowano komentarze w changelogach, m.in. przy seedzie HDF 3mm WHITE i migracji pricingowej projektu.

### Test contract cleanup
- Testy MaterialAdminController i PriceAdminController sprawdzaj� teraz kontrakt HTTP b��d�w przez GeneralRestExceptionHandler, zamiast oczekiwa� surowych wyj�tk�w z MockMvc.perform(...).
- PriceAdminController zwraca teraz BaseNotFoundException dla brakuj�cych wpis�w cenowych, dzi�ki czemu API ma sp�jne 404 z kodem b��du.
- UserPriceControllerTest zosta� spi�ty ze wsp�lnym handlerem b��d�w, aby walidacja by�a testowana bli�ej realnego kontraktu API.
- Testy BoardPriceKey, ComponentPriceKey i JobPriceKey asertuj� ju� code i logMessage zamiast polega� na po�rednich asercjach po message.
- Usuni�to niepewny TODO z InternalCabinetTypeCalcFormulaTest i doprecyzowano uzasadnienie oczekiwanej r�nicy 17 mm.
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
### Cutting aggregation verification
- Dodano regresyjny test w `OptimalCuttingCalculatorTest`, ktory potwierdza scenariusz, w ktorym po doliczeniu kolejnej plyty globalny odpad maleje, bo element dalej miesci sie na tym samym arkuszu.
### Project-level cutting aggregation for kitchen calculate-all
- `KitchenProjectService.calculateMultiWall(...)` usuwa teraz lokalne `SHEET_WASTE` i lokalne cutting jobs z poziomu pojedynczych szafek oraz liczy odpad i ciecia globalnie dla calego projektu.
- `MultiWallCalculateResponse` udostepnia globalne `globalWasteComponents` i `globalCuttingJobs`, a `totalWasteCost` oraz czesc kosztu pracy wynikaja z jednej projektowej agregacji cuttingu.
- Dodano regresyjny test w `KitchenProjectServiceTest`, ktory pilnuje, ze multi-wall nie duplikuje odpadu per szafka i przenosi go na poziom calego projektu.
### Cutting reproduction for duplicated BASE_ONE_DOOR cabinets
- Dodano test w `OptimalCuttingCalculatorTest`, ktory odtwarza rzeczywisty zestaw plyt dla dwoch identycznych szafek `BASE_ONE_DOOR` i potwierdza globalny wynik odpadu `3.06 m2`.
- Test pokazuje, ze po poprawce projektowej odpad nie jest juz duplikowany na poziomie szafek: dla tego scenariusza algorytm wybiera jeden arkusz `2070x2800`, a nie dwie lokalne pozycje odpadu.
### Exception nullability contract
- `GeneralRestExceptionHandler` dopasowuje teraz lokalnie sygnatury `handleMethodArgumentNotValid(...)` i `handleHttpMessageNotReadable(...)` do kontraktu Springa przez `@Nullable` na typie zwracanym, co usuwa ostrzezenie Sonar `java:S2638` bez wprowadzania `@NonNullApi` na poziomie pakietu.
