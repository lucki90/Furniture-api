package pl.lucki.furniture_api.domain.document.pdf;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import pl.lucki.furniture_api.kitchen.api.dto.response.PricingBreakdownResponse;

/**
 * Generuje przykładowe oferty PDF do przeglądu wizualnego — tylko na żądanie:
 * {@code mvn '-Dtest=OfferPdfSampleTest' '-Doffer.pdf.sampleDir=<katalog>' test}. Opcjonalnie
 * {@code -Doffer.pdf.viewsDir=<katalog>} podaje obrazy PNG widoków (w kolejności nazw plików, podpis = nazwa pliku);
 * bez niego pełna oferta ma zastępcze rysunki.
 */
@EnabledIfSystemProperty(named = "offer.pdf.sampleDir", matches = ".+")
@DisplayName("OfferPdfService — przykładowe oferty do przeglądu")
class OfferPdfSampleTest {

    @Test
    void writeSampleOffers() throws IOException {
        OfferPdfService service = new OfferPdfService();
        service.initFonts();
        Path dir = Path.of(System.getProperty("offer.pdf.sampleDir"));
        Files.createDirectories(dir);

        Files.write(dir.resolve("oferta-pelna.pdf"), service.generate(fullOffer(true, sampleViews())));
        Files.write(dir.resolve("oferta-bez-szczegolow.pdf"), service.generate(fullOffer(false, List.of())));
    }

    private static List<OfferView> sampleViews() throws IOException {
        String viewsDir = System.getProperty("offer.pdf.viewsDir");
        if (viewsDir == null || viewsDir.isBlank()) {
            return List.of(
                    new OfferView("Rzut z góry", TestPngs.drawing(1280, 1000)),
                    new OfferView("Ściana główna — 3600 × 2600 mm", TestPngs.drawing(1600, 1250)),
                    new OfferView("Ściana lewa — 2400 × 2600 mm", TestPngs.drawing(1400, 1300)));
        }
        try (Stream<Path> files = Files.list(Path.of(viewsDir))) {
            List<Path> pngs = files.filter(path -> path.toString().endsWith(".png")).sorted().toList();
            List<OfferView> views = new ArrayList<>();
            for (Path png : pngs) {
                String name = png.getFileName().toString();
                views.add(new OfferView(name.substring(0, name.length() - ".png".length()), Files.readAllBytes(png)));
            }
            return views;
        }
    }

    private static OfferContext fullOffer(boolean showCostDetails, List<OfferView> views) {
        return OfferContext.builder()
                .projectName("Kuchnia Nowak — Wilanów")
                .projectDescription("Zabudowa w kształcie L z wyspą, fronty lakierowane w kolorze kaszmirowym, "
                        + "blat kompaktowy 12 mm. Montaż po wykonaniu glazury.")
                .clientName("Anna Nowak")
                .clientPhone("600 123 456")
                .clientEmail("anna.nowak@example.com")
                .companyName("Stolarnia Lucki")
                .companyAddress("ul. Stolarska 12, 05-500 Piaseczno")
                .companyPhone("501 222 333")
                .companyEmail("biuro@stolarnia.example")
                .offerValidityDays(14)
                .frontDescription("MDF lakierowany, kaszmir mat")
                .countertopDescription("Kompakt 12 mm, czarny")
                .hardwareDescription("Blum — zawiasy Clip Top, szuflady Legrabox")
                .cabinets(List.of(
                        cabinet("Szafka dolna z szufladami 60 cm", "BASE", "1890.00"),
                        cabinet("Szafka dolna z szufladami 60 cm", "BASE", "1890.00"),
                        cabinet("Szafka pod zlew 80 cm", "BASE", "1320.00"),
                        cabinet("Zmywarka w zabudowie 60 cm", "BASE", "640.00"),
                        cabinet("Szafka pod płytę grzewczą 90 cm", "BASE", "2140.00"),
                        cabinet("Szafka narożna 110 cm", "BASE", "2480.00"),
                        cabinet("Szafka wisząca 2-drzwiowa 80 cm", "UPPER", "980.00"),
                        cabinet("Szafka wisząca 2-drzwiowa 80 cm", "UPPER", "980.00"),
                        cabinet("Szafka wisząca z klapą do góry 60 cm", "UPPER", "1450.00"),
                        cabinet("Szafka słupkowa 60 cm", "FULL", "3260.00"),
                        cabinet("Lodówka w zabudowie 60 cm", "FULL", "2890.00"),
                        extra("Blat — ściana główna", "1640.00"),
                        extra("Blat — ściana lewa", "810.00"),
                        extra("Cokół — ściana główna", "380.00"),
                        extra("Łączenie blatów w narożniku", "150.00")))
                .showCostDetails(showCostDetails)
                .views(views)
                .pricing(PricingBreakdownResponse.builder()
                        // Ceny wierszy to udziały tych sum po narzutach — razem 22 900,00 zł jak „Suma netto”.
                        .boardsNet(new BigDecimal("9920.00"))
                        .markupMaterialsPct(new BigDecimal("25"))
                        .boardsMarkupAmount(new BigDecimal("2480.00"))
                        .boardsTotal(new BigDecimal("12400.00"))
                        .componentsNet(new BigDecimal("5130.43"))
                        .markupComponentsPct(new BigDecimal("15"))
                        .componentsMarkupAmount(new BigDecimal("769.57"))
                        .componentsTotal(new BigDecimal("5900.00"))
                        .jobsNet(new BigDecimal("4181.82"))
                        .markupJobsPct(new BigDecimal("10"))
                        .jobsMarkupAmount(new BigDecimal("418.18"))
                        .jobsTotal(new BigDecimal("4600.00"))
                        .subtotal(new BigDecimal("22900.00"))
                        .discountPct(new BigDecimal("5"))
                        .discountAmount(new BigDecimal("1145.00"))
                        .afterDiscount(new BigDecimal("21755.00"))
                        .finalPrice(new BigDecimal("21755.00"))
                        .offerNotes("Cena nie obejmuje sprzętu AGD ani zlewozmywaka. Termin realizacji: 6 tygodni od "
                                + "akceptacji projektu i wpłaty zaliczki 40%.")
                        .build())
                .build();
    }

    private static OfferCabinetItem cabinet(String name, String zone, String price) {
        return new OfferCabinetItem(name, 1, zone, new BigDecimal(price));
    }

    private static OfferCabinetItem extra(String name, String price) {
        return new OfferCabinetItem(name, 1, "EXTRA", new BigDecimal(price), "kpl.");
    }
}
