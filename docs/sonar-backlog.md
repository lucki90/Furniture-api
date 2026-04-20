# Sonar Backlog (working index)

Zrodlo: jednorazowy odczyt `issues-all.json` z dnia 2026-04-16.
Ten plik jest lekka lista robocza, aby nie parsowac ponownie calego JSON.

## Global summary

- Total issues: **290**
- Severity:
  - MAJOR: 131
  - MINOR: 100
  - CRITICAL: 34
  - INFO: 23
  - BLOCKER: 2

## Top rules (by count)

| Rule | Count |
|---|---:|
| java:S5778 | 85 |
| java:S6201 | 63 |
| java:S1135 | 21 |
| java:S120 | 18 |
| java:S1192 | 16 |
| java:S110 | 12 |
| java:S1172 | 9 |
| java:S3776 | 7 |
| java:S6809 | 7 |
| java:S6813 | 6 |

## Top files (by count)

| File | Count |
|---|---:|
| `src/main/java/pl/lucki/furniture_api/domain/document/pdf/OfferPdfService.java` | 14 |
| `src/test/java/pl/lucki/furniture_api/kitchen/domain/project/PlacementValidatorTest.java` | 11 |
| `src/test/java/pl/lucki/furniture_api/kitchen/domain/cabinet/validator/BaseSinkKitchenCabinetValidatorTest.java` | 11 |
| `src/test/java/pl/lucki/furniture_api/kitchen/domain/cabinet/validator/UpperCascadeKitchenCabinetValidatorTest.java` | 9 |
| `src/test/java/pl/lucki/furniture_api/kitchen/domain/cabinet/validator/UpperOneDoorKitchenCabinetValidatorTest.java` | 8 |
| `src/main/java/pl/lucki/furniture_api/infrastructure/exception/GeneralRestExceptionHandler.java` | 8 |
| `src/main/java/pl/lucki/furniture_api/kitchen/domain/countertop/CountertopCalculationService.java` | 7 |
| `src/main/java/pl/lucki/furniture_api/kitchen/domain/plinth/PlinthCalculationService.java` | 7 |
| `src/main/java/pl/lucki/furniture_api/kitchen/domain/user/UserSettingsService.java` | 7 |
| `src/main/java/pl/lucki/furniture_api/api/prices/UserComponentPriceService.java` | 4 |

## Current sprint: java:S6809

Status: `closed_verified`

| Status | Severity | Rule | File | Line | Note |
|---|---|---|---|---:|---|
| closed | CRITICAL | java:S6809 | `src/main/java/pl/lucki/furniture_api/api/prices/UserComponentPriceService.java` | 91 | verified in rescan: status CLOSED, resolution FIXED |
| closed | CRITICAL | java:S6809 | `src/main/java/pl/lucki/furniture_api/kitchen/domain/user/UserSettingsService.java` | 33 | verified in rescan: status CLOSED, resolution FIXED |
| closed | CRITICAL | java:S6809 | `src/main/java/pl/lucki/furniture_api/kitchen/domain/user/UserSettingsService.java` | 48 | verified in rescan: status CLOSED, resolution FIXED |
| closed | CRITICAL | java:S6809 | `src/main/java/pl/lucki/furniture_api/kitchen/domain/user/UserSettingsService.java` | 91 | verified in rescan: status CLOSED, resolution FIXED |
| closed | CRITICAL | java:S6809 | `src/main/java/pl/lucki/furniture_api/kitchen/domain/user/UserSettingsService.java` | 177 | verified in rescan: status CLOSED, resolution FIXED |
| closed | CRITICAL | java:S6809 | `src/main/java/pl/lucki/furniture_api/kitchen/domain/user/UserSettingsService.java` | 208 | verified in rescan: status CLOSED, resolution FIXED |
| closed | CRITICAL | java:S6809 | `src/main/java/pl/lucki/furniture_api/kitchen/domain/user/UserSettingsService.java` | 225 | verified in rescan: status CLOSED, resolution FIXED |

## Recently done

- `java:S1192` refactor started in:
  - `src/main/java/pl/lucki/furniture_api/api/admin/material/MaterialAdminController.java`
  - `src/main/java/pl/lucki/furniture_api/api/dictionary/CabinetDictionaryService.java`
  - `src/main/java/pl/lucki/furniture_api/domain/component/gasLift/GasLiftCalculator.java`
  - `src/main/java/pl/lucki/furniture_api/domain/document/pdf/OfferPdfService.java`
  - `src/main/java/pl/lucki/furniture_api/infrastructure/exception/GeneralRestExceptionHandler.java`
  - `src/main/java/pl/lucki/furniture_api/kitchen/domain/project/KitchenProjectManagementService.java`
  - `src/main/java/pl/lucki/furniture_api/kitchen/exception/KitchenLayoutException.java`

