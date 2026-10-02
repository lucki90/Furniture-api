package pl.lucki.furniture_api.domain.document.pdf;

import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.ACCENT;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.BORDER;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.GROUP;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.MUTED;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.STRIPE;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.TEXT;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.TEXT_SECONDARY;

import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import java.awt.Color;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Tabela „Zestawienie elementów”: grupy stref (dolne, górne, słupki), identyczne szafki scalone w jeden wiersz,
 * a przy cenach — wiersz „Razem netto”, który odpowiada „Sumie netto” w podsumowaniu.
 */
final class OfferCabinetTable {

    private static final String[][] ZONES = {
            {"BASE", "Szafki dolne"},
            {"UPPER", "Szafki górne"},
            {"FULL", "Słupki i zabudowy"},
            {"EXTRA", "Blaty i wykończenia"}
    };

    private final OfferPdfStyle style;

    OfferCabinetTable(OfferPdfStyle style) {
        this.style = style;
    }

    PdfPTable build(List<OfferCabinetItem> items, boolean showPrices) throws DocumentException {
        int columns = showPrices ? 6 : 4;
        PdfPTable table = new PdfPTable(columns);
        table.setWidthPercentage(100);
        table.setSplitLate(false);
        table.setSplitRows(false);
        table.setWidths(showPrices
                ? new float[]{0.42f, 3.3f, 0.55f, 0.5f, 1.15f, 1.2f}
                : new float[]{0.45f, 3.7f, 0.65f, 0.55f});

        headerCell(table, "Lp.", Element.ALIGN_CENTER);
        headerCell(table, "Nazwa i opis elementu", Element.ALIGN_LEFT);
        headerCell(table, "Ilość", Element.ALIGN_CENTER);
        headerCell(table, "J.m.", Element.ALIGN_CENTER);
        if (showPrices) {
            headerCell(table, "Cena jedn.", Element.ALIGN_RIGHT);
            headerCell(table, "Wartość", Element.ALIGN_RIGHT);
        }
        table.setHeaderRows(1);

        int lp = 1;
        BigDecimal total = BigDecimal.ZERO;
        for (String[] zone : ZONES) {
            List<Row> rows = aggregate(items, zone[0]);
            if (rows.isEmpty()) {
                continue;
            }
            groupRow(table, zone[1], columns);
            for (Row row : rows) {
                addRow(table, row, lp++, showPrices);
                total = total.add(row.value() != null ? row.value() : BigDecimal.ZERO);
            }
        }
        if (showPrices) {
            totalRow(table, total);
        }
        return table;
    }

    /** Wiersz tabeli: identyczne szafki (ta sama nazwa i cena) w strefie. */
    private record Row(String name, int quantity, String unit, BigDecimal unitPrice, BigDecimal value) {
    }

    private List<Row> aggregate(List<OfferCabinetItem> items, String zone) {
        Map<String, Row> rows = new LinkedHashMap<>();
        for (OfferCabinetItem item : items) {
            if (!zone.equals(item.zone())) {
                continue;
            }
            String key = item.displayName() + "\u0000" + Objects.toString(item.unitPrice());
            BigDecimal value = item.unitPrice() != null
                    ? item.unitPrice().multiply(BigDecimal.valueOf(item.quantity()))
                    : null;
            rows.merge(key, new Row(item.displayName(), item.quantity(), item.unit(), item.unitPrice(), value),
                    (existing, added) -> new Row(existing.name(), existing.quantity() + added.quantity(),
                            existing.unit(), existing.unitPrice(), add(existing.value(), added.value())));
        }
        return new ArrayList<>(rows.values());
    }

    private void addRow(PdfPTable table, Row row, int lp, boolean showPrices) {
        Color background = lp % 2 == 0 ? STRIPE : Color.WHITE;
        dataCell(table, String.valueOf(lp), background, Element.ALIGN_CENTER, MUTED);
        dataCell(table, row.name(), background, Element.ALIGN_LEFT, TEXT);
        dataCell(table, String.valueOf(row.quantity()), background, Element.ALIGN_CENTER, TEXT);
        dataCell(table, row.unit() != null ? row.unit() : "szt.", background, Element.ALIGN_CENTER, MUTED);
        if (showPrices) {
            dataCell(table, row.unitPrice() != null ? OfferFormat.price(row.unitPrice()) : "—",
                    background, Element.ALIGN_RIGHT, row.unitPrice() != null ? TEXT : MUTED);
            dataCell(table, row.value() != null ? OfferFormat.price(row.value()) : "—",
                    background, Element.ALIGN_RIGHT, row.value() != null ? TEXT : MUTED);
        }
    }

    private void headerCell(PdfPTable table, String text, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, style.medium(8, TEXT_SECONDARY)));
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColorBottom(ACCENT);
        cell.setBorderWidthBottom(1f);
        cell.setPaddingTop(5f);
        cell.setPaddingBottom(6f);
        cell.setPaddingLeft(5f);
        cell.setPaddingRight(5f);
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(cell);
    }

    private void groupRow(PdfPTable table, String text, int columns) {
        PdfPCell cell = new PdfPCell(new Phrase(text.toUpperCase(java.util.Locale.ROOT), style.bold(7.5f, ACCENT)));
        cell.setColspan(columns);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColorBottom(BORDER);
        cell.setBorderWidthBottom(0.5f);
        cell.setPaddingTop(9f);
        cell.setPaddingBottom(4f);
        cell.setPaddingLeft(5f);
        table.addCell(cell);
    }

    private void dataCell(PdfPTable table, String text, Color background, int align, Color color) {
        PdfPCell cell = new PdfPCell(new Phrase(text, style.regular(9, color)));
        cell.setBackgroundColor(background);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColorBottom(BORDER);
        cell.setBorderWidthBottom(0.4f);
        cell.setPaddingTop(5f);
        cell.setPaddingBottom(6f);
        cell.setPaddingLeft(5f);
        cell.setPaddingRight(5f);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setHorizontalAlignment(align);
        table.addCell(cell);
    }

    private void totalRow(PdfPTable table, BigDecimal total) {
        PdfPCell label = new PdfPCell(new Phrase("Razem netto", style.bold(9.5f, TEXT)));
        label.setColspan(5);
        label.setBackgroundColor(GROUP);
        label.setBorder(Rectangle.NO_BORDER);
        label.setPadding(7f);
        label.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(label);

        PdfPCell value = new PdfPCell(new Phrase(OfferFormat.price(total), style.bold(9.5f, TEXT)));
        value.setBackgroundColor(GROUP);
        value.setBorder(Rectangle.NO_BORDER);
        value.setPadding(7f);
        value.setPaddingRight(5f); // jak komórki danych — kwoty w jednej linii
        value.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(value);
    }

    private static BigDecimal add(BigDecimal a, BigDecimal b) {
        if (a == null) {
            return b;
        }
        return b == null ? a : a.add(b);
    }
}
