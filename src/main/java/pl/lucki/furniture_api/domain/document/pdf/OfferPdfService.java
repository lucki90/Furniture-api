package pl.lucki.furniture_api.domain.document.pdf;

import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.ACCENT;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.BORDER;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.MUTED;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.SURFACE;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.TEXT;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.TEXT_SECONDARY;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.ListItem;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.annotation.PostConstruct;
import java.io.ByteArrayOutputStream;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Oferta PDF dla klienta. Kolejność sekcji: nagłówek firmy z datą i terminem ważności, klient i projekt, kafelki
 * (szafki, materiały, okucia), zestawienie elementów z „Razem netto”, podsumowanie ceny tuż pod tabelą, warunki
 * i uwagi, miejsce na akceptację, a na końcu opcjonalna strona „Widoki poglądowe” ({@link OfferViewsSection}).
 * Stopka każdej strony: dane firmy i „Strona X z Y”.
 *
 * <p>Formaty liczb: {@link OfferFormat}; paleta i fonty: {@link OfferPdfStyle}; tabela: {@link OfferCabinetTable}.</p>
 */
@Service
@Slf4j
public class OfferPdfService {

    private static final float MARGIN_HORIZONTAL = 42f;
    private static final float MARGIN_TOP = 38f;
    private static final float MARGIN_BOTTOM = 56f;
    private static final String SEPARATOR = "   ·   ";

    private final Clock clock;
    private OfferPdfStyle style;

    public OfferPdfService() {
        this(Clock.systemDefaultZone());
    }

    OfferPdfService(Clock clock) {
        this.clock = clock;
    }

    @PostConstruct
    void initFonts() {
        style = OfferPdfStyle.loadFromClasspath();
    }

    public byte[] generate(OfferContext ctx) {
        Objects.requireNonNull(ctx, "offer context cannot be null");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, MARGIN_HORIZONTAL, MARGIN_HORIZONTAL, MARGIN_TOP, MARGIN_BOTTOM);
        try {
            PdfWriter writer = PdfWriter.getInstance(doc, out);
            writer.setPageEvent(new FooterEvent(footerContact(ctx)));
            doc.open();

            addHeader(doc, ctx);
            addPartiesBand(doc, ctx);
            addInfoTiles(doc, ctx);
            if (ctx.getCabinets() != null && !ctx.getCabinets().isEmpty()) {
                addSectionTitle(doc, "Zestawienie elementów",
                        ctx.isShowCostDetails() ? "Ceny netto w PLN" : null);
                doc.add(new OfferCabinetTable(style).build(ctx.getCabinets(), ctx.isShowCostDetails()));
            }
            doc.add(new OfferPriceSummary(style).build(ctx.getPricing(), ctx.isShowCostDetails()));
            addTerms(doc, ctx);
            addAcceptance(doc);
            new OfferViewsSection(style).addTo(doc, ctx.getViews());
        } catch (DocumentException e) {
            log.error("PDF generation failed for project: {}", ctx.getProjectName(), e);
            throw new IllegalStateException("PDF generation failed", e);
        } finally {
            doc.close();
        }
        return out.toByteArray();
    }

    // ── Nagłówek ────────────────────────────────────────────────────────────

    private void addHeader(Document doc, OfferContext ctx) throws DocumentException {
        PdfPTable header = new PdfPTable(2);
        header.setWidthPercentage(100);
        header.setWidths(new float[]{3f, 2f});

        PdfPCell company = borderless();
        addLogo(company, ctx.getCompanyLogoBytes());
        if (hasText(ctx.getCompanyName())) {
            company.addElement(paragraph(ctx.getCompanyName(), style.bold(14, TEXT), 0f));
        }
        if (hasText(ctx.getCompanyAddress())) {
            company.addElement(paragraph(ctx.getCompanyAddress(), style.regular(8.5f, MUTED), 2f));
        }
        String contact = joinNonBlank(SEPARATOR, phone(ctx.getCompanyPhone()), ctx.getCompanyEmail());
        if (!contact.isEmpty()) {
            company.addElement(paragraph(contact, style.regular(8.5f, MUTED), 1f));
        }
        header.addCell(company);

        LocalDate today = LocalDate.now(clock);
        PdfPCell offer = borderless();
        offer.addElement(rightAligned(paragraph("Oferta", style.bold(24, TEXT), 0f)));
        offer.addElement(rightAligned(labelValue("Data:  ", OfferFormat.date(today), 4f)));
        offer.addElement(rightAligned(labelValue("Ważna do:  ",
                OfferFormat.date(today.plusDays(ctx.getOfferValidityDays())), 1f)));
        header.addCell(offer);
        doc.add(header);

        PdfPTable accent = new PdfPTable(1);
        accent.setWidthPercentage(100);
        accent.setSpacingBefore(10f);
        PdfPCell bar = new PdfPCell();
        bar.setFixedHeight(3f);
        bar.setBackgroundColor(ACCENT);
        bar.setBorder(Rectangle.NO_BORDER);
        accent.addCell(bar);
        doc.add(accent);
    }

    private void addLogo(PdfPCell cell, byte[] logoBytes) {
        if (logoBytes == null || logoBytes.length == 0) {
            return;
        }
        try {
            Image logo = Image.getInstance(logoBytes);
            logo.scaleToFit(130, 48);
            logo.setSpacingAfter(4f);
            cell.addElement(logo);
        } catch (Exception e) {
            // Uszkodzony plik logo nie może zablokować oferty — pomijamy logo i zostawiamy dane tekstowe.
            log.warn("Failed to render company logo in PDF: {}", e.getMessage());
        }
    }

    private Paragraph labelValue(String label, String value, float spacingBefore) {
        Paragraph paragraph = new Paragraph();
        paragraph.add(new Chunk(label, style.regular(9, MUTED)));
        paragraph.add(new Chunk(value, style.medium(9, TEXT)));
        paragraph.setSpacingBefore(spacingBefore);
        return paragraph;
    }

    // ── Klient i projekt ────────────────────────────────────────────────────

    private void addPartiesBand(Document doc, OfferContext ctx) throws DocumentException {
        boolean withClient = hasText(ctx.getClientName()) || hasText(ctx.getClientPhone())
                || hasText(ctx.getClientEmail());
        PdfPTable band = new PdfPTable(withClient ? 2 : 1);
        band.setWidthPercentage(100);
        band.setSpacingBefore(14f);
        if (withClient) {
            band.setWidths(new float[]{1f, 1.55f});
            PdfPCell client = card();
            client.addElement(eyebrow("Przygotowano dla"));
            if (hasText(ctx.getClientName())) {
                client.addElement(paragraph(ctx.getClientName(), style.bold(11, TEXT), 3f));
            }
            for (String line : List.of(phone(ctx.getClientPhone()), nullToEmpty(ctx.getClientEmail()))) {
                if (!line.isEmpty()) {
                    client.addElement(paragraph(line, style.regular(9, TEXT_SECONDARY), 2f));
                }
            }
            band.addCell(client);
        }

        PdfPCell project = card();
        project.addElement(eyebrow("Projekt"));
        project.addElement(paragraph(hasText(ctx.getProjectName()) ? ctx.getProjectName() : "—",
                style.bold(12, TEXT), 3f));
        if (hasText(ctx.getProjectDescription())) {
            Paragraph description = paragraph(ctx.getProjectDescription(), style.regular(9, TEXT_SECONDARY), 4f);
            description.setLeading(12.5f);
            project.addElement(description);
        }
        band.addCell(project);
        doc.add(band);
    }

    // ── Kafelki ─────────────────────────────────────────────────────────────

    private void addInfoTiles(Document doc, OfferContext ctx) throws DocumentException {
        List<String[]> tiles = new ArrayList<>();
        if (ctx.getCabinets() != null && !ctx.getCabinets().isEmpty()) {
            tiles.add(new String[]{"Szafki", cabinetCountLine(ctx.getCabinets())});
        }
        String materials = joinNonBlank("\n",
                prefixed("Fronty: ", ctx.getFrontDescription()), prefixed("Blat: ", ctx.getCountertopDescription()));
        if (!materials.isEmpty()) {
            tiles.add(new String[]{"Materiały i wykończenie", materials});
        }
        if (hasText(ctx.getHardwareDescription())) {
            tiles.add(new String[]{"Okucia", ctx.getHardwareDescription()});
        }
        if (tiles.isEmpty()) {
            return;
        }

        PdfPTable row = new PdfPTable(3);
        row.setWidthPercentage(100);
        row.setSpacingBefore(8f);
        for (int index = 0; index < 3; index++) {
            if (index >= tiles.size()) {
                row.addCell(borderless());
                continue;
            }
            PdfPCell tile = card();
            tile.addElement(eyebrow(tiles.get(index)[0]));
            Paragraph value = paragraph(tiles.get(index)[1], style.medium(9.5f, TEXT), 3f);
            value.setLeading(12.5f);
            tile.addElement(value);
            row.addCell(tile);
        }
        doc.add(row);
    }

    // ── Warunki, uwagi i akceptacja ─────────────────────────────────────────

    /** Nagłówek z listą warunków to jeden blok (bez sierot na dole strony); długie uwagi mogą przejść dalej. */
    private void addTerms(Document doc, OfferContext ctx) throws DocumentException {
        PdfPTable block = new PdfPTable(1);
        block.setWidthPercentage(100);
        block.setSpacingBefore(16f);
        block.setKeepTogether(true);
        PdfPCell content = borderless();
        content.addElement(paragraph("Warunki oferty", style.bold(12, TEXT), 0f));
        com.lowagie.text.List terms = new com.lowagie.text.List(com.lowagie.text.List.UNORDERED, 11f);
        terms.setListSymbol(new Chunk("•", style.bold(9, ACCENT)));
        for (String term : List.of(
                "Oferta ważna " + ctx.getOfferValidityDays() + " dni od daty wystawienia.",
                "Oferta ma charakter poglądowy i może ulec zmianie po dokładnym pomiarze.",
                "Ceny zawierają materiał, komponenty i prace montażowe.",
                "Podane wymiary szafek są wymiarami zewnętrznymi korpusów.")) {
            ListItem item = new ListItem(term, style.regular(9, TEXT_SECONDARY));
            item.setLeading(13f);
            terms.add(item);
        }
        content.addElement(paragraph(" ", style.regular(3, TEXT), 0f));
        content.addElement(terms);
        block.addCell(content);
        doc.add(block);

        String notes = ctx.getPricing().getOfferNotes();
        if (hasText(notes)) {
            doc.add(paragraph("Uwagi", style.bold(9.5f, TEXT), 10f));
            Paragraph text = paragraph(notes, style.regular(9, TEXT_SECONDARY), 3f);
            text.setLeading(13f);
            doc.add(text);
        }
    }

    private void addAcceptance(Document doc) throws DocumentException {
        PdfPTable acceptance = new PdfPTable(3);
        acceptance.setWidthPercentage(100);
        acceptance.setWidths(new float[]{1f, 0.25f, 1f});
        acceptance.setSpacingBefore(34f);
        acceptance.setKeepTogether(true);
        acceptance.addCell(signatureCell("Data i podpis klienta"));
        acceptance.addCell(borderless());
        acceptance.addCell(signatureCell("Podpis wykonawcy"));
        doc.add(acceptance);
    }

    private PdfPCell signatureCell(String caption) {
        PdfPCell cell = new PdfPCell(new Phrase(caption, style.regular(8, MUTED)));
        cell.setBorder(Rectangle.TOP);
        cell.setBorderColorTop(TEXT_SECONDARY);
        cell.setBorderWidthTop(0.5f);
        cell.setPaddingTop(5f);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return cell;
    }

    // ── Elementy wspólne ────────────────────────────────────────────────────

    private void addSectionTitle(Document doc, String title, String note) throws DocumentException {
        PdfPTable heading = new PdfPTable(2);
        heading.setWidthPercentage(100);
        heading.setWidths(new float[]{3f, 1.4f});
        heading.setSpacingBefore(16f);
        heading.setSpacingAfter(2f);
        heading.setKeepTogether(true);
        PdfPCell titleCell = borderless();
        titleCell.setPhrase(new Phrase(title, style.bold(12, TEXT)));
        titleCell.setPaddingBottom(5f);
        heading.addCell(titleCell);
        PdfPCell noteCell = borderless();
        noteCell.setPhrase(new Phrase(note != null ? note : "", style.regular(8, MUTED)));
        noteCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        noteCell.setVerticalAlignment(Element.ALIGN_BOTTOM);
        noteCell.setPaddingBottom(6f);
        heading.addCell(noteCell);
        doc.add(heading);
    }

    private Paragraph eyebrow(String text) {
        return paragraph(text.toUpperCase(java.util.Locale.ROOT), style.bold(7, ACCENT), 0f);
    }

    private PdfPCell card() {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(SURFACE);
        cell.setBorderColor(BORDER);
        cell.setBorderWidth(0.5f);
        cell.setPadding(10f);
        cell.setPaddingTop(8f);
        return cell;
    }

    private static PdfPCell borderless() {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(0f);
        return cell;
    }

    private static Paragraph paragraph(String text, Font font, float spacingBefore) {
        Paragraph paragraph = new Paragraph(text, font);
        paragraph.setSpacingBefore(spacingBefore);
        return paragraph;
    }

    private static Paragraph rightAligned(Paragraph paragraph) {
        paragraph.setAlignment(Element.ALIGN_RIGHT);
        return paragraph;
    }

    private String cabinetCountLine(List<OfferCabinetItem> items) {
        int base = countZone(items, "BASE");
        int upper = countZone(items, "UPPER");
        int full = countZone(items, "FULL");
        String breakdown = joinNonBlank(", ",
                base > 0 ? base + " " + plural(base, "dolna", "dolne", "dolnych") : "",
                upper > 0 ? upper + " " + plural(upper, "górna", "górne", "górnych") : "",
                full > 0 ? full + " " + plural(full, "słupek", "słupki", "słupków") : "");
        int total = base + upper + full;
        return breakdown.isEmpty() ? String.valueOf(total) : total + " (" + breakdown + ")";
    }

    private static int countZone(List<OfferCabinetItem> items, String zone) {
        return items.stream().filter(item -> zone.equals(item.zone())).mapToInt(OfferCabinetItem::quantity).sum();
    }

    private static String plural(int count, String one, String few, String many) {
        if (count == 1) {
            return one;
        }
        int mod10 = count % 10;
        int mod100 = count % 100;
        return mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14) ? few : many;
    }

    private String footerContact(OfferContext ctx) {
        return joinNonBlank(SEPARATOR, ctx.getCompanyName(), phone(ctx.getCompanyPhone()), ctx.getCompanyEmail());
    }

    private static String phone(String phone) {
        return hasText(phone) ? "tel. " + phone : "";
    }

    private static String prefixed(String prefix, String value) {
        return hasText(value) ? prefix + value : "";
    }

    private static String joinNonBlank(String separator, String... parts) {
        return Stream.of(parts).filter(OfferPdfService::hasText).collect(Collectors.joining(separator));
    }

    private static String nullToEmpty(String value) {
        return value != null ? value : "";
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    /** Stopka: linia, dane firmy i „Strona X z Y” (liczba stron wpisywana do szablonu po zamknięciu dokumentu). */
    private final class FooterEvent extends PdfPageEventHelper {

        private static final float FOOTER_SIZE = 7.5f;

        private final String contact;
        private PdfTemplate totalPages;

        private FooterEvent(String contact) {
            this.contact = contact;
        }

        @Override
        public void onOpenDocument(PdfWriter writer, Document document) {
            totalPages = writer.getDirectContent().createTemplate(24f, 12f);
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte canvas = writer.getDirectContent();
            float lineY = document.bottom() - 12f;
            float textY = document.bottom() - 26f;

            canvas.saveState();
            canvas.setColorStroke(BORDER);
            canvas.setLineWidth(0.5f);
            canvas.moveTo(document.left(), lineY);
            canvas.lineTo(document.right(), lineY);
            canvas.stroke();
            canvas.restoreState();

            if (!contact.isEmpty()) {
                ColumnText.showTextAligned(canvas, Element.ALIGN_LEFT,
                        new Phrase(contact, style.regular(FOOTER_SIZE, MUTED)), document.left(), textY, 0f);
            }
            // Prawa krawędź „Strona N z” kończy się przed szablonem z liczbą stron (wpisaną przy zamknięciu).
            float totalX = document.right() - style.widthPoint("99", FOOTER_SIZE);
            ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT,
                    new Phrase("Strona " + writer.getPageNumber() + " z", style.regular(FOOTER_SIZE, MUTED)),
                    totalX - style.widthPoint(" ", FOOTER_SIZE), textY, 0f);
            canvas.addTemplate(totalPages, totalX, textY);
        }

        @Override
        public void onCloseDocument(PdfWriter writer, Document document) {
            ColumnText.showTextAligned(totalPages, Element.ALIGN_LEFT,
                    new Phrase(String.valueOf(writer.getPageNumber() - 1), style.regular(FOOTER_SIZE, MUTED)),
                    0f, 0f, 0f);
        }
    }
}
