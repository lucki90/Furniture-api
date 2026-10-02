package pl.lucki.furniture_api.domain.document.pdf;

import com.lowagie.text.Image;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import pl.lucki.furniture_api.infrastructure.exception.FileValidationException;

/**
 * Walidacja i dekodowanie widoków poglądowych z opcji oferty. Jedyne miejsce reguł obrazów oferty: liczba widoków,
 * podpis, Base64, format PNG i rozmiar. Brak listy oznacza ofertę bez widoków.
 */
public final class OfferViewsDecoder {

    static final int MAX_VIEWS = 8;
    static final int MAX_VIEW_BYTES = 3 * 1024 * 1024;
    static final int MAX_TITLE_LENGTH = 120;

    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};

    private OfferViewsDecoder() {
    }

    public static List<OfferView> decode(List<OfferViewImage> images) {
        if (images == null || images.isEmpty()) {
            return List.of();
        }
        if (images.size() > MAX_VIEWS) {
            throw new FileValidationException(
                    "ex.offer.views.too.many",
                    "Offer rejected: too many views, count=" + images.size(),
                    Map.of("max", String.valueOf(MAX_VIEWS), "actual", String.valueOf(images.size())));
        }
        List<OfferView> views = new ArrayList<>(images.size());
        for (int index = 0; index < images.size(); index++) {
            views.add(decodeOne(images.get(index), index + 1));
        }
        return List.copyOf(views);
    }

    private static OfferView decodeOne(OfferViewImage image, int position) {
        String title = image != null && image.getTitle() != null ? image.getTitle().strip() : "";
        if (title.isEmpty() || title.length() > MAX_TITLE_LENGTH || image.getPngBase64() == null) {
            throw invalid(position, "missing title or image");
        }
        byte[] png = decodeBase64(image.getPngBase64(), position);
        if (png.length > MAX_VIEW_BYTES) {
            throw new FileValidationException(
                    "ex.file.size.exceeds.limit",
                    "Offer view " + position + " rejected: image too large, bytes=" + png.length,
                    Map.of("actualSize", String.valueOf(png.length), "maxSize", String.valueOf(MAX_VIEW_BYTES)));
        }
        if (!hasPngSignature(png) || !isReadableImage(png)) {
            throw invalid(position, "not a readable PNG");
        }
        return new OfferView(title, png);
    }

    private static byte[] decodeBase64(String base64, int position) {
        try {
            return Base64.getDecoder().decode(base64.strip());
        } catch (IllegalArgumentException e) {
            throw invalid(position, "invalid Base64");
        }
    }

    private static boolean hasPngSignature(byte[] png) {
        return png.length > PNG_SIGNATURE.length
                && Arrays.equals(Arrays.copyOf(png, PNG_SIGNATURE.length), PNG_SIGNATURE);
    }

    /**
     * Obraz musi dać się osadzić w PDF. Uszkodzony PNG OpenPDF zgłasza wyjątkami niekontrolowanymi
     * ({@code BadElementException}, {@code ExceptionConverter}, błędy indeksów) — każdy z nich oznacza błąd danych
     * klienta, nie serwera.
     */
    private static boolean isReadableImage(byte[] png) {
        try {
            return Image.getInstance(png) != null;
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }

    private static FileValidationException invalid(int position, String reason) {
        return new FileValidationException(
                "ex.offer.view.invalid",
                "Offer view " + position + " rejected: " + reason,
                Map.of("index", String.valueOf(position)));
    }
}
