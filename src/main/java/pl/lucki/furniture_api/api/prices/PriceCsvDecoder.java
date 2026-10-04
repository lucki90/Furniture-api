package pl.lucki.furniture_api.api.prices;

import java.nio.charset.StandardCharsets;

/**
 * Dekodowanie treści plików CSV importowanych do cenników.
 */
final class PriceCsvDecoder {

    /**
     * UTF-8 BOM (bajty EF BB BF) po dekodowaniu — dodaje go m.in. Excel przy zapisie „CSV UTF-8”.
     */
    private static final char UTF8_BOM = '\uFEFF';

    private PriceCsvDecoder() {
    }

    /**
     * Dekoduje plik jako UTF-8 i usuwa jeden BOM z absolutnego początku treści, przed podziałem na wiersze.
     * String.trim() nie usuwa U+FEFF, więc bez tego nagłówek nie byłby rozpoznany, a pierwszy kod w wierszu danych
     * zawierałby BOM. U+FEFF w dalszej części pliku pozostaje bez zmian.
     */
    static String decodeUtf8(byte[] bytes) {
        String content = new String(bytes, StandardCharsets.UTF_8);
        return !content.isEmpty() && content.charAt(0) == UTF8_BOM ? content.substring(1) : content;
    }
}
