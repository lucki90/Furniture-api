package pl.lucki.furniture_api.domain.document.pdf;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formaty liczb i dat w ofercie PDF — polskie i niezależne od domyślnego locale JVM.
 *
 * <p>Kwoty: spacja nierozdzielająca jako separator tysięcy i przecinek dziesiętny, np. „1&nbsp;890,00&nbsp;zł”.</p>
 */
final class OfferFormat {

    static final String NBSP = "\u00a0";

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private OfferFormat() {
    }

    static String price(BigDecimal value) {
        BigDecimal amount = value != null ? value.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2);
        return decimalFormat("#,##0.00").format(amount) + NBSP + "zł";
    }

    /** Ujemna kwota z typograficznym minusem (np. rabat). */
    static String negativePrice(BigDecimal value) {
        return "\u2212" + price(value != null ? value.abs() : null);
    }

    static String percent(BigDecimal value) {
        if (value == null) {
            return "0";
        }
        return decimalFormat("0.##").format(value);
    }

    static String date(LocalDate date) {
        return date.format(DATE);
    }

    private static DecimalFormat decimalFormat(String pattern) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.ROOT);
        symbols.setGroupingSeparator('\u00a0');
        symbols.setDecimalSeparator(',');
        symbols.setMinusSign('-');
        DecimalFormat format = new DecimalFormat(pattern, symbols);
        format.setRoundingMode(RoundingMode.HALF_UP);
        return format;
    }
}
