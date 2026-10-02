package pl.lucki.furniture_api.domain.document.pdf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

@DisplayName("OfferViewsDecoder — widoki poglądowe z opcji oferty")
class OfferViewsDecoderTest {

    private static final byte[] PNG = TestPngs.drawing(120, 80);

    @Test
    @DisplayName("brak listy albo pusta lista to oferta bez widoków")
    void missingViews() {
        assertThat(OfferViewsDecoder.decode(null)).isEmpty();
        assertThat(OfferViewsDecoder.decode(List.of())).isEmpty();
    }

    @Test
    @DisplayName("poprawny PNG daje widok z przyciętym podpisem i bajtami obrazu w kolejności wejścia")
    void decodesViewsInOrder() {
        List<OfferView> views = OfferViewsDecoder.decode(List.of(
                view("  Rzut z góry ", PNG),
                view("Ściana główna — 3000 × 2600 mm", PNG)));

        assertThat(views).extracting(OfferView::title)
                .containsExactly("Rzut z góry", "Ściana główna — 3000 × 2600 mm");
        assertThat(views.get(0).png()).isEqualTo(PNG);
    }

    @Test
    @DisplayName("więcej niż 8 widoków to błąd z limitem i liczbą przesłanych")
    void tooManyViews() {
        List<OfferViewImage> images = Collections.nCopies(OfferViewsDecoder.MAX_VIEWS + 1, view("Widok", PNG));

        assertThatThrownBy(() -> OfferViewsDecoder.decode(images))
                .isInstanceOf(BaseValidationException.class)
                .hasFieldOrPropertyWithValue("code", "ex.offer.views.too.many")
                .hasFieldOrPropertyWithValue("arguments", Map.of("max", "8", "actual", "9"));
    }

    @Test
    @DisplayName("pusty podpis, brak obrazu, zły Base64, obraz inny niż PNG i uszkodzony PNG to błąd z numerem widoku")
    void invalidViews() {
        byte[] jpegLike = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00, 0x01, 0x02, 0x03, 0x04, 0x05};
        byte[] truncatedPng = Arrays.copyOf(PNG, 24);
        String longTitle = "x".repeat(OfferViewsDecoder.MAX_TITLE_LENGTH + 1);

        for (OfferViewImage invalid : List.of(
                view("  ", PNG),
                view(longTitle, PNG),
                OfferViewImage.builder().title("Widok").build(),
                OfferViewImage.builder().title("Widok").pngBase64("%%nie-base64%%").build(),
                view("Widok", jpegLike),
                view("Widok", truncatedPng))) {
            assertThatThrownBy(() -> OfferViewsDecoder.decode(List.of(view("Rzut z góry", PNG), invalid)))
                    .isInstanceOf(BaseValidationException.class)
                    .hasFieldOrPropertyWithValue("code", "ex.offer.view.invalid")
                    .hasFieldOrPropertyWithValue("arguments", Map.of("index", "2"));
        }
        assertThatThrownBy(() -> OfferViewsDecoder.decode(Collections.singletonList(null)))
                .hasFieldOrPropertyWithValue("code", "ex.offer.view.invalid");
    }

    @Test
    @DisplayName("obraz większy niż 3 MB to błąd rozmiaru pliku")
    void tooLargeView() {
        byte[] large = Arrays.copyOf(PNG, OfferViewsDecoder.MAX_VIEW_BYTES + 1);

        assertThatThrownBy(() -> OfferViewsDecoder.decode(List.of(view("Widok", large))))
                .isInstanceOf(BaseValidationException.class)
                .hasFieldOrPropertyWithValue("code", "ex.file.size.exceeds.limit")
                .hasFieldOrPropertyWithValue("arguments", Map.of(
                        "actualSize", String.valueOf(large.length),
                        "maxSize", String.valueOf(OfferViewsDecoder.MAX_VIEW_BYTES)));
    }

    private static OfferViewImage view(String title, byte[] png) {
        return OfferViewImage.builder().title(title).pngBase64(Base64.getEncoder().encodeToString(png)).build();
    }
}
