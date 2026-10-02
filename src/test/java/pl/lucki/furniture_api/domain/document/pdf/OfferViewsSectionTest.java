package pl.lucki.furniture_api.domain.document.pdf;

import static org.assertj.core.api.Assertions.assertThat;

import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.api.dto.response.PricingBreakdownResponse;

@DisplayName("OfferViewsSection — strona „Widoki poglądowe” w ofercie PDF")
class OfferViewsSectionTest {

    private OfferPdfService service;

    @BeforeEach
    void setUp() {
        service = new OfferPdfService();
        service.initFonts();
    }

    @Test
    @DisplayName("bez widoków oferta nie ma strony widoków")
    void noViewsNoPage() throws IOException {
        byte[] pdf = service.generate(offer(List.of()));

        try (PdfReader reader = new PdfReader(pdf)) {
            assertThat(reader.getNumberOfPages()).isEqualTo(1);
            assertThat(text(reader, 1)).doesNotContain(OfferViewsSection.TITLE);
        }
    }

    @Test
    @DisplayName("widoki są na nowej stronie po akceptacji: tytuł, dopisek, podpisy i obrazy, dwa widoki na stronę")
    void viewsOnNewPages() throws IOException {
        byte[] pdf = service.generate(offer(List.of(
                new OfferView("Rzut z góry", TestPngs.drawing(1280, 1000)),
                new OfferView("Ściana główna — 3000 × 2600 mm", TestPngs.drawing(1600, 1300)),
                new OfferView("Ściana lewa — 2400 × 2600 mm", TestPngs.drawing(1400, 1300)))));

        try (PdfReader reader = new PdfReader(pdf)) {
            assertThat(reader.getNumberOfPages()).isEqualTo(3);
            assertThat(text(reader, 1)).contains("Data i podpis klienta").doesNotContain(OfferViewsSection.TITLE);
            assertThat(text(reader, 2))
                    .contains(OfferViewsSection.TITLE, "Rysunki poglądowe — wymiary do potwierdzenia przy pomiarze")
                    .contains("Rzut z góry", "Ściana główna — 3000 × 2600 mm")
                    .doesNotContain("Ściana lewa");
            assertThat(text(reader, 3)).contains("Ściana lewa — 2400 × 2600 mm", "Strona 3 z");
            assertThat(imageCount(reader, 2)).isEqualTo(2);
            assertThat(imageCount(reader, 3)).isEqualTo(1);
        }
    }

    private static OfferContext offer(List<OfferView> views) {
        return OfferContext.builder()
                .projectName("Kuchnia z widokami")
                .offerValidityDays(14)
                .cabinets(List.of(new OfferCabinetItem("Szafka dolna 60 cm", 1, "BASE", new BigDecimal("1000.00"))))
                .pricing(PricingBreakdownResponse.builder()
                        .boardsTotal(new BigDecimal("1000.00"))
                        .componentsTotal(BigDecimal.ZERO)
                        .jobsTotal(BigDecimal.ZERO)
                        .subtotal(new BigDecimal("1000.00"))
                        .discountPct(BigDecimal.ZERO)
                        .discountAmount(BigDecimal.ZERO)
                        .afterDiscount(new BigDecimal("1000.00"))
                        .finalPrice(new BigDecimal("1000.00"))
                        .build())
                .showCostDetails(false)
                .views(views)
                .build();
    }

    private static String text(PdfReader reader, int page) throws IOException {
        return new PdfTextExtractor(reader).getTextFromPage(page).replace(' ', ' ').replaceAll(" {2,}", " ");
    }

    private static long imageCount(PdfReader reader, int page) {
        com.lowagie.text.pdf.PdfDictionary resources = reader.getPageN(page)
                .getAsDict(com.lowagie.text.pdf.PdfName.RESOURCES);
        com.lowagie.text.pdf.PdfDictionary xObjects = resources != null
                ? resources.getAsDict(com.lowagie.text.pdf.PdfName.XOBJECT)
                : null;
        if (xObjects == null) {
            return 0;
        }
        return xObjects.getKeys().stream()
                .map(key -> (com.lowagie.text.pdf.PdfDictionary) com.lowagie.text.pdf.PdfReader.getPdfObject(
                        xObjects.get(key)))
                .filter(object -> com.lowagie.text.pdf.PdfName.IMAGE.equals(
                        object.getAsName(com.lowagie.text.pdf.PdfName.SUBTYPE)))
                .count();
    }
}
