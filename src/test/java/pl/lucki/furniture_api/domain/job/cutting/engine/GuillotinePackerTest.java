package pl.lucki.furniture_api.domain.job.cutting.engine;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import pl.lucki.furniture_api.domain.job.cutting.model.CutAxis;
import pl.lucki.furniture_api.domain.job.cutting.model.CutNode;
import pl.lucki.furniture_api.domain.job.cutting.model.CutSegment;
import pl.lucki.furniture_api.domain.job.cutting.model.PanelPlacement;
import pl.lucki.furniture_api.domain.job.cutting.model.PanelSpec;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetLayout;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetOrigin;
import pl.lucki.furniture_api.domain.job.cutting.model.StockSheetSpec;

import java.util.ArrayList;
import java.util.List;

/**
 * Testy niezmienników rozkroju jednego arkusza.
 *
 * <p>Nie sprawdzamy tu konkretnych współrzędnych formatek — te zależą od heurystyki i mogą się zmienić przy strojeniu
 * polityk. Sprawdzamy własności, które muszą zachodzić dla <b>każdej</b> heurystyki z katalogu, bo ich złamanie
 * oznacza rozkrój niewykonalny na pile albo błędny bilans materiału.</p>
 */
class GuillotinePackerTest {

    private static final int KERF_MM = 4;

    private final GuillotinePacker packer = new GuillotinePacker();

    /** Katalog heurystyk jako źródło przypadków — każdy niezmiennik sprawdzamy dla wszystkich 12 wariantów. */
    private static List<PackingHeuristic> catalog() {
        return PackingHeuristic.CATALOG;
    }

    private static StockSheetSpec sheet() {
        return new StockSheetSpec(2800, 2070, "U702", "Biały", 18, 1, SheetOrigin.NEW_SHEET);
    }

    /** Zestaw formatek celowo zróżnicowany: duże płyty, podłużne paski i drobiazg dopychający reszty. */
    private static List<PanelSpec> mixedPanels() {
        return List.of(
                new PanelSpec(800, 600, true, "U702", "Bok"),
                new PanelSpec(800, 600, true, "U702", "Bok"),
                new PanelSpec(1200, 300, true, "U702", "Wieniec"),
                new PanelSpec(1200, 300, true, "U702", "Wieniec"),
                new PanelSpec(600, 400, true, "U702", "Półka"),
                new PanelSpec(500, 500, true, "U702", "Front"),
                new PanelSpec(900, 450, true, "U702", "Front"),
                new PanelSpec(200, 1000, true, "U702", "Blenda"),
                new PanelSpec(350, 350, true, "U702", "Przegroda"),
                new PanelSpec(150, 150, true, "U702", "Klocek"));
    }

    private SheetLayout packMixed(PackingHeuristic heuristic) {
        return packer.pack(sheet(), mixedPanels(), KERF_MM, heuristic).layout();
    }

    @Nested
    class AreaBalance {

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.domain.job.cutting.engine.GuillotinePackerTest#catalog")
        void shouldAccountForEverySquareMillimetreOfSheet(PackingHeuristic heuristic) {
            // given
            SheetLayout layout = packMixed(heuristic);

            // when
            List<CutNode> leaves = new ArrayList<>();
            layout.root().collectLeaves(leaves);
            long leafArea = leaves.stream().mapToLong(CutNode::area).sum();

            // then — arkusz to wyłącznie strefy liści plus pasy rzazu; nic nie ginie i nic się nie dubluje
            assertThat(leafArea + layout.kerfArea()).isEqualTo(layout.sheetArea());
        }

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.domain.job.cutting.engine.GuillotinePackerTest#catalog")
        void shouldNotUseMoreThanSheetArea(PackingHeuristic heuristic) {
            // given
            SheetLayout layout = packMixed(heuristic);

            // then
            assertThat(layout.usedArea()).isLessThanOrEqualTo(layout.sheetArea());
            assertThat(layout.utilization()).isBetween(0.0, 1.0);
        }
    }

    @Nested
    class PlacementGeometry {

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.domain.job.cutting.engine.GuillotinePackerTest#catalog")
        void shouldNeverOverlapTwoPanels(PackingHeuristic heuristic) {
            // given
            List<PanelPlacement> placements = packMixed(heuristic).placements();

            // then
            for (int i = 0; i < placements.size(); i++) {
                for (int j = i + 1; j < placements.size(); j++) {
                    assertThat(placements.get(i).overlaps(placements.get(j)))
                            .as("formatki %d i %d nachodzą na siebie przy heurystyce %s", i, j, heuristic)
                            .isFalse();
                }
            }
        }

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.domain.job.cutting.engine.GuillotinePackerTest#catalog")
        void shouldKeepEveryPanelInsideSheet(PackingHeuristic heuristic) {
            // given
            SheetLayout layout = packMixed(heuristic);
            StockSheetSpec spec = layout.stockSpec();

            // then
            assertThat(layout.placements()).allSatisfy(placement -> {
                assertThat(placement.x()).isGreaterThanOrEqualTo(0);
                assertThat(placement.y()).isGreaterThanOrEqualTo(0);
                assertThat(placement.right()).isLessThanOrEqualTo(spec.width());
                assertThat(placement.top()).isLessThanOrEqualTo(spec.height());
            });
        }

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.domain.job.cutting.engine.GuillotinePackerTest#catalog")
        void shouldPlaceEveryPanelWhenSheetIsLargeEnough(PackingHeuristic heuristic) {
            // given
            SheetPackingResult result = packer.pack(sheet(), mixedPanels(), KERF_MM, heuristic);

            // then
            assertThat(result.unplaced()).isEmpty();
            assertThat(result.layout().placements()).hasSize(mixedPanels().size());
        }
    }

    @Nested
    class GuillotineCuts {

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.domain.job.cutting.engine.GuillotinePackerTest#catalog")
        void shouldSpanEveryCutAcrossWholeZone(PackingHeuristic heuristic) {
            // given
            CutNode root = packMixed(heuristic).root();

            // then — cięcie, które nie przechodzi przez całą strefę, jest niewykonalne na pile formatowej
            assertCutsSpanZone(root);
        }

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.domain.job.cutting.engine.GuillotinePackerTest#catalog")
        void shouldCollectEveryCutFromTree(PackingHeuristic heuristic) {
            // given
            SheetLayout layout = packMixed(heuristic);

            // then
            assertThat(layout.cutCount()).isEqualTo(layout.cuts().size());
            assertThat(layout.cuts()).allSatisfy(cut -> assertThat(cut.length()).isPositive());
        }

        private void assertCutsSpanZone(CutNode node) {
            if (node.isLeaf()) {
                return;
            }
            CutSegment cut = node.cut();
            if (cut.axis() == CutAxis.SPLIT_X) {
                assertThat(cut.from()).isEqualTo(node.y());
                assertThat(cut.to()).isEqualTo(node.y() + node.height());
                assertThat(cut.coord()).isBetween(node.x(), node.x() + node.width());
            } else {
                assertThat(cut.from()).isEqualTo(node.x());
                assertThat(cut.to()).isEqualTo(node.x() + node.width());
                assertThat(cut.coord()).isBetween(node.y(), node.y() + node.height());
            }
            assertCutsSpanZone(node.first());
            if (node.second() != null) {
                assertCutsSpanZone(node.second());
            }
        }
    }

    @Nested
    class Rotation {

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.domain.job.cutting.engine.GuillotinePackerTest#catalog")
        void shouldNeverRotatePanelWithFixedGrain(PackingHeuristic heuristic) {
            // given — formatki zgodne ze słojem obok takich, które wolno obrócić
            List<PanelSpec> panels = List.of(
                    new PanelSpec(1200, 300, false, "U702", "Front ze słojem"),
                    new PanelSpec(300, 1200, false, "U702", "Bok ze słojem"),
                    new PanelSpec(600, 400, true, "U702", "Półka"));

            // when
            SheetPackingResult result = packer.pack(sheet(), panels, KERF_MM, heuristic);

            // then
            assertThat(result.layout().placements())
                    .filteredOn(placement -> !placement.panel().rotatable())
                    .allSatisfy(placement -> assertThat(placement.rotated()).isFalse());
        }

        @Test
        void shouldRejectFixedGrainPanelThatFitsOnlyRotated() {
            // given — arkusz niższy niż formatka: zmieściłaby się dopiero po obrocie
            StockSheetSpec narrowSheet = new StockSheetSpec(1000, 500, "U702", "Biały", 18, 1, SheetOrigin.NEW_SHEET);
            PanelSpec fixedGrain = new PanelSpec(400, 900, false, "U702", "Front ze słojem");

            // when
            SheetPackingResult result = packer.pack(narrowSheet, List.of(fixedGrain), KERF_MM,
                    PackingHeuristic.CATALOG.get(0));

            // then
            assertThat(result.unplaced()).containsExactly(fixedGrain);
            assertThat(result.layout().placements()).isEmpty();
        }

        @Test
        void shouldRotatePanelWhenGrainAllowsIt() {
            // given — ta sama formatka, ale bez wymogu zgodności ze słojem
            StockSheetSpec narrowSheet = new StockSheetSpec(1000, 500, "U702", "Biały", 18, 1, SheetOrigin.NEW_SHEET);
            PanelSpec rotatable = new PanelSpec(400, 900, true, "U702", "Półka");

            // when
            SheetPackingResult result = packer.pack(narrowSheet, List.of(rotatable), KERF_MM,
                    PackingHeuristic.CATALOG.get(0));

            // then
            assertThat(result.unplaced()).isEmpty();
            assertThat(result.layout().placements()).singleElement().satisfies(placement -> {
                assertThat(placement.rotated()).isTrue();
                assertThat(placement.width()).isEqualTo(900);
                assertThat(placement.height()).isEqualTo(400);
            });
        }
    }

    @Nested
    class EmptySheet {

        @Test
        void shouldReturnUntouchedSheetWhenNothingFits() {
            // given
            StockSheetSpec tinySheet = new StockSheetSpec(300, 300, "U702", "Biały", 18, 1, SheetOrigin.NEW_SHEET);
            PanelSpec tooBig = new PanelSpec(800, 600, true, "U702", "Bok");

            // when
            SheetPackingResult result = packer.pack(tinySheet, List.of(tooBig), KERF_MM,
                    PackingHeuristic.CATALOG.get(0));

            // then
            assertThat(result.layout().isEmpty()).isTrue();
            assertThat(result.layout().cuts()).isEmpty();
            assertThat(result.layout().freeArea()).isEqualTo(result.layout().sheetArea());
            assertThat(result.unplaced()).containsExactly(tooBig);
        }
    }
}
