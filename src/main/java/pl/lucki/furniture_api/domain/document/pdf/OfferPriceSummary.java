package pl.lucki.furniture_api.domain.document.pdf;

import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.ACCENT;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.ACCENT_DARK;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.ACCENT_SOFT;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.BORDER;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.MUTED;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.NEGATIVE;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.TEXT;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.TEXT_SECONDARY;

import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import java.awt.Color;
import java.math.BigDecimal;
import pl.lucki.furniture_api.kitchen.api.dto.response.PricingBreakdownResponse;

/**
 * Podsumowanie ceny pod zestawieniem: składniki (gdy widoczne szczegóły kosztów), rabat i wyróżniony wiersz
 * „Do zapłaty”. Blok nie dzieli się między strony.
 */
final class OfferPriceSummary {

    private final OfferPdfStyle style;

    OfferPriceSummary(OfferPdfStyle style) {
        this.style = style;
    }

    PdfPTable build(PricingBreakdownResponse pricing, boolean showCostDetails) throws DocumentException {
        PdfPTable summary = new PdfPTable(2);
        summary.setWidthPercentage(52f);
        summary.setHorizontalAlignment(Element.ALIGN_RIGHT);
        summary.setWidths(new float[]{1f, 1.1f});
        summary.setSpacingBefore(12f);
        summary.setKeepTogether(true);

        boolean discount = isPositive(pricing.getDiscountPct());
        if (showCostDetails) {
            line(summary, "Materiały i komponenty",
                    OfferFormat.price(safeAdd(pricing.getBoardsTotal(), pricing.getComponentsTotal())), false, null);
            line(summary, "Montaż i prace", OfferFormat.price(pricing.getJobsTotal()), false, null);
            line(summary, "Suma netto", OfferFormat.price(pricing.getSubtotal()), true, null);
        } else if (discount) {
            line(summary, "Cena przed rabatem", OfferFormat.price(pricing.getSubtotal()), true, null);
        }
        if (discount) {
            line(summary, "Rabat " + OfferFormat.percent(pricing.getDiscountPct()) + "%",
                    OfferFormat.negativePrice(pricing.getDiscountAmount()), false, NEGATIVE);
            line(summary, "Razem po rabacie", OfferFormat.price(pricing.getAfterDiscount()), true, null);
        }

        summary.addCell(totalCell(new Phrase("DO ZAPŁATY", style.bold(9, ACCENT_DARK)), Element.ALIGN_LEFT));
        summary.addCell(totalCell(new Phrase(OfferFormat.price(pricing.getFinalPrice()), style.bold(16, ACCENT_DARK)),
                Element.ALIGN_RIGHT));
        if (pricing.getManualPriceOverride() != null) {
            PdfPCell note = new PdfPCell(new Phrase("Cena ustalona indywidualnie", style.regular(8, MUTED)));
            note.setColspan(2);
            note.setBorder(Rectangle.NO_BORDER);
            note.setPaddingTop(4f);
            note.setHorizontalAlignment(Element.ALIGN_RIGHT);
            summary.addCell(note);
        }
        return summary;
    }

    private void line(PdfPTable table, String label, String value, boolean strong, Color valueColor) {
        Font labelFont = strong ? style.bold(9.5f, TEXT) : style.regular(9, TEXT_SECONDARY);
        Font valueFont = strong ? style.bold(10, TEXT) : style.regular(9.5f, valueColor != null ? valueColor : TEXT);
        table.addCell(lineCell(new Phrase(label, labelFont), Element.ALIGN_LEFT, strong));
        table.addCell(lineCell(new Phrase(value, valueFont), Element.ALIGN_RIGHT, strong));
    }

    /** Cienki podział nad każdym wierszem i ten sam odstęp poziomy co w wierszu „Do zapłaty”. */
    private static PdfPCell lineCell(Phrase phrase, int align, boolean strong) {
        PdfPCell cell = new PdfPCell(phrase);
        cell.setBorder(Rectangle.TOP);
        cell.setBorderColorTop(BORDER);
        cell.setBorderWidthTop(0.5f);
        cell.setPaddingTop(strong ? 6f : 4f);
        cell.setPaddingBottom(strong ? 6f : 4f);
        cell.setPaddingLeft(9f);
        cell.setPaddingRight(9f);
        cell.setHorizontalAlignment(align);
        return cell;
    }

    private static PdfPCell totalCell(Phrase phrase, int align) {
        PdfPCell cell = new PdfPCell(phrase);
        cell.setBackgroundColor(ACCENT_SOFT);
        cell.setBorder(Rectangle.TOP);
        cell.setBorderColorTop(ACCENT);
        cell.setBorderWidthTop(1.5f);
        cell.setPadding(9f);
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return cell;
    }

    private static BigDecimal safeAdd(BigDecimal a, BigDecimal b) {
        return (a != null ? a : BigDecimal.ZERO).add(b != null ? b : BigDecimal.ZERO);
    }

    private static boolean isPositive(BigDecimal value) {
        return value != null && value.signum() > 0;
    }
}
