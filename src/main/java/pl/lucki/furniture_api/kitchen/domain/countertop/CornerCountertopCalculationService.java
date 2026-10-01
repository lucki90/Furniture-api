package pl.lucki.furniture_api.kitchen.domain.countertop;

import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.DEFAULT_COUNTERTOP_DEPTH_MM;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.DEFAULT_LAMINATE_THICKNESS_MM;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.JOIN_BOLTS_PER_JOINT;

import java.math.BigDecimal;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.model.StandardComponentDto;
import pl.lucki.furniture_api.kitchen.api.dto.request.WallConnectionRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CornerCountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallCalculationSummary;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Kalkuluje połączenie blatów dwóch ścian w narożniku (kuchnia L-kształtna lub U-kształtna).
 *
 * <p>Narożnik to prostokątny fragment w miejscu styku ściany A (poziomej: MAIN/CORNER_LEFT/CORNER_RIGHT) i ściany B
 * (pionowej: LEFT/RIGHT), o wymiarach {@code depthA × depthB}, np. 600×600mm. Kwadrat narożny należy do blatu
 * ściany-właściciela, który przechodzi przez narożnik ({@code CornerRunTrimResolver}); blat ściany dostawionej kończy
 * się na jego krawędzi. Dlatego serwis nie liczy materiału, tylko połączenie: sposób łączenia i komponenty.</p>
 *
 * <pre>
 *   depthA × depthB (np. 600×600mm)
 *   ┌────────┐
 *   │╲       │← ściana B (LEFT)
 *   │  ╲ miter│
 *   │    ╲   │
 *   └────────┘
 *   ↑
 *   ściana A (MAIN)
 * </pre>
 *
 * <p>Serwis nie ma zależności — można tworzyć instancję bezpośrednio przez {@code new}.</p>
 */
@Slf4j
@Service
public class CornerCountertopCalculationService {

    /**
     * Oblicza połączenie blatów dla podanego narożnika.
     *
     * <p>Gdy blaty w narożniku się nie łączą (brak właściciela), któraś ściana nie ma blatu albo jest wyspą, zwraca
     * odpowiedź z zerowymi wymiarami i kosztem.</p>
     *
     * @param wallA          wynik kalkulacji ściany A (poziomej: MAIN/CORNER_LEFT/CORNER_RIGHT)
     * @param wallB          wynik kalkulacji ściany B (pionowej: LEFT/RIGHT)
     * @param connection     definicja połączenia ścian (typ narożnika, typ złącza blatu)
     * @param wallAIndex     indeks ściany A w tablicy walls[] requesta (do opisu wyniku)
     * @param wallBIndex     indeks ściany B w tablicy walls[] requesta (do opisu wyniku)
     * @param ownerWallIndex indeks ściany, której blat przechodzi przez narożnik; {@code null} — blaty się nie łączą
     * @return połączenie blatów z komponentami łączącymi
     */
    public CornerCountertopResponse calculateCornerCountertop(
            WallCalculationSummary wallA,
            WallCalculationSummary wallB,
            WallConnectionRequest connection,
            int wallAIndex,
            int wallBIndex,
            @Nullable Integer ownerWallIndex) {

        CountertopResponse countertopA = wallA.getCountertop();
        CountertopResponse countertopB = wallB.getCountertop();

        boolean aEnabled = countertopA != null && countertopA.isEnabled();
        boolean bEnabled = countertopB != null && countertopB.isEnabled();
        CountertopJointType jointType = resolveJointType(connection);
        if (wallA.getWallType() == WallTypeEnum.ISLAND || wallB.getWallType() == WallTypeEnum.ISLAND) {
            log.debug("Corner countertop skipped: ISLAND wall cannot participate in corner countertop joins");
            return disabledResponse(wallAIndex, wallBIndex, jointType);
        }

        // Połączenie wymaga blatu na OBU ścianach i przebiegów stykających się w narożniku.
        if (!aEnabled || !bEnabled || ownerWallIndex == null) {
            log.debug(
                    "Corner countertop skipped: countertops do not join (wallA={} enabled={}, wallB={} enabled={}, owner={})",
                    wallAIndex, aEnabled, wallBIndex, bEnabled, ownerWallIndex);
            return disabledResponse(wallAIndex, wallBIndex, jointType);
        }

        int depthA = resolveDepth(countertopA);
        int depthB = resolveDepth(countertopB);
        int thicknessMm = resolveThickness(countertopA, countertopB);

        // Śruby łączące: 2 szt. per złącze (analogicznie do segmentów regularnego blatu).
        // W obecnym katalogu śruby łączeniowe nie mają własnej ceny — jointCost = 0.
        List<ComponentDto> components = buildJoinBolts();
        BigDecimal jointCost = BigDecimal.ZERO;

        log.debug("Corner countertop joint [{}-{}]: owner={}, depthA={}mm, depthB={}mm, joint={}",
                wallAIndex, wallBIndex, ownerWallIndex, depthA, depthB, jointType);

        return CornerCountertopResponse.builder()
                .wallAIndex(wallAIndex)
                .wallBIndex(wallBIndex)
                .ownerWallIndex(ownerWallIndex)
                // cornerWidthMm = głębokość ściany B (wzdłuż kierunku ściany A)
                .cornerWidthMm(depthB)
                // cornerDepthMm = głębokość ściany A (wzdłuż kierunku ściany B)
                .cornerDepthMm(depthA)
                .thicknessMm(thicknessMm)
                .jointType(jointType)
                .materialCost(BigDecimal.ZERO)
                .jointCost(jointCost)
                .totalCost(jointCost)
                .components(components)
                .pricingComplete(true)
                .missingPriceEntries(List.of())
                .build();
    }

    // ============ helpers ============

    private CornerCountertopResponse disabledResponse(int wallAIndex, int wallBIndex, CountertopJointType jointType) {
        return CornerCountertopResponse.builder()
                .wallAIndex(wallAIndex)
                .wallBIndex(wallBIndex)
                .cornerWidthMm(0)
                .cornerDepthMm(0)
                .thicknessMm(0)
                .jointType(jointType)
                .materialCost(BigDecimal.ZERO)
                .jointCost(BigDecimal.ZERO)
                .totalCost(BigDecimal.ZERO)
                .components(List.of())
                .pricingComplete(true)
                .missingPriceEntries(List.of())
                .build();
    }

    /**
     * Zwraca głębokość blatu danej ściany. Gdy blat jest wyłączony lub brak danych, stosuje domyślną głębokość 600mm.
     */
    private int resolveDepth(CountertopResponse countertop) {
        if (countertop != null && countertop.isEnabled() && countertop.getDepthMm() > 0) {
            return countertop.getDepthMm();
        }
        return DEFAULT_COUNTERTOP_DEPTH_MM;
    }

    /**
     * Zwraca grubość blatu — priorytet: ściana A (pozioma), fallback: ściana B, ostateczny: 38mm.
     */
    private int resolveThickness(CountertopResponse a, CountertopResponse b) {
        if (a != null && a.isEnabled() && a.getThicknessMm() > 0) {
            return a.getThicknessMm();
        }
        if (b != null && b.isEnabled() && b.getThicknessMm() > 0) {
            return b.getThicknessMm();
        }
        return DEFAULT_LAMINATE_THICKNESS_MM;
    }

    /**
     * Zwraca typ złącza dla narożnika. Jeśli nie podano, domyślnie MITER_JOINT (skos 45°).
     */
    private CountertopJointType resolveJointType(WallConnectionRequest connection) {
        if (connection.getCornerJointType() != null) {
            return connection.getCornerJointType();
        }
        return CountertopJointType.MITER_JOINT;
    }

    /**
     * Tworzy komponent śrub łączeniowych dla złącza miter. W obecnym modelu śruby nie mają osobnej ceny w katalogu —
     * ilość jest wykazana w BOM, koszt = 0.
     */
    private List<ComponentDto> buildJoinBolts() {
        StandardComponentDto joinBolts = StandardComponentDto.builder()
                .category(ComponentCategoryEnum.COUNTERTOP_JOIN_BOLT.name())
                .model("STANDARD")
                .translationKey("component.countertop_join_bolt")
                .quantity(JOIN_BOLTS_PER_JOINT)
                .build();
        return List.of(joinBolts);
    }
}
