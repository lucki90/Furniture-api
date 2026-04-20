package pl.lucki.furniture_api.domain.document.pdf;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.annotation.PostConstruct;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.kitchen.api.dto.response.PricingBreakdownResponse;

/**
 * Generates a professional client offer PDF for kitchen furniture projects.
 *
 * <p>Layout:
 * <pre>
 *  ┌──────────────────────────────────────────────────────────────────────┐
 *  │  [LOGO]  Firma Sp. z o.o.                  Oferta  30.03.2026      │
 *  │          ul. Przykładowa 1                                          │
 *  │          tel. 123 456 789  •  email@firma.pl                        │
 *  │  ═══════════ kolorowy pasek akcentowy (teal 3px) ═══════════════    │
 *  ├──────────────────────────────────────────────────────────────────────┤
 *  │  Przygotowano dla: Jan Kowalski  •  tel. 600...  •  jan@mail.pl    │
 *  ├──────────────────────────────────────────────────────────────────────┤
 *  │  Projekt: „Nazwa projektu"                                          │
 *  │  opis projektu tekstem...                                           │
 *  ├──────────────────────────────────────────────────────────────────────┤
 *  │  [Ilość szafek]    [Materiały i wykończenie]    [Okucia]            │
 *  ├──────────────────────────────────────────────────────────────────────┤
 *  │  Zestawienie Elementów                              Waluta: PLN     │
 *  │  Lp │ Nazwa │ Ilość │ J.m. │ (Cena) │ (Wartość)                    │
 *  │  ── SZAFKI DOLNE ───────────────────────────────────────────────    │
 *  │  1  │ Szafka dolna 40cm          │  2  │ szt. │ ...  │ ...         │
 *  │  ── SZAFKI GÓRNE ───────────────────────────────────────────────    │
 *  ├──────────────────────────────────────────────────────────────────────┤
 *  │  [Warunki — lewa]          │  ┌─────────────────────────────┐      │
 *  │  - Oferta ważna 14 dni     │  │ Mat. i komp.:    2 301 zł   │      │
 *  │  - Charakter poglądowy     │  │ Montaż:            530 zł   │      │
 *  │  - Ceny zawierają...       │  │─────────────────────────────│      │
 *  │                             │  │ Suma netto:      2 832 zł   │      │
 *  │  Uwagi dodatkowe:          │  │ Rabat 10%:        -283 zł   │      │
 *  │  (tekst uwag)              │  │═════════════════════════════│      │
 *  │                             │  │ ██ DO ZAPŁATY: 2 548 zł ██ │      │
 *  │                             │  └─────────────────────────────┘      │
 *  ├──────────────────────────────────────────────────────────────────────┤
 *  │  ─── Firma  •  tel. 123...  •  email@firma.pl ───                  │
 *  └──────────────────────────────────────────────────────────────────────┘
 * </pre>
 *
 * <p>Fonty: Roboto z classpath ({@code /fonts/Roboto-*.ttf}).
 * Fallback: Helvetica CP1250.
 *
 */
@Service
@Slf4j
public class OfferPdfService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final String PHONE_PREFIX = "tel. ";
    private static final String CONTACT_SEPARATOR = "  /  ";
    private static final String EM_DASH = "\u2014";

    // ── Design palette ──────────────────────────────────────────────────────
    private static final Color C_BLACK = new Color(33, 33, 33);
    private static final Color C_DARK = new Color(55, 65, 81);
    private static final Color C_MUTED = new Color(107, 114, 128);
    private static final Color C_LIGHT_BG = new Color(248, 250, 252);  // slate-50
    private static final Color C_ALT_ROW = new Color(249, 250, 251);  // gray-50
    private static final Color C_BORDER = new Color(226, 232, 240);  // slate-200
    private static final Color C_ACCENT = new Color(13, 148, 136);   // teal-600
    private static final Color C_ACCENT_BG = new Color(240, 253, 250);  // teal-50
    private static final Color C_RED = new Color(185, 28, 28);    // red-700
    private static final Color C_PRICE_BG = new Color(13, 148, 136);   // teal-600 (final price bg)
    private static final Color C_GROUP_BG = new Color(241, 245, 249);  // slate-100

    // ── Fonts (classpath) ───────────────────────────────────────────────────
    private static final String FONT_REGULAR = "/fonts/Roboto-Regular.ttf";
    private static final String FONT_BOLD = "/fonts/Roboto-Bold.ttf";

    private BaseFont bfNormal;
    private BaseFont bfBold;

    @PostConstruct
    void initFonts() {
        bfNormal = loadClasspathFont(FONT_REGULAR);
        bfBold = loadClasspathFont(FONT_BOLD);
        if (bfBold == null) {
            bfBold = bfNormal;
        }
        if (bfNormal == null) {
            log.warn("Roboto TTF not found in classpath. Place font files in src/main/resources/fonts/");
        } else {
            log.info("Loaded Roboto TTF from classpath for PDF generation.");
        }
    }

    private BaseFont loadClasspathFont(String resource) {
        try (InputStream is = getClass().getResourceAsStream(resource)) {
            if (is == null) {
                return null;
            }
            byte[] bytes = is.readAllBytes();
            return BaseFont.createFont(resource, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, bytes, null);
        } catch (IOException | DocumentException e) {
            log.debug("Cannot load font {}: {}", resource, e.getMessage());
            return null;
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  PUBLIC API
    // ═════════════════════════════════════════════════════════════════════════

    public byte[] generate(OfferContext ctx) {
        Objects.requireNonNull(ctx, "offer context cannot be null");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 40, 40, 36, 36);
        try {
            PdfWriter.getInstance(doc, out);
            doc.open();

            addHeader(doc, ctx);
            addAccentBar(doc);
            vspace(doc, 10f);

            if (hasClientData(ctx)) {
                addClientBar(doc, ctx);
                vspace(doc, 12f);
            }

            addProjectSection(doc, ctx);
            vspace(doc, 10f);

            if (hasSummaryData(ctx)) {
                addInfoTiles(doc, ctx);
                vspace(doc, 14f);
            }

            // TODO: simplified SVG floor-plan views per wall

            if (ctx.getCabinets() != null && !ctx.getCabinets().isEmpty()) {
                addCabinetTable(doc, ctx.getCabinets(), ctx.isShowCostDetails());
                vspace(doc, 14f);
            }

            addBottomSection(doc, ctx);
            vspace(doc, 12f);

            addFooter(doc, ctx);

        } catch (DocumentException e) {
            log.error("PDF generation failed for project: {}", ctx.getProjectName(), e);
            throw new IllegalStateException("PDF generation failed", e);
        } finally {
            doc.close();
        }
        return out.toByteArray();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  SECTION: HEADER (firma + data)
    // ═════════════════════════════════════════════════════════════════════════

    private void addHeader(Document doc, OfferContext ctx) throws DocumentException {
        PdfPTable header = new PdfPTable(2);
        header.setWidthPercentage(100);
        header.setWidths(new float[]{3f, 2f});

        // ── Left: company info ──────────────────────────────────────────────
        PdfPCell leftCell = new PdfPCell();
        leftCell.setBorder(Rectangle.NO_BORDER);
        leftCell.setPadding(0);

        if (ctx.getCompanyLogoBytes() != null && ctx.getCompanyLogoBytes().length > 0) {
            try {
                Image logo = Image.getInstance(ctx.getCompanyLogoBytes());
                logo.scaleToFit(120, 50);
                leftCell.addElement(logo);
            } catch (Exception e) {
                // Logo rendering failed (corrupted file?) — skip and continue with text
                log.warn("Failed to render company logo in PDF: {}", e.getMessage());
            }
        }

        if (hasText(ctx.getCompanyName())) {
            leftCell.addElement(new Paragraph(ctx.getCompanyName(), f(14, Font.BOLD, C_BLACK)));
        }
        if (hasText(ctx.getCompanyAddress())) {
            Paragraph addr = new Paragraph(ctx.getCompanyAddress(), f(9, Font.NORMAL, C_MUTED));
            addr.setSpacingBefore(2f);
            leftCell.addElement(addr);
        }
        // Phone + email on one line
        StringBuilder contactLine = new StringBuilder();
        if (hasText(ctx.getCompanyPhone())) {
            contactLine.append(PHONE_PREFIX).append(ctx.getCompanyPhone());
        }
        if (hasText(ctx.getCompanyEmail())) {
            if (!contactLine.isEmpty()) {
                contactLine.append(CONTACT_SEPARATOR);
            }
            contactLine.append(ctx.getCompanyEmail());
        }
        if (!contactLine.isEmpty()) {
            Paragraph contact = new Paragraph(contactLine.toString(), f(9, Font.NORMAL, C_MUTED));
            contact.setSpacingBefore(1f);
            leftCell.addElement(contact);
        }
        header.addCell(leftCell);

        // ── Right: "Oferta" + date ──────────────────────────────────────────
        PdfPCell rightCell = new PdfPCell();
        rightCell.setBorder(Rectangle.NO_BORDER);
        rightCell.setPadding(0);
        rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Paragraph ofertaLabel = new Paragraph("Oferta", f(22, Font.BOLD, C_BLACK));
        ofertaLabel.setAlignment(Element.ALIGN_RIGHT);
        rightCell.addElement(ofertaLabel);

        Paragraph dateP = new Paragraph(LocalDate.now().format(DATE_FMT), f(10, Font.NORMAL, C_MUTED));
        dateP.setAlignment(Element.ALIGN_RIGHT);
        dateP.setSpacingBefore(2f);
        rightCell.addElement(dateP);

        header.addCell(rightCell);
        doc.add(header);
    }

    /**
     * Colored accent bar (teal) — gives the document brand identity.
     */
    private void addAccentBar(Document doc) throws DocumentException {
        PdfPTable bar = new PdfPTable(1);
        bar.setWidthPercentage(100);
        bar.setSpacingBefore(8f);
        bar.setSpacingAfter(0f);
        PdfPCell c = new PdfPCell();
        c.setFixedHeight(3f);
        c.setBackgroundColor(C_ACCENT);
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(0);
        bar.addCell(c);
        doc.add(bar);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  SECTION: CLIENT BAR
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Single-row client bar with teal-tinted background. "Przygotowano dla: Jan Kowalski  /  tel. 555...  / jan@wp.pl"
     */
    private void addClientBar(Document doc, OfferContext ctx) throws DocumentException {
        StringBuilder sb = new StringBuilder("Przygotowano dla:  ");
        if (hasText(ctx.getClientName())) {
            sb.append(ctx.getClientName());
        }
        if (hasText(ctx.getClientPhone())) {
            if (sb.length() > 20) {
                sb.append("   /   ");
            }
            sb.append(PHONE_PREFIX).append(ctx.getClientPhone());
        }
        if (hasText(ctx.getClientEmail())) {
            if (sb.length() > 20) {
                sb.append("   /   ");
            }
            sb.append(ctx.getClientEmail());
        }

        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        PdfPCell cell = new PdfPCell(new Phrase(sb.toString(), f(10, Font.NORMAL, C_DARK)));
        cell.setBackgroundColor(C_ACCENT_BG);
        cell.setBorderColor(C_ACCENT);
        cell.setBorderWidth(0.5f);
        cell.setPadding(10f);
        table.addCell(cell);
        doc.add(table);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  SECTION: PROJECT DESCRIPTION
    // ═════════════════════════════════════════════════════════════════════════

    private void addProjectSection(Document doc, OfferContext ctx) throws DocumentException {
        Paragraph header = new Paragraph("Projekt: \u201e" + orDash(ctx.getProjectName()) + "\u201d",
                f(14, Font.BOLD, C_BLACK));
        header.setSpacingAfter(4f);
        doc.add(header);

        if (hasText(ctx.getProjectDescription())) {
            Paragraph desc = new Paragraph(ctx.getProjectDescription(), f(10, Font.NORMAL, C_DARK));
            desc.setLeading(14f);
            doc.add(desc);
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  SECTION: INFO TILES (always 3 columns)
    // ═════════════════════════════════════════════════════════════════════════

    private void addInfoTiles(Document doc, OfferContext ctx) throws DocumentException {
        String cabinetCount = buildCabinetCountValue(ctx);
        String materialsValue = buildMaterialsValue(ctx);
        String hardwareValue = buildHardwareValue(ctx);

        if (cabinetCount == null && materialsValue == null && hardwareValue == null) {
            return;
        }

        PdfPTable row = createInfoTilesRow();
        addInfoTileOrEmpty(row, "Ilo\u015b\u0107 szafek", cabinetCount);
        addInfoTileOrEmpty(row, "Materia\u0142y i wyko\u0144czenie", materialsValue);
        addInfoTileOrEmpty(row, "Okucia", hardwareValue);

        doc.add(row);
    }

    private String buildCabinetCountValue(OfferContext ctx) {
        return (ctx.getCabinets() != null && !ctx.getCabinets().isEmpty())
                ? buildCabinetCountLine(ctx.getCabinets())
                : null;
    }

    private String buildMaterialsValue(OfferContext ctx) {
        List<String> matParts = new ArrayList<>();
        if (hasText(ctx.getFrontDescription())) {
            matParts.add("Fronty: " + ctx.getFrontDescription());
        }
        if (hasText(ctx.getCountertopDescription())) {
            matParts.add("Blat: " + ctx.getCountertopDescription());
        }
        return matParts.isEmpty() ? null : String.join("\n", matParts);
    }

    private String buildHardwareValue(OfferContext ctx) {
        return hasText(ctx.getHardwareDescription()) ? ctx.getHardwareDescription() : null;
    }

    private PdfPTable createInfoTilesRow() {
        PdfPTable row = new PdfPTable(3);
        row.setWidthPercentage(100);
        return row;
    }

    private void addInfoTileOrEmpty(PdfPTable row, String label, String value) {
        row.addCell(value != null ? infoTile(label, value) : emptyTile());
    }

    private PdfPCell infoTile(String label, String value) {
        PdfPCell tile = new PdfPCell();
        tile.setBackgroundColor(C_LIGHT_BG);
        tile.setBorderColor(C_BORDER);
        tile.setBorderWidth(0.5f);
        tile.setPadding(10f);

        Paragraph lbl = new Paragraph(label, f(8, Font.NORMAL, C_MUTED));
        lbl.setSpacingAfter(3f);
        tile.addElement(lbl);

        Paragraph val = new Paragraph(value, f(10, Font.BOLD, C_BLACK));
        val.setLeading(13f);
        tile.addElement(val);

        return tile;
    }

    private PdfPCell emptyTile() {
        PdfPCell c = new PdfPCell(new Phrase(""));
        c.setBorder(Rectangle.NO_BORDER);
        return c;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  SECTION: CABINET TABLE (grouped, aggregated)
    // ═════════════════════════════════════════════════════════════════════════

    private void addCabinetTable(Document doc, List<OfferCabinetItem> items,
            boolean showPriceColumns) throws DocumentException {
        // Section label
        PdfPTable labelRow = new PdfPTable(2);
        labelRow.setWidthPercentage(100);
        labelRow.setSpacingAfter(4f);
        PdfPCell titleC = noBorderCell(new Phrase("Zestawienie Element\u00f3w", f(12, Font.BOLD, C_BLACK)));
        labelRow.addCell(titleC);
        PdfPCell currC = noBorderCell(new Phrase("Waluta: PLN", f(8, Font.NORMAL, C_MUTED)));
        currC.setHorizontalAlignment(Element.ALIGN_RIGHT);
        currC.setVerticalAlignment(Element.ALIGN_BOTTOM);
        labelRow.addCell(currC);
        doc.add(labelRow);

        // Determine columns: show price cols only when showPriceColumns=true
        int colCount = showPriceColumns ? 6 : 4;
        PdfPTable table = new PdfPTable(colCount);
        table.setWidthPercentage(100);
        if (showPriceColumns) {
            table.setWidths(new float[]{0.35f, 3.2f, 0.5f, 0.45f, 1f, 1f});
        } else {
            table.setWidths(new float[]{0.4f, 3.5f, 0.6f, 0.5f});
        }

        // Column headers
        colHeader(table, "Lp.");
        colHeader(table, "Nazwa i opis elementu");
        colHeader(table, "Ilo\u015b\u0107");
        colHeader(table, "J.m.");
        if (showPriceColumns) {
            colHeader(table, "Cena jedn.");
            colHeader(table, "Warto\u015b\u0107");
        }

        // Aggregate identical items per zone
        List<OfferCabinetItem> baseItems = aggregateByName(items, "BASE");
        List<OfferCabinetItem> upperItems = aggregateByName(items, "UPPER");
        List<OfferCabinetItem> fullItems = aggregateByName(items, "FULL");

        int lp = 1;
        if (!baseItems.isEmpty()) {
            groupRow(table, "SZAFKI DOLNE", colCount);
            lp = cabinetRows(table, baseItems, lp, showPriceColumns);
        }
        if (!upperItems.isEmpty()) {
            groupRow(table, "SZAFKI G\u00d3RNE", colCount);
            lp = cabinetRows(table, upperItems, lp, showPriceColumns);
        }
        if (!fullItems.isEmpty()) {
            groupRow(table, "S\u0141UPKI / ZABUDOWY", colCount);
            cabinetRows(table, fullItems, lp, showPriceColumns);
        }

        doc.add(table);
    }

    /**
     * Aggregates identical cabinet items (by displayName) within a zone. Sums quantities and averages unitPrice for
     * grouped items.
     */
    private List<OfferCabinetItem> aggregateByName(List<OfferCabinetItem> all, String zone) {
        // Key: displayName → [totalQty, totalPrice]
        Map<String, int[]> qtyMap = new LinkedHashMap<>();
        Map<String, BigDecimal> priceMap = new LinkedHashMap<>();
        for (OfferCabinetItem item : all) {
            if (!zone.equals(item.zone())) {
                continue;
            }
            qtyMap.computeIfAbsent(item.displayName(), k -> new int[]{0})[0] += item.quantity();
            if (item.unitPrice() != null) {
                priceMap.merge(item.displayName(), item.unitPrice(), BigDecimal::add);
            }
        }
        List<OfferCabinetItem> result = new ArrayList<>();
        qtyMap.forEach((name, arr) -> {
            int qty = arr[0];
            BigDecimal totalPrice = priceMap.get(name);
            // unitPrice = average per item (total / qty)
            BigDecimal avgPrice = (totalPrice != null && qty > 0)
                    ? totalPrice.divide(BigDecimal.valueOf(qty), 2, java.math.RoundingMode.HALF_UP)
                    : null;
            result.add(new OfferCabinetItem(name, qty, zone, avgPrice));
        });
        return result;
    }

    private void colHeader(PdfPTable table, String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, f(8, Font.BOLD, C_DARK)));
        c.setBackgroundColor(C_GROUP_BG);
        c.setBorderColor(C_BORDER);
        c.setBorderWidth(0.5f);
        c.setPadding(6f);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(c);
    }

    private void groupRow(PdfPTable table, String text, int colspan) {
        PdfPCell c = new PdfPCell(new Phrase(text, f(8.5f, Font.BOLD, C_DARK)));
        c.setColspan(colspan);
        c.setBackgroundColor(C_GROUP_BG);
        c.setBorderColor(C_BORDER);
        c.setBorderWidth(0.5f);
        c.setPadding(5f);
        c.setPaddingLeft(8f);
        table.addCell(c);
    }

    private int cabinetRows(PdfPTable table, List<OfferCabinetItem> items, int startLp, boolean showPrice) {
        int lp = startLp;
        for (OfferCabinetItem item : items) {
            Color bg = (lp % 2 == 0) ? C_ALT_ROW : Color.WHITE;

            dataCell(table, String.valueOf(lp), bg, Element.ALIGN_CENTER, C_MUTED);
            dataCell(table, item.displayName(), bg, Element.ALIGN_LEFT, C_BLACK);
            dataCell(table, String.valueOf(item.quantity()), bg, Element.ALIGN_CENTER, C_BLACK);
            dataCell(table, "szt.", bg, Element.ALIGN_CENTER, C_MUTED);

            if (showPrice) {
                if (item.unitPrice() != null) {
                    String unitStr = fmtPrice(item.unitPrice());
                    BigDecimal totalValue = item.unitPrice().multiply(BigDecimal.valueOf(item.quantity()));
                    String totalStr = fmtPrice(totalValue);
                    dataCell(table, unitStr, bg, Element.ALIGN_RIGHT, C_BLACK);
                    dataCell(table, totalStr, bg, Element.ALIGN_RIGHT, C_BLACK);
                } else {
                    dataCell(table, EM_DASH, bg, Element.ALIGN_RIGHT, C_MUTED);
                    dataCell(table, EM_DASH, bg, Element.ALIGN_RIGHT, C_MUTED);
                }
            }
            lp++;
        }
        return lp;
    }

    private void dataCell(PdfPTable table, String text, Color bg, int align, Color textColor) {
        PdfPCell c = new PdfPCell(new Phrase(text, f(9, Font.NORMAL, textColor)));
        c.setBackgroundColor(bg);
        c.setBorderColor(C_BORDER);
        c.setBorderWidth(0.5f);
        c.setPadding(6f);
        c.setHorizontalAlignment(align);
        table.addCell(c);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  SECTION: BOTTOM (terms left + pricing right)
    // ═════════════════════════════════════════════════════════════════════════

    private void addBottomSection(Document doc, OfferContext ctx) throws DocumentException {
        PricingBreakdownResponse p = ctx.getPricing();

        PdfPTable outer = new PdfPTable(2);
        outer.setWidthPercentage(100);
        outer.setWidths(new float[]{1.15f, 0.85f});

        // ── Left: terms + notes ──────────────────────────────────────────────
        PdfPCell leftCell = new PdfPCell();
        leftCell.setBorder(Rectangle.NO_BORDER);
        leftCell.setPaddingRight(16f);

        Paragraph termsLabel = new Paragraph("Warunki i uwagi:", f(10, Font.BOLD, C_BLACK));
        termsLabel.setSpacingAfter(6f);
        leftCell.addElement(termsLabel);

        String[] terms = {
                "Oferta wa\u017cna " + ctx.getOfferValidityDays() + " dni od daty wystawienia.",
                "Oferta ma charakter pogl\u0105dowy i mo\u017ce ulec zmianie po dok\u0142adnym pomiarze.",
                "Ceny zawieraj\u0105 materia\u0142, komponenty i prace monta\u017cowe.",
                "Podane wymiary szafek s\u0105 wymiarami zewn\u0119trznymi korpus\u00f3w."
        };
        for (String term : terms) {
            Paragraph tp = new Paragraph("  -  " + term, f(8.5f, Font.NORMAL, C_DARK));
            tp.setSpacingBefore(2f);
            tp.setLeading(12f);
            leftCell.addElement(tp);
        }

        if (hasText(p.getOfferNotes())) {
            Paragraph notesHdr = new Paragraph("Uwagi dodatkowe:", f(9, Font.BOLD, C_BLACK));
            notesHdr.setSpacingBefore(12f);
            leftCell.addElement(notesHdr);
            Paragraph notesTxt = new Paragraph(p.getOfferNotes(), f(9, Font.NORMAL, C_DARK));
            notesTxt.setSpacingBefore(3f);
            notesTxt.setLeading(12f);
            leftCell.addElement(notesTxt);
        }

        outer.addCell(leftCell);

        // ── Right: pricing summary in framed box ─────────────────────────────
        PdfPCell rightCell = new PdfPCell();
        rightCell.setBorder(Rectangle.BOX);
        rightCell.setBorderColor(C_BORDER);
        rightCell.setBorderWidth(0.5f);
        rightCell.setPadding(12f);

        if (ctx.isShowCostDetails()) {
            pricingLine(rightCell, "Materia\u0142y i komponenty:",
                    fmtPrice(safeAdd(p.getBoardsTotal(), p.getComponentsTotal())), false);
            pricingLine(rightCell, "Monta\u017c i prace:", fmtPrice(p.getJobsTotal()), false);
            pricingDivider(rightCell);
            pricingLine(rightCell, "Suma netto:", fmtPrice(p.getSubtotal()), true);
        }

        if (isPositive(p.getDiscountPct())) {
            // When cost details hidden, show nominal price before discount so client knows the base
            if (!ctx.isShowCostDetails()) {
                pricingLine(rightCell, "Cena przed rabatem:", fmtPrice(p.getSubtotal()), true);
            }

            vspaceParagraph(rightCell, 4f);
            Paragraph discLabel = new Paragraph("Rabat (" + fmtPct(p.getDiscountPct()) + "%)",
                    f(9, Font.NORMAL, C_ACCENT));
            rightCell.addElement(discLabel);
            Paragraph discAmt = new Paragraph("-" + fmtPrice(p.getDiscountAmount()), f(10, Font.BOLD, C_RED));
            discAmt.setAlignment(Element.ALIGN_RIGHT);
            rightCell.addElement(discAmt);

            pricingDivider(rightCell);
            pricingLine(rightCell, "Razem po rabacie:", fmtPrice(p.getAfterDiscount()), true);
        }

        // ── Final price row with colored background ──────────────────────────
        vspaceParagraph(rightCell, 6f);
        pricingDivider(rightCell);
        vspaceParagraph(rightCell, 2f);

        // Embedded table for the "Do zapłaty" block
        PdfPTable priceBlock = new PdfPTable(1);
        priceBlock.setWidthPercentage(100);

        PdfPCell priceLabelCell = new PdfPCell(new Phrase("Do zap\u0142aty:", f(10, Font.BOLD, Color.WHITE)));
        priceLabelCell.setBackgroundColor(C_PRICE_BG);
        priceLabelCell.setBorder(Rectangle.NO_BORDER);
        priceLabelCell.setPaddingTop(8f);
        priceLabelCell.setPaddingBottom(2f);
        priceLabelCell.setPaddingLeft(10f);
        priceLabelCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        priceBlock.addCell(priceLabelCell);

        PdfPCell priceValueCell = new PdfPCell(new Phrase(fmtPrice(p.getFinalPrice()), f(22, Font.BOLD, Color.WHITE)));
        priceValueCell.setBackgroundColor(C_PRICE_BG);
        priceValueCell.setBorder(Rectangle.NO_BORDER);
        priceValueCell.setPaddingTop(2f);
        priceValueCell.setPaddingBottom(10f);
        priceValueCell.setPaddingLeft(10f);
        priceValueCell.setPaddingRight(10f);
        priceValueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        priceBlock.addCell(priceValueCell);

        rightCell.addElement(priceBlock);

        outer.addCell(rightCell);
        doc.add(outer);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  SECTION: FOOTER
    // ═════════════════════════════════════════════════════════════════════════

    private void addFooter(Document doc, OfferContext ctx) throws DocumentException {
        thinLine(doc);

        StringBuilder sb = new StringBuilder();
        if (hasText(ctx.getCompanyName())) {
            sb.append(ctx.getCompanyName());
        }
        if (hasText(ctx.getCompanyPhone())) {
            if (!sb.isEmpty()) {
                sb.append(CONTACT_SEPARATOR);
            }
            sb.append(PHONE_PREFIX).append(ctx.getCompanyPhone());
        }
        if (hasText(ctx.getCompanyEmail())) {
            if (!sb.isEmpty()) {
                sb.append(CONTACT_SEPARATOR);
            }
            sb.append(ctx.getCompanyEmail());
        }
        if (!sb.isEmpty()) {
            Paragraph footer = new Paragraph(sb.toString(), f(8, Font.NORMAL, C_MUTED));
            footer.setAlignment(Element.ALIGN_CENTER);
            doc.add(footer);
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  PRICING HELPERS
    // ═════════════════════════════════════════════════════════════════════════

    private void pricingLine(PdfPCell container, String label, String value, boolean bold) {
        PdfPTable row = new PdfPTable(2);
        try {
            row.setWidths(new float[]{1.4f, 1f});
        } catch (DocumentException exception) {
            log.debug("Cannot apply pricing row widths, using defaults: {}", exception.getMessage());
        }
        row.setWidthPercentage(100);

        Font lf = bold ? f(9, Font.BOLD, C_BLACK) : f(8.5f, Font.NORMAL, C_DARK);
        Font vf = bold ? f(10, Font.BOLD, C_BLACK) : f(9, Font.NORMAL, C_BLACK);

        PdfPCell lc = new PdfPCell(new Phrase(label, lf));
        lc.setBorder(Rectangle.NO_BORDER);
        lc.setPadding(2f);
        row.addCell(lc);

        PdfPCell vc = new PdfPCell(new Phrase(value, vf));
        vc.setBorder(Rectangle.NO_BORDER);
        vc.setPadding(2f);
        vc.setHorizontalAlignment(Element.ALIGN_RIGHT);
        row.addCell(vc);

        container.addElement(row);
    }

    private void pricingDivider(PdfPCell container) {
        PdfPTable div = new PdfPTable(1);
        div.setWidthPercentage(100);
        div.setSpacingBefore(4f);
        div.setSpacingAfter(4f);
        PdfPCell line = new PdfPCell();
        line.setBorder(Rectangle.BOTTOM);
        line.setBorderColor(C_BORDER);
        line.setBorderWidth(0.5f);
        line.setFixedHeight(1f);
        line.setPadding(0);
        div.addCell(line);
        container.addElement(div);
    }

    private void vspaceParagraph(PdfPCell container, float points) {
        Paragraph sp = new Paragraph(" ");
        sp.setSpacingBefore(points / 2f);
        sp.setSpacingAfter(points / 2f);
        container.addElement(sp);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  GENERIC HELPERS
    // ═════════════════════════════════════════════════════════════════════════

    private String buildCabinetCountLine(List<OfferCabinetItem> items) {
        long base = items.stream().filter(i -> "BASE".equals(i.zone())).count();
        long upper = items.stream().filter(i -> "UPPER".equals(i.zone())).count();
        long full = items.stream().filter(i -> "FULL".equals(i.zone())).count();
        long total = items.size();

        StringBuilder sb = new StringBuilder(String.valueOf(total));
        appendCabinetTypeBreakdown(sb, base, upper, full);
        return sb.toString();
    }

    private void appendCabinetTypeBreakdown(StringBuilder sb, long base, long upper, long full) {
        if (base <= 0 && upper <= 0 && full <= 0) {
            return;
        }

        sb.append(" (");
        boolean hasPrevious = false;
        hasPrevious = appendCabinetTypePart(sb, hasPrevious, base, " doln", "a", "e", "ych");
        hasPrevious = appendCabinetTypePart(sb, hasPrevious, upper, " g\u00f3rn", "a", "e", "ych");
        appendCabinetTypePart(sb, hasPrevious, full, " s\u0142up", "ek", "ki", "k\u00f3w");
        sb.append(")");
    }

    private boolean appendCabinetTypePart(
            StringBuilder sb,
            boolean hasPrevious,
            long count,
            String root,
            String singularSuffix,
            String fewSuffix,
            String manySuffix) {
        if (count <= 0) {
            return hasPrevious;
        }
        if (hasPrevious) {
            sb.append(", ");
        }
        sb.append(count).append(root).append(polishCountSuffix(count, singularSuffix, fewSuffix, manySuffix));
        return true;
    }

    private String polishCountSuffix(long count, String singular, String few, String many) {
        if (count == 1) {
            return singular;
        }
        if (count < 5) {
            return few;
        }
        return many;
    }

    private PdfPCell noBorderCell(Phrase phrase) {
        PdfPCell c = new PdfPCell(phrase);
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(2f);
        return c;
    }

    private void thinLine(Document doc) throws DocumentException {
        PdfPTable rule = new PdfPTable(1);
        rule.setWidthPercentage(100);
        rule.setSpacingBefore(2f);
        rule.setSpacingAfter(4f);
        PdfPCell c = new PdfPCell();
        c.setBorder(Rectangle.BOTTOM);
        c.setBorderColor(C_BORDER);
        c.setBorderWidth(0.5f);
        c.setFixedHeight(1f);
        c.setPadding(0);
        rule.addCell(c);
        doc.add(rule);
    }

    private void vspace(Document doc, float points) throws DocumentException {
        Paragraph sp = new Paragraph(" ");
        sp.setSpacingBefore(points / 2f);
        sp.setSpacingAfter(points / 2f);
        doc.add(sp);
    }

    // ─── Font factory ────────────────────────────────────────────────────────

    private Font f(float size, int style, Color color) {
        BaseFont base;
        if ((style & Font.BOLD) != 0 && bfBold != null) {
            base = bfBold;
        } else if (bfNormal != null) {
            base = bfNormal;
        } else {
            return FontFactory.getFont(FontFactory.HELVETICA, "Cp1250", false, size, style, color);
        }
        return new Font(base, size, style, color);
    }

    // ─── Formatting ──────────────────────────────────────────────────────────

    private String fmtPrice(BigDecimal v) {
        if (v == null) {
            return "0,00 z\u0142";
        }
        String raw = String.format("%,.2f", v);
        return raw.replace(",", "X").replace(".", ",").replace("X", ".") + "\u00a0z\u0142";
    }

    private String fmtPct(BigDecimal v) {
        return v == null ? "0" : v.stripTrailingZeros().toPlainString();
    }

    private BigDecimal safeAdd(BigDecimal a, BigDecimal b) {
        return (a != null ? a : BigDecimal.ZERO).add(b != null ? b : BigDecimal.ZERO);
    }

    private boolean isPositive(BigDecimal v) {
        return v != null && v.compareTo(BigDecimal.ZERO) > 0;
    }

    private boolean hasText(String s) {
        return s != null && !s.isBlank();
    }

    private String orDash(String s) {
        return hasText(s) ? s : EM_DASH;
    }

    private boolean hasClientData(OfferContext ctx) {
        return hasText(ctx.getClientName()) || hasText(ctx.getClientPhone()) || hasText(ctx.getClientEmail());
    }

    private boolean hasSummaryData(OfferContext ctx) {
        return (ctx.getCabinets() != null && !ctx.getCabinets().isEmpty())
                || hasText(ctx.getFrontDescription())
                || hasText(ctx.getCountertopDescription())
                || hasText(ctx.getHardwareDescription());
    }
}
