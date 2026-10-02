package pl.lucki.furniture_api.domain.document.pdf;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("OfferFormat — polskie formaty w ofercie")
class OfferFormatTest {

    private static final String NBSP = "\u00a0";

    @Test
    @DisplayName("kwota: spacja tysięcy, przecinek dziesiętny i „zł”, niezależnie od locale JVM")
    void priceIsPolishRegardlessOfDefaultLocale() {
        Locale previous = Locale.getDefault();
        try {
            for (Locale locale : new Locale[]{Locale.US, Locale.GERMANY, new Locale("pl", "PL")}) {
                Locale.setDefault(locale);
                assertThat(OfferFormat.price(new BigDecimal("1890"))).isEqualTo("1" + NBSP + "890,00" + NBSP + "zł");
                assertThat(OfferFormat.price(new BigDecimal("1234567.891")))
                        .isEqualTo("1" + NBSP + "234" + NBSP + "567,89" + NBSP + "zł");
            }
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    @DisplayName("brak kwoty to zero, rabat z minusem, procent bez zbędnych zer")
    void edgeValues() {
        assertThat(OfferFormat.price(null)).isEqualTo("0,00" + NBSP + "zł");
        assertThat(OfferFormat.negativePrice(new BigDecimal("1277"))).isEqualTo("\u22121" + NBSP + "277,00" + NBSP + "zł");
        assertThat(OfferFormat.percent(new BigDecimal("5.00"))).isEqualTo("5");
        assertThat(OfferFormat.percent(new BigDecimal("7.5"))).isEqualTo("7,5");
        assertThat(OfferFormat.date(LocalDate.of(2026, 10, 2))).isEqualTo("02.10.2026");
    }
}
