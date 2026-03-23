# Furniture Application — Aplikacja do projektowania mebli kuchennych

Aplikacja do kalkulacji i wizualizacji formatek meblowych dla kuchni. Umożliwia projektowanie układu szafek na wielu ścianach, automatyczną kalkulację wszystkich potrzebnych płyt, cokołów, blatów i blend, oraz eksport listy materiałów do pliku Excel.

> ⚠️ **Status**: Aplikacja w fazie aktywnego rozwoju. Baza danych lokalna — nieprodukcyjna.

---

## Technologie

| Warstwa | Technologia |
|---------|-------------|
| Backend | Java 21, Spring Boot 3.x, Liquibase, JPA/Hibernate |
| Frontend | Angular 17+ (Signals API), TypeScript |
| Baza danych | PostgreSQL (lokalna) |
| Eksport | EasyExcel (Apache POI) |
| Testy | JUnit 5, AssertJ, Mockito |

---

## Uruchomienie

### Backend
```bash
cd furniture-api
mvn spring-boot:run
# Dostępny na: http://localhost:8080/api/furniture
```

### Frontend
```bash
cd furniture-front/furniture-front
npm install
npx ng serve
# Dostępny na: http://localhost:4200
```

### Build
```bash
# Backend
cd furniture-api && mvn package

# Frontend
cd furniture-front/furniture-front && npx ng build --configuration=development
```

### Testy Java
```bash
cd furniture-api && mvn test
# Aktualnie: 1742 testów (PASS) — stan: 2026-03-22
```

---

## Architektura

### Backend (`furniture-api/`)
```
src/main/java/pl/lucki/furniture_api/
├── api/                        # REST controllers + DTO
├── domain/
│   ├── board/                  # Kalkulacja płyt (formuły, kalkulatory, szuflady)
│   │   ├── calculationFormula/ # Formuły per typ szafki (Standard, Oven, Corner, Sink...)
│   │   ├── drawer/             # Strategie systemów szuflad (Antaro, Sevroll)
│   │   ├── front/              # Strategie kalkulacji frontów
│   │   └── structure/          # Kalkulatory strukturalne (HDF, półki, apron, taca oven...)
│   ├── cabinet/                # Typy szafek, constraints
│   ├── countertop/             # Kalkulacja blatów
│   ├── filler/                 # Obudowy boczne i blendy górne
│   └── plinth/                 # Kalkulacja cokołów i nóżek
└── kitchen/
    ├── api/                    # Kitchen-specific REST endpoints
    ├── domain/
    │   ├── cabinet/            # Preparery i validatory szafek kuchennych
    │   ├── project/            # Kalkulacja projektu wielościanowego
    │   └── user/               # Ustawienia użytkownika (wymiary techniczne)
    └── infrastructure/         # Encje JPA, repozytoria, Liquibase migrations
```

### Frontend (`furniture-front/furniture-front/src/app/kitchen/`)
```
kitchen/
├── cabinet-form/               # Formularz szafki
│   ├── types/                  # Per-typ: preparer + validator + mapper
│   │   ├── base-one-door/
│   │   ├── base-sink/
│   │   ├── base-cooktop/
│   │   ├── base-oven/
│   │   ├── base-dishwasher/
│   │   ├── corner-cabinet/
│   │   ├── upper-hood/
│   │   └── ...
│   ├── segment-form/           # Formularz segmentu słupka
│   ├── type-config/            # Rejestr typów i widoczność formularza
│   └── model/                  # Typy, stałe, factory
├── kitchen-layout/             # Wizualizacja SVG układu szafek
│   └── strategies/             # Strategie renderowania SVG per typ szafki
│       ├── cabinet-render-context.ts    # Interfejsy CabinetRenderContext, CabinetRenderer
│       ├── cabinet-render-registry.ts   # Rejestr: KitchenCabinetType → renderer
│       ├── cabinet-svg-helpers.ts       # Helpery uchwytów (vertical/horizontal)
│       └── renderers/          # Per-typ: single-door, double-door, drawers, oven...
├── service/                    # KitchenStateService (Signals)
└── model/                      # Modele danych projektu
```

---

## Obsługiwane typy szafek

### Szafki dolne (BOTTOM)
| Typ | Opis |
|-----|------|
| `BASE_ONE_DOOR` | Dolna 1-drzwiowa |
| `BASE_TWO_DOOR` | Dolna 2-drzwiowa |
| `BASE_WITH_DRAWERS` | Dolna z szufladami (Antaro/Sevroll) |
| `BASE_SINK` | Zlewowa (HDF 100mm, brak półek, 3 typy frontu, opcjonalna blenda) |
| `BASE_COOKTOP` | Pod płytę grzewczą (GAS: brak tylnej ścianki; INDUCTION: HDF -100mm; DRAWERS/DOORS) |
| `BASE_OVEN` | Piekarnik w zabudowie (STANDARD/COMPACT, sekcja dolna: szuflada/drzwi/brak, opcjonalna blenda) |
| `BASE_OVEN_FREESTANDING` | Piekarnik wolnostojący z kuchenką (tylko wizualizacja, 0 płyt) |
| `BASE_DISHWASHER` | Moduł zmywarki (tylko front, bez korpusu) |
| `BASE_DISHWASHER_FREESTANDING` | Zmywarka wolnostojąca (tylko wizualizacja, 0 płyt) |
| `CORNER_CABINET` | Narożna — 2 typy fizyczne: |
| | **Type A** (L-kształt): FIXED_SHELVES / CAROUSEL_270 / CAROUSEL_360 / BIFOLD — widthA+widthB, depth=560mm |
| | **Type B** (ślepy narożnik): BLIND_CORNER / MAGIC_CORNER / LE_MANS — widthA, depth=510mm, front uchylny |

### Szafki wiszące (TOP)
| Typ | Opis |
|-----|------|
| `UPPER_ONE_DOOR` | Wisząca 1-drzwiowa |
| `UPPER_TWO_DOOR` | Wisząca 2-drzwiowa |
| `UPPER_OPEN_SHELF` | Wisząca otwarta |
| `UPPER_CASCADE` | Wisząca kaskadowa (2 segmenty, różne głębokości) |
| `UPPER_HOOD` | Wisząca na okap (FLAP/TWO_DOORS/OPEN, opcjonalna blenda wewnętrzna) |

### Słupki (FULL)
| Typ | Opis |
|-----|------|
| `TALL_CABINET` | Słupek od podłogi do sufitu (wielosegmentowy: DOOR/DRAWER/OPEN_SHELF/OVEN/MICROWAVE) |

---

## Systemy szuflad

| System | Klasa kalkulatora | Płyty |
|--------|------------------|-------|
| Blum Antaro / Tandembox | `AntaroBlumDrawerCalc` | 16mm: dno + tył |
| Sevroll Ball Slide | `BallSlideSevrollDrawerCalc` | 18mm (konfig.): dno + tył + podpora frontu + 2× bok |

Oba systemy obsługują:
- Kalkulację prowadnicy (slide component) per głębokość
- Kalkulację płyt szuflady per front height (metoda `calcBoardsForSingleDrawer` — używana też przez `OvenTrayCalculator`)

---

## Kluczowe funkcje

- **Wizualizacja SVG** — podgląd układu szafek na ścianie w czasie rzeczywistym
- **Wielościanowy projekt** — obsługa wielu ścian w jednym projekcie
- **BOM (Bill of Materials)** — automatyczna lista wszystkich płyt do zamówienia
- **Eksport Excel** — plik `.xlsx` z formatem gotowym do produkcji (auto-uwagi: puszki, nuty HDF)
- **Obudowy boczne** — 4 typy (NONE, SIDE_PLATE_WITH_PLINTH, SIDE_PLATE_TO_FLOOR, PARALLEL_FILLER_STRIP)
- **Blat kuchenny** — automatyczna kalkulacja z podziałem na segmenty (max 4100mm)
- **Cokół** — automatyczny podział na segmenty z optymalnym miejscem cięcia
- **Blenda górna** — automatyczna kalkulacja nad szafkami wiszącymi (max 2800mm)
- **Ustawienia globalne** — zapisywane per użytkownik (cokół, blat, blenda górna, wymiary techniczne)

---

## Wzorce dodawania nowego typu szafki

Każdy nowy typ wymaga:

**Backend (6 kroków):**
1. Dodaj enum do `KitchenCabinetTypeEnum.java`
2. Ewentualnie: nowy `CabinetTypeEnum` + `CalcFormula` (gdy niestandardowe wymiary płyt)
3. Utwórz `Base<Typ>KitchenCabinetPreparer.java` w `domain/cabinet/preparer/`
4. Utwórz `Base<Typ>KitchenCabinetValidator.java` w `domain/cabinet/validator/`
5. Dodaj pola do `CabinetRequest.java` i `ProjectCabinetRequest.java`
6. Zmapuj pola w `KitchenProjectService.mapToCabinetRequest()`

**Frontend (8 kroków):**
1. Dodaj do `KitchenCabinetType` enum
2. Dodaj constraints do `kitchen-cabinet-constants.ts`
3. Utwórz `types/<typ>/` z preparer + validator + request-mapper
4. Zarejestruj w `kitchen-cabinet-type-config.ts`
5. Dodaj etykietę w `kitchen-cabinet-list.component.ts`
6. Dodaj opcję w `cabinet-form.component.html`
7. Aktualizuj `kitchen-state.service.ts` (addCabinet + updateCabinet + buildProjectWalls)
8. Utwórz `kitchen-layout/strategies/renderers/<typ>.renderer.ts` + dodaj wpis w `cabinet-render-registry.ts`

---

## Historia zmian

| Data | Opis |
|------|------|
| 2026-03-23 | Fix #3: `cabinet-form.component` podzielony na 8 standalone sub-komponentów (sections/); TS: 1005→~550 linii, HTML: 953→~350 linii. Fix #4: `AppFormFieldComponent` + `section-base.css`. Fix #5: `TestMaterialRequestFactory` + `TestCabinetRequestFactory` w `support/`; 5 CalcFormula testów zaktualizowanych |
| 2026-03-22 | Refaktor SVG — wydzielenie strategii renderowania do `kitchen-layout/strategies/` (12 plików, komponent 1652→979 linii); metody `isFreestandingAppliance()`, `interruptsCountertop()`, `hasSegments()` w `KitchenCabinetTypeEnum` + `kitchen-state.model.ts` |
| 2026-03-21 | `BASE_FRIDGE` fix: mapper filtruje FRIDGE_BUILT_IN segment, preparer defensywny; fix "Front door too high" — `buildProjectWalls` mapuje segmenty dla BASE_FRIDGE; segment-visualizer z blokiem sekcji lodówki |
| 2026-03-21 | `BASE_FRIDGE` + szafka nad lodówką — segmenty FormArray (DOOR/OPEN_SHELF); FRIDGE_BUILT_IN auto-dodawany przez mapper/preparer; `SegmentedFrontCalcStrategy` dla lodówki z sekcjami górnymi |
| 2026-03-21 | Fix T1: szafka wisząca nad lodówką/słupkiem — `requiresCountertop()` zamiast `isBaseCabinet()`; lodówka wolnostojąca SVG (widok frontalny i z góry); usunięto "Półki" z BASE_FRIDGE |
| 2026-03-20 | Bugfixes `BASE_FRIDGE` po testach manualnych: `FridgeTwoDoorsStrategy`, tryb edycji, cokół SVG, blat SVG, pusty segment SVG, PlacementValidator, podwójna sekcja Półki, nóżki bez cokołu |
| 2026-03-19 | `BASE_FRIDGE` + `BASE_FRIDGE_FREESTANDING` — lodówka w zabudowie i wolnostojąca (1721 testów) |
| 2026-03-19 | `EDGE_BANDING` jako osobna kategoria pracy (wydzielona z `MILLING`); `OvenTrayCalculator` fix: OVEN_TRAY_FRONT przez `FrontCalcInterface.addFrontToList()` |
| 2026-03-19 | Usunięcie walidacji krok-50 ze wszystkich typów; `BASE_OVEN` separator SVG; `BASE_OVEN_FREESTANDING` nowe zakresy |
| 2026-03-19 | `OvenTrayCalculator` — płyty szuflady niskiej używają teraz `AbstractDrawerCalc.calcBoardsForSingleDrawer()` (poprawne wymiary i grubości per system: Antaro 16mm, Sevroll 18mm) |
| 2026-03-18 | `TALL_CABINET` fix: nóżki bez duplikatu, OVEN/MICROWAVE kolor SVG (srebrny), opis wysokości wnęki |
| 2026-03-18 | `BASE_OVEN` — prowadnica szuflady niskiej (LOW_DRAWER) z DrawerCalcFactory |
| 2026-03-18 | `BASE_OVEN_FREESTANDING` — synchronizacja walidacji BE/FE, ukrycie sekcji "Blat na wysokości" |
| 2026-03-16 | `BASE_OVEN` + `BASE_OVEN_FREESTANDING` — piekarnik w zabudowie i wolnostojący |
| 2026-03-16 | `TALL_CABINET` — segmenty OVEN i MICROWAVE (wnęki AGD w słupku) |
| 2026-03-15 | `CORNER_CABINET` Type A + Type B — narożna L-kształt i ślepy narożnik (130 testów) |
| 2026-03-15 | `CORNER_CABINET` — fix zawiasy BIFOLD (170°), nóżki 6 szt., widthB nullable |
| 2026-03-15 | `UserDimensionSettings` — wszystkie wymiary techniczne per użytkownik (usunięto enum) |
| 2026-03-13 | `UPPER_HOOD` — szafka wisząca na okap (FLAP/TWO_DOORS/OPEN, blenda wewnętrzna) |
| 2026-03-13 | `BASE_COOKTOP` fix: GAS `needBacks=false`, INDUCTION formula -100mm, gap warnings |
| 2026-03-13 | `BASE_COOKTOP` — szafka pod płytę grzewczą (GAS/INDUCTION, DRAWERS/DOORS) |
| 2026-03-08 | `BASE_DISHWASHER` + `BASE_DISHWASHER_FREESTANDING` — zmywarka w zabudowie i wolnostojąca |
| 2026-03-07 | `BASE_SINK` — szafka pod zlew z opcjonalną blendą maskującą |
| 2026-03-06 | `BOTTOM_ON_FLOOR` — dolny wieniec na podłodze (per szafka) |
| 2026-03-05 | Eksport Excel (EasyExcel) + auto-uwagi (puszki, nuty HDF) |
| 2026-03-04 | Maszyna stanów projektów + filtrowanie i sortowanie listy projektów |
| 2026-03-03 | Kalkulacja blatu (min 600mm głębokości, naddatek boczny, podział na segmenty) |

---

## Deweloper

Projekt rozwijany z pomocą Claude Code (Anthropic).
