package pl.lucki.furniture_api.domain.document.pdf;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import pl.lucki.furniture_api.kitchen.api.dto.response.PricingBreakdownResponse;

/**
 * Generuje przykładowe oferty PDF do przeglądu wizualnego — tylko na żądanie:
 * {@code mvn '-Dtest=OfferPdfSampleTest' '-Doffer.pdf.sampleDir=<katalog>' test}.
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

        Files.write(dir.resolve("oferta-pelna.pdf"), service.generate(fullOffer(true)));
        Files.write(dir.resolve("oferta-bez-szczegolow.pdf"), service.generate(fullOffer(false)));
    }

    private static OfferContext fullOffer(boolean showCostDetails) {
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
