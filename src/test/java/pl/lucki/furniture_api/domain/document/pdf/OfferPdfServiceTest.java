package pl.lucki.furniture_api.domain.document.pdf;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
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
