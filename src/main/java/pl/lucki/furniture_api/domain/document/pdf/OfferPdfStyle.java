package pl.lucki.furniture_api.domain.document.pdf;

import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.pdf.BaseFont;
import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import lombok.extern.slf4j.Slf4j;

/**
 * Paleta i fonty oferty PDF. Fonty Roboto z classpath ({@code /fonts/Roboto-*.ttf}); bez nich — Helvetica CP1250.
 */
@Slf4j
final class OfferPdfStyle {

    static final Color TEXT = new Color(31, 41, 55);           // gray-800
    static final Color TEXT_SECONDARY = new Color(75, 85, 99); // gray-600
    static final Color MUTED = new Color(107, 114, 128);       // gray-500
    static final Color BORDER = new Color(226, 232, 240);      // slate-200
    static final Color SURFACE = new Color(248, 250, 252);     // slate-50
    static final Color STRIPE = new Color(250, 251, 252);
    static final Color GROUP = new Color(241, 245, 249);       // slate-100
    static final Color ACCENT = new Color(13, 148, 136);       // teal-600
    static final Color ACCENT_DARK = new Color(15, 118, 110);  // teal-700
    static final Color ACCENT_SOFT = new Color(240, 253, 250); // teal-50
    static final Color NEGATIVE = new Color(185, 28, 28);      // red-700

    private final BaseFont regular;
    private final BaseFont medium;
    private final BaseFont bold;

    private OfferPdfStyle(BaseFont regular, BaseFont medium, BaseFont bold) {
        this.regular = regular;
        this.medium = medium != null ? medium : bold;
        this.bold = bold != null ? bold : regular;
    }

    static OfferPdfStyle loadFromClasspath() {
        BaseFont regular = loadFont("/fonts/Roboto-Regular.ttf");
        if (regular == null) {
            log.warn("Roboto TTF not found in classpath. Place font files in src/main/resources/fonts/");
        }
        return new OfferPdfStyle(regular, loadFont("/fonts/Roboto-Medium.ttf"), loadFont("/fonts/Roboto-Bold.ttf"));
    }

    Font regular(float size, Color color) {
        return font(regular, size, Font.NORMAL, color);
    }

    Font medium(float size, Color color) {
        return font(medium, size, Font.NORMAL, color);
    }

    Font bold(float size, Color color) {
        return font(bold, size, Font.BOLD, color);
    }

    /** Szerokość tekstu w punktach (np. do wyrównania numeru strony w stopce). */
    float widthPoint(String text, float size) {
        return regular != null ? regular.getWidthPoint(text, size) : text.length() * size * 0.5f;
    }

    private Font font(BaseFont base, float size, int fallbackStyle, Color color) {
        if (base == null) {
            return FontFactory.getFont(FontFactory.HELVETICA, "Cp1250", false, size, fallbackStyle, color);
        }
        return new Font(base, size, Font.NORMAL, color);
    }

    private static BaseFont loadFont(String resource) {
        try (InputStream input = OfferPdfStyle.class.getResourceAsStream(resource)) {
            if (input == null) {
                return null;
            }
            return BaseFont.createFont(resource, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, input.readAllBytes(),
                    null);
        } catch (IOException | DocumentException e) {
            log.debug("Cannot load font {}: {}", resource, e.getMessage());
            return null;
        }
    }
}
