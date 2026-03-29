package pl.lucki.furniture_api.kitchen.domain.layout;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.domain.layout.model.KitchenCabinetPlacement;
import pl.lucki.furniture_api.kitchen.domain.layout.model.KitchenLayout;
import pl.lucki.furniture_api.kitchen.domain.layout.model.KitchenWall;

/**
 * Unit tests for KitchenLayoutCalculator — sekwencyjne pozycjonowanie szafek na ścianie kuchennej.
 */
@DisplayName("KitchenLayoutCalculator")
class KitchenLayoutCalculatorTest {

    private KitchenLayoutCalculator calculator;
    private KitchenWall wall3000;

    @BeforeEach
    void setUp() {
        calculator = new KitchenLayoutCalculator();
        wall3000 = new KitchenWall();
        wall3000.setLength(3000);
        wall3000.setHeight(2600);
    }

    // ─── helpers ────────────────────────────────────────────────────────────

    private KitchenCabinetPlacement cabinet(String id, int width, int height) {
        KitchenCabinetPlacement p = new KitchenCabinetPlacement();
        p.setCabinetId(id);
        p.setWidth(width);
        p.setHeight(height);
        return p;
    }

    // ── pozycjonowanie X ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("Pozycjonowanie X (od lewej)")
    class XPositioningTests {

        @Test
        @DisplayName("Pierwsza szafka — x = 0")
        void firstCabinet_startsAtX0() {
            KitchenCabinetPlacement c = cabinet("A", 600, 720);
            calculator.calculate(wall3000, List.of(c));
            assertThat(c.getX()).isEqualTo(0);
        }

        @Test
        @DisplayName("Trzy szafki — pozycje X akumulują się od lewej")
        void multipleCabinets_accumulateX() {
            KitchenCabinetPlacement c1 = cabinet("A", 600, 720);
            KitchenCabinetPlacement c2 = cabinet("B", 800, 720);
            KitchenCabinetPlacement c3 = cabinet("C", 500, 720);
            calculator.calculate(wall3000, List.of(c1, c2, c3));

            assertThat(c1.getX()).isEqualTo(0);
            assertThat(c2.getX()).isEqualTo(600);
            assertThat(c3.getX()).isEqualTo(1400);
        }

        @Test
        @DisplayName("Wszystkie szafki — y zawsze = 0 (uproszczone)")
        void allCabinets_ySetToZero() {
            KitchenCabinetPlacement c1 = cabinet("A", 600, 720);
            KitchenCabinetPlacement c2 = cabinet("B", 600, 720);
            calculator.calculate(wall3000, List.of(c1, c2));

            assertThat(c1.getY()).isEqualTo(0);
            assertThat(c2.getY()).isEqualTo(0);
        }

        @Test
        @DisplayName("Pusta lista szafek — żadne pozycje nie są zmieniane")
        void emptyCabinets_noPositionsAssigned() {
            // no exception expected
            KitchenLayout layout = calculator.calculate(wall3000, List.of());
            assertThat(layout.getCabinets()).isEmpty();
        }
    }

    // ── usedWidth i remainingWidth ───────────────────────────────────────────

    @Nested
    @DisplayName("usedWidth i remainingWidth")
    class WidthTests {

        @Test
        @DisplayName("Jedna szafka 600mm — usedWidth = 600")
        void singleCabinet_usedWidthEqualsWidth() {
            KitchenLayout layout = calculator.calculate(wall3000, List.of(cabinet("A", 600, 720)));
            assertThat(layout.getUsedWidth()).isEqualTo(600);
        }

        @Test
        @DisplayName("Dwie szafki (600+800mm) — usedWidth = 1400")
        void multipleCabinets_usedWidthIsSum() {
            KitchenLayout layout = calculator.calculate(wall3000,
                    List.of(cabinet("A", 600, 720), cabinet("B", 800, 720)));
            assertThat(layout.getUsedWidth()).isEqualTo(1400);
        }

        @Test
        @DisplayName("Jedna szafka 600mm — remainingWidth = 2400")
        void singleCabinet_remainingWidthIsWallMinusUsed() {
            KitchenLayout layout = calculator.calculate(wall3000, List.of(cabinet("A", 600, 720)));
            assertThat(layout.getRemainingWidth()).isEqualTo(2400); // 3000-600
        }

        @Test
        @DisplayName("Pusta lista — usedWidth=0, remaining=wallLength")
        void emptyCabinets_usedWidth0_remainingEqualsWall() {
            KitchenLayout layout = calculator.calculate(wall3000, List.of());
            assertThat(layout.getUsedWidth()).isEqualTo(0);
            assertThat(layout.getRemainingWidth()).isEqualTo(3000);
        }
    }

    // ── fits flag ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("fits — czy szafki mieszczą się na ścianie")
    class FitsTests {

        @Test
        @DisplayName("Szafki zajmują mniej niż długość ściany — fits=true")
        void cabinetsFit_fitsTrue() {
            KitchenLayout layout = calculator.calculate(wall3000, List.of(cabinet("A", 600, 720)));
            assertThat(layout.isFits()).isTrue();
        }

        @Test
        @DisplayName("Dokładne wypełnienie ściany (3×1000mm / ściana 3000mm) — fits=true, remaining=0")
        void exactFit_fitsTrue_remaining0() {
            KitchenLayout layout = calculator.calculate(wall3000, List.of(
                    cabinet("A", 1000, 720),
                    cabinet("B", 1000, 720),
                    cabinet("C", 1000, 720)
            ));
            assertThat(layout.isFits()).isTrue();
            assertThat(layout.getRemainingWidth()).isEqualTo(0);
        }

        @Test
        @DisplayName("Szafki przekraczają długość ściany (4×1000mm / ściana 3000mm) — fits=false")
        void cabinetsOverflow_fitsFalse() {
            KitchenLayout layout = calculator.calculate(wall3000, List.of(
                    cabinet("A", 1000, 720),
                    cabinet("B", 1000, 720),
                    cabinet("C", 1000, 720),
                    cabinet("D", 1000, 720)
            ));
            assertThat(layout.isFits()).isFalse();
            assertThat(layout.getRemainingWidth()).isEqualTo(-1000);
        }

        @Test
        @DisplayName("Pusta lista szafek — fits=true")
        void emptyCabinets_fitsTrue() {
            KitchenLayout layout = calculator.calculate(wall3000, List.of());
            assertThat(layout.isFits()).isTrue();
        }
    }

    // ── struktura odpowiedzi ─────────────────────────────────────────────────

    @Nested
    @DisplayName("Struktura KitchenLayout")
    class ResponseStructureTests {

        @Test
        @DisplayName("Odpowiedź zawiera referencję do tej samej ściany co żądanie")
        void responseContainsSameWall() {
            KitchenLayout layout = calculator.calculate(wall3000, List.of(cabinet("A", 600, 720)));
            assertThat(layout.getWall()).isSameAs(wall3000);
        }

        @Test
        @DisplayName("Odpowiedź zawiera listę szafek z przypisanymi pozycjami")
        void responseContainsCabinetsWithPositions() {
            KitchenCabinetPlacement c = cabinet("A", 600, 720);
            KitchenLayout layout = calculator.calculate(wall3000, List.of(c));
            assertThat(layout.getCabinets()).containsExactly(c);
        }
    }
}
