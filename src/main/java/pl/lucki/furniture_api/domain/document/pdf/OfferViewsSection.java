package pl.lucki.furniture_api.domain.document.pdf;

import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.BORDER;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.MUTED;
import static pl.lucki.furniture_api.domain.document.pdf.OfferPdfStyle.TEXT;

import com.lowagie.text.BadElementException;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import java.io.IOException;
import java.util.List;

/**
 * Strona „Widoki poglądowe” na końcu oferty: tytuł, dopisek o charakterze rysunków i kolejne widoki (podpis + obraz).
 * Widok nie dzieli się między strony; obraz jest skalowany do szerokości strony i wysokości mieszczącej dwa widoki.
 */
final class OfferViewsSection {

    static final String TITLE = "Widoki poglądowe";
    static final String DISCLAIMER = "Rysunki poglądowe — wymiary do potwierdzenia przy pomiarze. "
            + "Kolory i faktury nie odwzorowują materiałów.";

    private static final float MAX_IMAGE_HEIGHT = 300f;
    private static final float IMAGE_PADDING = 8f;

    private final OfferPdfStyle style;

    OfferViewsSection(OfferPdfStyle style) {
        this.style = style;
    }

    void addTo(Document doc, List<OfferView> views) throws DocumentException {
        if (views == null || views.isEmpty()) {
            return;
        }
        doc.newPage();
        doc.add(new Paragraph(TITLE, style.bold(12, TEXT)));
        Paragraph disclaimer = new Paragraph(DISCLAIMER, style.regular(8, MUTED));
        disclaimer.setSpacingBefore(2f);
        doc.add(disclaimer);

        float contentWidth = doc.right() - doc.left();
        for (OfferView view : views) {
            doc.add(viewBlock(view, contentWidth));
        }
    }

    private PdfPTable viewBlock(OfferView view, float contentWidth) throws DocumentException {
        PdfPTable block = new PdfPTable(1);
        block.setWidthPercentage(100);
        block.setSpacingBefore(12f);
        block.setKeepTogether(true);

        PdfPCell caption = new PdfPCell(new Phrase(view.title(), style.bold(9.5f, TEXT)));
        caption.setBorder(Rectangle.NO_BORDER);
        caption.setPadding(0f);
        caption.setPaddingBottom(5f);
        block.addCell(caption);

        PdfPCell picture = new PdfPCell(image(view, contentWidth - 2 * IMAGE_PADDING), false);
        picture.setBorderColor(BORDER);
        picture.setBorderWidth(0.5f);
        picture.setPadding(IMAGE_PADDING);
        picture.setHorizontalAlignment(Element.ALIGN_CENTER);
        block.addCell(picture);
        return block;
    }

    private static Image image(OfferView view, float maxWidth) throws DocumentException {
        try {
            Image image = Image.getInstance(view.png());
            image.scaleToFit(maxWidth, MAX_IMAGE_HEIGHT);
            image.setAlignment(Element.ALIGN_CENTER);
            return image;
        } catch (BadElementException | IOException e) {
            // OfferViewsDecoder sprawdził obraz wcześniej — tu błąd odczytu oznacza błąd generowania dokumentu.
            throw new DocumentException(e);
        }
    }
}
