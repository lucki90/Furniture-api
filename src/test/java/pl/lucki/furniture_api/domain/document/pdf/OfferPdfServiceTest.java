package pl.lucki.furniture_api.domain.document.pdf;

import static org.assertj.core.api.Assertions.assertThat;

import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.api.dto.response.PricingBreakdownResponse;

/**
 * Unit tests for OfferPdfService. Generates real PDF bytes via OpenPDF — no mocking of the PDF library. Verifies:
 * output is non-null, starts with PDF magic bytes, handles edge cases.
 */
@DisplayName("OfferPdfService")
class OfferPdfServiceTest {

    private OfferPdfService service;

    @BeforeEach
    void setUp() {
        service = new OfferPdfService();
        service.initFonts();
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private PricingBreakdownResponse fullBreakdown() {
        return PricingBreakdownResponse.builder()
                .boardsNet(new BigDecimal("1000.00"))
                .markupMaterialsPct(new BigDecimal("30"))
                .boardsMarkupAmount(new BigDecimal("300.00"))
                .boardsTotal(new BigDecimal("1300.00"))
                .componentsNet(new BigDecimal("500.00"))
                .markupComponentsPct(new BigDecimal("20"))
                .componentsMarkupAmount(new BigDecimal("100.00"))
                .componentsTotal(new BigDecimal("600.00"))
                .jobsNet(new BigDecimal("200.00"))
                .markupJobsPct(new BigDecimal("10"))
                .jobsMarkupAmount(new BigDecimal("20.00"))
                .jobsTotal(new BigDecimal("220.00"))
                .subtotal(new BigDecimal("2120.00"))
                .discountPct(new BigDecimal("5"))
                .discountAmount(new BigDecimal("106.00"))
                .afterDiscount(new BigDecimal("2014.00"))
                .manualPriceOverride(null)
                .finalPrice(new BigDecimal("2014.00"))
                .offerNotes("Kuchnia w zabudowie, front lakierowany biały mat.")
                .build();
    }

    private PricingBreakdownResponse zeroBreakdown() {
        return PricingBreakdownResponse.builder()
                .boardsNet(BigDecimal.ZERO)
                .markupMaterialsPct(BigDecimal.ZERO)
                .boardsMarkupAmount(BigDecimal.ZERO)
                .boardsTotal(BigDecimal.ZERO)
                .componentsNet(BigDecimal.ZERO)
                .markupComponentsPct(BigDecimal.ZERO)
                .componentsMarkupAmount(BigDecimal.ZERO)
                .componentsTotal(BigDecimal.ZERO)
                .jobsNet(BigDecimal.ZERO)
                .markupJobsPct(BigDecimal.ZERO)
                .jobsMarkupAmount(BigDecimal.ZERO)
                .jobsTotal(BigDecimal.ZERO)
                .subtotal(BigDecimal.ZERO)
                .discountPct(BigDecimal.ZERO)
                .discountAmount(BigDecimal.ZERO)
                .afterDiscount(BigDecimal.ZERO)
                .finalPrice(BigDecimal.ZERO)
                .build();
    }

    private OfferContext ctx(String projectName, String projectDescription, PricingBreakdownResponse pricing) {
        return OfferContext.builder()
                .projectName(projectName)
                .projectDescription(projectDescription)
                .offerValidityDays(14)
                .cabinets(java.util.List.of())
                .pricing(pricing)
                .showCostDetails(true)
                .build();
    }

    private List<OfferCabinetItem> manyDistinctCabinets(int count) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(index -> new OfferCabinetItem(
                        "Szafka testowa nr " + index + " z indywidualnym opisem elementu",
                        1,
                        "BASE",
                        new BigDecimal("123.45").add(BigDecimal.valueOf(index))))
                .toList();
    }

    // ── generate() — output validity ─────────────────────────────────────────

    @Nested
    @DisplayName("generate() — output validity")
    class OutputValidity {

        @Test
        @DisplayName("Zwraca niepuste bajty PDF")
        void returnsNonEmptyBytes() {
            byte[] result = service.generate(ctx("Kuchnia testowa", "Opis projektu", fullBreakdown()));
            assertThat(result).isNotNull().isNotEmpty();
        }

        @Test
        @DisplayName("Plik zaczyna się od sygnatury PDF (%PDF-)")
        void startsWith_PDF_magic_bytes() {
            byte[] result = service.generate(ctx("Kuchnia testowa", null, fullBreakdown()));
            String header = new String(result, 0, Math.min(5, result.length));
            assertThat(header).startsWith("%PDF-");
        }

        @Test
        @DisplayName("Rozmiar pliku > 1KB — zawiera rzeczywistą treść")
        void fileSizeAbove1KB() {
            byte[] result = service.generate(ctx("Projekt", null, fullBreakdown()));
            assertThat(result).hasSizeGreaterThan(1024);
        }

        @Test
        @DisplayName("Wielostronicowe zestawienie powtarza nagłówki kolumn na drugiej stronie")
        void multipageCabinetTable_repeatsColumnHeadersOnSecondPage() throws IOException {
            OfferContext multipageContext = OfferContext.builder()
                    .projectName("Wielostronicowa oferta testowa")
                    .projectDescription("Projekt zawiera wiele różnych pozycji, aby wymusić podział tabeli.")
                    .offerValidityDays(14)
                    .cabinets(manyDistinctCabinets(55))
                    .pricing(fullBreakdown())
                    .showCostDetails(true)
                    .build();

            byte[] result = service.generate(multipageContext);

            try (PdfReader reader = new PdfReader(result)) {
                assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(2);

                PdfTextExtractor extractor = new PdfTextExtractor(reader);
                String secondPageText = extractor.getTextFromPage(2);
                assertThat(secondPageText)
                        .contains("Lp.", "Nazwa i opis elementu", "Ilość", "J.m.", "Cena jedn.", "Wartość");

                for (int pageNumber = 1; pageNumber <= reader.getNumberOfPages(); pageNumber++) {
                    assertThat(extractor.getTextFromPage(pageNumber)).contains("Strona " + pageNumber);
                }
            }
        }

        @Test
        @DisplayName("Ukryte szczegóły kosztów nie usuwają ceny końcowej")
        void hiddenCostDetails_keepFinalPriceAndHideBreakdown() throws IOException {
            OfferContext hiddenCostContext = OfferContext.builder()
                    .projectName("Oferta bez szczegółów kosztowych")
                    .offerValidityDays(14)
                    .cabinets(List.of(new OfferCabinetItem(
                            "Szafka dolna 60 cm",
                            1,
                            "BASE",
                            new BigDecimal("1450.00"))))
                    .pricing(fullBreakdown())
                    .showCostDetails(false)
                    .build();

            byte[] result = service.generate(hiddenCostContext);

            try (PdfReader reader = new PdfReader(result)) {
                String text = new PdfTextExtractor(reader).getTextFromPage(1);
                assertThat(text)
                        .contains("DO ZAPŁATY", "Cena przed rabatem")
                        .doesNotContain("Cena jedn.", "Wartość", "Materiały i komponenty", "Montaż i prace",
                                "Suma netto", "Razem netto");
            }
        }
    }

    // ── generate() — układ i treść ──────────────────────────────────────────

    @Nested
    @DisplayName("generate() — układ i treść oferty")
    class LayoutAndContent {

        private String pageText(byte[] pdf, int page) throws IOException {
            try (PdfReader reader = new PdfReader(pdf)) {
                // Ekstraktor oddaje spację nierozdzielającą jako dwie spacje — porównujemy tekst ze zwykłymi spacjami.
                return new PdfTextExtractor(reader).getTextFromPage(page).replace('\u00a0', ' ').replaceAll(" {2,}", " ");
            }
        }

        private OfferContext withCabinets(List<OfferCabinetItem> cabinets) {
            return OfferContext.builder()
                    .projectName("Kuchnia testowa")
                    .offerValidityDays(14)
                    .cabinets(cabinets)
                    .pricing(fullBreakdown())
                    .showCostDetails(true)
                    .build();
        }

        @Test
        @DisplayName("kwoty w polskim formacie, identyczne szafki w jednym wierszu i „Razem netto” z sumą wierszy")
        void polishPricesAndTableTotal() throws IOException {
            byte[] pdf = service.generate(withCabinets(List.of(
                    new OfferCabinetItem("Szafka dolna 60 cm", 1, "BASE", new BigDecimal("1890.00")),
                    new OfferCabinetItem("Szafka dolna 60 cm", 1, "BASE", new BigDecimal("1890.00")),
                    new OfferCabinetItem("Szafka wisząca 80 cm", 1, "UPPER", new BigDecimal("980.00")))));

            assertThat(pageText(pdf, 1))
                    .contains("Szafka dolna 60 cm", "1 890,00 zł", "3 780,00 zł", "Razem netto", "4 760,00 zł")
                    .contains("SZAFKI DOLNE", "SZAFKI GÓRNE", "Ceny netto w PLN")
                    .doesNotContain("1 890.00");
        }

        @Test
        @DisplayName("blaty i wykończenia to osobna grupa w kompletach, poza liczbą szafek")
        void extrasGroupWithSetUnit() throws IOException {
            byte[] pdf = service.generate(withCabinets(List.of(
                    new OfferCabinetItem("Szafka dolna 60 cm", 1, "BASE", new BigDecimal("1890.00")),
                    new OfferCabinetItem("Blat — ściana główna", 1, "EXTRA", new BigDecimal("640.00"), "kpl."))));

            assertThat(pageText(pdf, 1))
                    .contains("BLATY I WYKOŃCZENIA", "Blat — ściana główna", "kpl.", "640,00 zł")
                    .contains("1 (1 dolna)", "Razem netto", "2 530,00 zł");
        }

        @Test
        @DisplayName("szafki o tej samej nazwie i innej cenie to osobne wiersze")
        void sameNameDifferentPriceStaysSeparate() throws IOException {
            byte[] pdf = service.generate(withCabinets(List.of(
                    new OfferCabinetItem("Szafka dolna 60 cm", 1, "BASE", new BigDecimal("1890.00")),
                    new OfferCabinetItem("Szafka dolna 60 cm", 1, "BASE", new BigDecimal("1990.00")))));

            assertThat(pageText(pdf, 1)).contains("1 890,00 zł", "1 990,00 zł", "3 880,00 zł");
        }

        @Test
        @DisplayName("nagłówek: data wystawienia i termin ważności z liczby dni ważności")
        void headerDatesFromClock() throws IOException {
            OfferPdfService fixedDateService = new OfferPdfService(
                    Clock.fixed(Instant.parse("2026-10-02T10:00:00Z"), ZoneId.of("Europe/Warsaw")));
            fixedDateService.initFonts();

            String text = pageText(fixedDateService.generate(withCabinets(List.of())), 1);

            assertThat(text).contains("Oferta", "Data:", "02.10.2026", "Ważna do:", "16.10.2026");
        }

        @Test
        @DisplayName("cena ustalona ręcznie ma notkę pod kwotą do zapłaty")
        void manualOverrideNote() throws IOException {
            PricingBreakdownResponse pricing = fullBreakdown();
            pricing.setManualPriceOverride(new BigDecimal("1900.00"));
            pricing.setFinalPrice(new BigDecimal("1900.00"));
            OfferContext context = OfferContext.builder()
                    .projectName("Kuchnia z ceną uzgodnioną")
                    .offerValidityDays(14)
                    .cabinets(List.of())
                    .pricing(pricing)
                    .build();

            assertThat(pageText(service.generate(context), 1))
                    .contains("DO ZAPŁATY", "1 900,00 zł", "Cena ustalona indywidualnie");
        }

        @Test
        @DisplayName("warunki, uwagi, miejsce na podpisy i stopka z numerem strony")
        void termsNotesAcceptanceAndFooter() throws IOException {
            String text = pageText(service.generate(ctx("Kuchnia", null, fullBreakdown())), 1);

            assertThat(text)
                    .contains("Warunki oferty", "Oferta ważna 14 dni od daty wystawienia.")
                    .contains("Uwagi", "Kuchnia w zabudowie, front lakierowany biały mat.")
                    .contains("Data i podpis klienta", "Podpis wykonawcy", "Strona 1 z");
        }
    }

    // ── generate() — edge cases ───────────────────────────────────────────────

    @Nested
    @DisplayName("generate() — edge cases")
    class EdgeCases {

        @Test
        @DisplayName("Opis projektu null — generuje się poprawnie (bez linii opisu)")
        void nullDescription_doesNotThrow() {
            byte[] result = service.generate(ctx("Kuchnia bez opisu", null, fullBreakdown()));
            assertThat(result).isNotEmpty();
            assertThat(new String(result, 0, 5)).startsWith("%PDF-");
        }

        @Test
        @DisplayName("Brak notatek ofertowych (null) — generuje się poprawnie")
        void nullOfferNotes_doesNotThrow() {
            PricingBreakdownResponse noNotes = fullBreakdown();
            noNotes.setOfferNotes(null);

            byte[] result = service.generate(ctx("Projekt", "Opis", noNotes));
            assertThat(result).isNotEmpty();
        }

        @Test
        @DisplayName("Puste notatki ofertowe (blank) — generuje się poprawnie")
        void blankOfferNotes_doesNotThrow() {
            PricingBreakdownResponse blankNotes = fullBreakdown();
            blankNotes.setOfferNotes("   ");

            byte[] result = service.generate(ctx("Projekt", null, blankNotes));
            assertThat(result).isNotEmpty();
        }

        @Test
        @DisplayName("Zerowe wartości kosztów — generuje się poprawnie (projekt bez szafek)")
        void allZeroCosts_doesNotThrow() {
            byte[] result = service.generate(ctx("Pusty projekt", null, zeroBreakdown()));
            assertThat(result).isNotEmpty();
            assertThat(new String(result, 0, 5)).startsWith("%PDF-");
        }

        @Test
        @DisplayName("Rabat 0% — wiersz rabatu nie pojawia się, ale PDF generuje się poprawnie")
        void zeroDiscount_doesNotThrow() {
            PricingBreakdownResponse noDiscount = fullBreakdown();
            noDiscount.setDiscountPct(BigDecimal.ZERO);
            noDiscount.setDiscountAmount(BigDecimal.ZERO);
            noDiscount.setAfterDiscount(noDiscount.getSubtotal());
            noDiscount.setFinalPrice(noDiscount.getSubtotal());

            byte[] result = service.generate(ctx("Projekt bez rabatu", null, noDiscount));
            assertThat(result).isNotEmpty();
        }

        @Test
        @DisplayName("Ręczne nadpisanie ceny — PDF generuje się poprawnie")
        void manualPriceOverride_doesNotThrow() {
            PricingBreakdownResponse withOverride = fullBreakdown();
            withOverride.setManualPriceOverride(new BigDecimal("9999.00"));
            withOverride.setFinalPrice(new BigDecimal("9999.00"));

            byte[] result = service.generate(ctx("Projekt z nadpisaniem", null, withOverride));
            assertThat(result).isNotEmpty();
        }

        @Test
        @DisplayName("Długa nazwa projektu — nie powoduje błędu PDF")
        void longProjectName_doesNotThrow() {
            String longName = "Bardzo długa nazwa projektu kuchni, która przekracza normalne długości tekstów w nagłówku dokumentu";
            byte[] result = service.generate(ctx(longName, null, fullBreakdown()));
            assertThat(result).isNotEmpty();
        }

        @Test
        @DisplayName("Długie notatki ofertowe (1999 znaków) — mieszczą się w sekcji uwag")
        void longOfferNotes_doesNotThrow() {
            PricingBreakdownResponse withLongNotes = fullBreakdown();
            withLongNotes.setOfferNotes("Uwagi: ".concat("x".repeat(1992)));

            byte[] result = service.generate(ctx("Projekt", null, withLongNotes));
            assertThat(result).isNotEmpty();
        }
    }

    // ── generate() — determinism ──────────────────────────────────────────────

    @Nested
    @DisplayName("generate() — determinism")
    class Determinism {

        @Test
        @DisplayName("Dwa wywołania z tymi samymi danymi dają pliki o zbliżonym rozmiarze")
        void twoCallsProduceSimilarSize() {
            PricingBreakdownResponse breakdown = fullBreakdown();
            byte[] first = service.generate(ctx("Kuchnia", "Opis", breakdown));
            byte[] second = service.generate(ctx("Kuchnia", "Opis", breakdown));

            // Rozmiary powinny być identyczne lub bardzo zbliżone (timestamp w PDF może minimalnie różnić)
            assertThat(Math.abs(first.length - second.length)).isLessThan(100);
        }
    }
}
