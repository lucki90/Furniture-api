package pl.lucki.furniture_api.domain.job.cutting.offcut;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.lucki.furniture_api.domain.job.cutting.model.CutAxis;
import pl.lucki.furniture_api.domain.job.cutting.model.CutNode;
import pl.lucki.furniture_api.domain.job.cutting.model.CutSegment;
import pl.lucki.furniture_api.domain.job.cutting.model.OffcutCandidate;
import pl.lucki.furniture_api.domain.job.cutting.model.PanelPlacement;
import pl.lucki.furniture_api.domain.job.cutting.model.PanelSpec;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetLayout;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetOrigin;
import pl.lucki.furniture_api.domain.job.cutting.model.StockSheetSpec;

import java.util.ArrayList;
import java.util.List;

/**
 * Testy podziału resztek na zrzynki i odpad.
 *
 * <p>Drzewa cięć budujemy tu ręcznie, a nie pakerem: każdy przypadek ma izolować jedną decyzję progu, więc resztka
 * o dokładnie zadanym rozmiarze jest ważniejsza niż realistyczny układ formatek. Dzięki temu test nie zmieni wyniku,
 * gdy któraś heurystyka pakowania zostanie przestrojona.</p>
 */
class OffcutClassifierTest {

    private static final int NO_KERF = 0;

    private final OffcutClassifier classifier = new OffcutClassifier(OffcutPolicy.defaultPolicy());

    private static StockSheetSpec sheet(int width, int height) {
        return new StockSheetSpec(width, height, "U702", "Biały", 18, 5, SheetOrigin.NEW_SHEET);
    }

    /**
     * Arkusz z jedną wolną resztką o zadanych wymiarach: jedno cięcie odcina formatkę wypełniającą lewą strefę
     * co do milimetra, więc wszystko, co zostaje, to badany prostokąt.
     */
    private static SheetLayout layoutWithFreeRect(int panelWidth, int freeWidth, int height) {
        StockSheetSpec stock = sheet(panelWidth + freeWidth, height);
        CutNode root = CutNode.root(stock.width(), stock.height());
        root.split(CutAxis.SPLIT_X, panelWidth, NO_KERF, 0);

        PanelSpec panel = new PanelSpec(panelWidth, height, true, "U702", "Bok");
        PanelPlacement placement = new PanelPlacement(panel, 0, 0, false);
        root.first().occupy(placement);

        return toLayout(stock, root, List.of(placement));
    }

    private static SheetLayout toLayout(StockSheetSpec stock, CutNode root, List<PanelPlacement> placements) {
        List<CutSegment> cuts = new ArrayList<>();
        root.collectCuts(cuts);
        return new SheetLayout(stock, root, placements, cuts, NO_KERF);
    }

    @Nested
    class UsefulnessThreshold {

        @Test
        void shouldKeepRemainderAboveThreshold() {
            // given — resztka 400 x 600 mm, obie krawędzie powyżej progu 150 mm
            SheetLayout layout = layoutWithFreeRect(2400, 400, 600);

            // when
            List<OffcutCandidate> offcuts = classifier.classify(layout);

            // then
            assertThat(offcuts).singleElement()
                    .satisfies(offcut -> {
                        assertThat(offcut.width()).isEqualTo(400);
                        assertThat(offcut.height()).isEqualTo(600);
                    });
        }

        @Test
        void shouldKeepRemainderExactlyAtThreshold() {
            // given — próg jest włączający: 150 x 150 mm jeszcze się kwalifikuje
            SheetLayout layout = layoutWithFreeRect(2400, 150, 150);

            // when / then
            assertThat(classifier.classify(layout)).hasSize(1);
        }

        @Test
        void shouldRejectRemainderBelowThreshold() {
            // given — 149 x 600 mm: jedna krawędź o milimetr za mała
            SheetLayout layout = layoutWithFreeRect(2400, 149, 600);

            // when / then
            assertThat(classifier.classify(layout)).isEmpty();
        }

        @Test
        void shouldRejectLongNarrowStripDespiteLargeArea() {
            // given — pasek 2000 x 40 mm ma spore pole, ale nic sensownego z niego nie wytniemy
            SheetLayout layout = layoutWithFreeRect(800, 2000, 40);

            // when / then
            assertThat(classifier.classify(layout)).isEmpty();
        }

        @ParameterizedTest
        @CsvSource({"350, 250", "250, 350"})
        void shouldApplyThresholdInBothOrientations(int freeWidth, int freeHeight) {
            // given — próg 300 x 200 mm obowiązuje niezależnie od tego, która krawędź jest dłuższa
            OffcutClassifier customClassifier = new OffcutClassifier(new OffcutPolicy(300, 200));
            SheetLayout layout = layoutWithFreeRect(800, freeWidth, freeHeight);

            // when / then
            assertThat(customClassifier.classify(layout)).hasSize(1);
        }
    }

    @Nested
    class MaterialKey {

        @Test
        void shouldInheritMaterialKeyFromSourceSheet() {
            // given
            SheetLayout layout = layoutWithFreeRect(2400, 400, 600);

            // when
            OffcutCandidate offcut = classifier.classify(layout).get(0);

            // then — zrzynka jest z tej samej płyty, więc klucz materiałowy bierze się z arkusza, nie z formatki
            assertThat(offcut.material()).isEqualTo("U702");
            assertThat(offcut.color()).isEqualTo("Biały");
            assertThat(offcut.thickness()).isEqualTo(18);
        }

        @Test
        void shouldKeepPositionOnSourceSheet() {
            // given — resztka zaczyna się tam, gdzie skończyła się formatka
            SheetLayout layout = layoutWithFreeRect(2400, 400, 600);

            // when
            OffcutCandidate offcut = classifier.classify(layout).get(0);

            // then
            assertThat(offcut.x()).isEqualTo(2400);
            assertThat(offcut.y()).isZero();
        }

        @Test
        void shouldReturnOffcutAsSingleSheetOfRecoveredOrigin() {
            // given
            SheetLayout layout = layoutWithFreeRect(2400, 400, 600);

            // when — zrzynka wraca do puli jako zwykły arkusz, tyle że odzyskany i w jednej sztuce
            StockSheetSpec recovered = classifier.classify(layout).get(0).toStockSheet();

            // then
            assertThat(recovered.origin()).isEqualTo(SheetOrigin.OFFCUT);
            assertThat(recovered.count()).isEqualTo(1);
            assertThat(recovered.width()).isEqualTo(400);
            assertThat(recovered.height()).isEqualTo(600);
        }
    }

    @Nested
    class Scope {

        @Test
        void shouldIgnoreLeftoverAroundPlacedPanel() {
            // given — formatka 2000 x 500 mm w strefie 2000 x 600 mm; 100 mm naddatku zostaje w zajętym liściu
            StockSheetSpec stock = sheet(2000, 600);
            CutNode root = CutNode.root(stock.width(), stock.height());
            PanelSpec panel = new PanelSpec(2000, 500, true, "U702", "Bok");
            PanelPlacement placement = new PanelPlacement(panel, 0, 0, false);
            root.occupy(placement);
            SheetLayout layout = toLayout(stock, root, List.of(placement));

            // then — naddatek wokół formatki nie jest osobnym prostokątem, więc nie trafia na magazyn
            assertThat(classifier.classify(layout)).isEmpty();
        }

        @Test
        void shouldClassifyEverySheetOfTheJob() {
            // given — dwa arkusze, każdy z jedną kwalifikującą się resztką
            List<SheetLayout> layouts = List.of(
                    layoutWithFreeRect(2400, 400, 600),
                    layoutWithFreeRect(2000, 800, 600));

            // when
            List<OffcutCandidate> offcuts = classifier.classify(layouts);

            // then — kolejność idzie arkusz po arkuszu, bo taka jest kolejność cięcia
            assertThat(offcuts).extracting(OffcutCandidate::width).containsExactly(400, 800);
        }

        @Test
        void shouldReturnNothingForJobWithoutSheets() {
            assertThat(classifier.classify(List.<SheetLayout>of())).isEmpty();
        }
    }
}
