package pl.lucki.furniture_api.kitchen.domain.countertop;

import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.DEFAULT_COUNTERTOP_DEPTH_MM;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.DEFAULT_LAMINATE_THICKNESS_MM;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.JOIN_BOLTS_PER_JOINT;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.model.StandardComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.WallConnectionRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CornerCountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallCalculationSummary;
import pl.lucki.furniture_api.kitchen.domain.KitchenPriceCatalogKeys;
import pl.lucki.furniture_api.kitchen.domain.pricing.CatalogPriceResult;
import pl.lucki.furniture_api.kitchen.domain.pricing.KitchenPriceResolver;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Kalkuluje narożny segment blatu łączący dwie ściany (kuchnia L-kształtna lub U-kształtna).
 *
 * <p>Narożnik to prostokątny fragment blatu w miejscu styku ściany A (poziomej:
 * MAIN/CORNER_LEFT/CORNER_RIGHT) i ściany B (pionowej: LEFT/RIGHT). Wymiary narożnika: {@code depthA × depthB}, np.
 * 600×600mm. W przypadku MITER_JOINT blat jest przecinany pod kątem 45°, co daje dwa trójkąty trafiające do obu
 * ścian.</p>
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
 * <p>Serwis nie ma żadnych zależności poza opcjonalnym {@link PriceCatalogFacade},
 * co ułatwia testowanie — można tworzyć instancję bezpośrednio przez {@code new}.</p>
 */
@Slf4j
@Service
public class CornerCountertopCalculationService {

    private PriceCatalogFacade priceCatalogFacade;

    public CornerCountertopCalculationService() {
        this(null);
    }

    @Autowired
    public CornerCountertopCalculationService(@Nullable PriceCatalogFacade priceCatalogFacade) {
        this.priceCatalogFacade = priceCatalogFacade;
    }

    /**
     * Oblicza narożny segment blatu dla podanego połączenia ścian.
     *
     * <p>Jeśli obie ściany mają wyłączony blat, zwraca odpowiedź z zerowym kosztem
     * (narożnik nie jest potrzebny). Jeśli przynajmniej jedna ściana ma włączony blat, oblicza koszt materiału na
     * podstawie wymiarów (depthA × depthB) i ceny katalogowej.</p>
     *
     * @param wallA      wynik kalkulacji ściany A (poziomej: MAIN/CORNER_LEFT/CORNER_RIGHT)
     * @param wallB      wynik kalkulacji ściany B (pionowej: LEFT/RIGHT)
     * @param connection definicja połączenia ścian (typ narożnika, typ złącza blatu)
     * @param wallAIndex indeks ściany A w tablicy walls[] requesta (do opisu wyniku)
     * @param wallBIndex indeks ściany B w tablicy walls[] requesta (do opisu wyniku)
     * @return wynik kalkulacji narożnego blatu z kosztami i komponentami łączącymi
     */
    public CornerCountertopResponse calculateCornerCountertop(
            WallCalculationSummary wallA,
            WallCalculationSummary wallB,
            WallConnectionRequest connection,
            int wallAIndex,
            int wallBIndex) {

        CountertopResponse countertopA = wallA.getCountertop();
        CountertopResponse countertopB = wallB.getCountertop();

        boolean aEnabled = countertopA != null && countertopA.isEnabled();
        boolean bEnabled = countertopB != null && countertopB.isEnabled();
        CountertopJointType jointType = resolveJointType(connection);
        if (wallA.getWallType() == WallTypeEnum.ISLAND || wallB.getWallType() == WallTypeEnum.ISLAND) {
            log.debug("Corner countertop skipped: ISLAND wall cannot participate in corner countertop joins");
            return disabledResponse(wallAIndex, wallBIndex, jointType);
        }

        // Narożnik wymaga blatu na OBIE ściany — jeśli choć jedna ma wyłączony blat, pomijamy narożnik.
        if (!aEnabled || !bEnabled) {
            log.debug(
                    "Corner countertop skipped: at least one wall has countertop disabled (wallA={} enabled={}, wallB={} enabled={})",
                    wallAIndex, aEnabled, wallBIndex, bEnabled);
            return disabledResponse(wallAIndex, wallBIndex, jointType);
        }

        int depthA = resolveDepth(countertopA);
        int depthB = resolveDepth(countertopB);
        int thicknessMm = resolveThickness(countertopA, countertopB);
        CountertopMaterialType materialType = resolveMaterialType(countertopA, countertopB);

        CatalogPriceResult materialPrice = resolveNamedPrice(
                KitchenPriceCatalogKeys.countertopMaterialPerM2(materialType));

        // Pole powierzchni narożnika: depthA × depthB [mm²] → [m²]
        BigDecimal areaM2 = BigDecimal.valueOf((long) depthA * depthB)
                .divide(BigDecimal.valueOf(1_000_000L), 6, RoundingMode.HALF_UP);
        BigDecimal materialCost = areaM2
                .multiply(materialPrice.price())
                .setScale(2, RoundingMode.HALF_UP);

        // Śruby łączące: 2 szt. per złącze miter (analogicznie do segmentów regularnego blatu).
        // W obecnym katalogu śruby łączeniowe nie mają własnej ceny — jointCost = 0.
        List<ComponentDto> components = buildJoinBolts();
        BigDecimal jointCost = BigDecimal.ZERO;

        BigDecimal totalCost = materialCost.add(jointCost);

        List<String> missingPriceEntries = new ArrayList<>();
        if (materialPrice.missingEntry() != null) {
            missingPriceEntries.add(materialPrice.missingEntry());
        }

        log.debug("Corner countertop [{}-{}]: depthA={}mm, depthB={}mm, area={} m², material={}, cost={}",
                wallAIndex, wallBIndex, depthA, depthB, areaM2, materialType, totalCost);

        return CornerCountertopResponse.builder()
                .wallAIndex(wallAIndex)
                .wallBIndex(wallBIndex)
                // cornerWidthMm = głębokość ściany B (wzdłuż kierunku ściany A)
                .cornerWidthMm(depthB)
                // cornerDepthMm = głębokość ściany A (wzdłuż kierunku ściany B)
                .cornerDepthMm(depthA)
                .thicknessMm(thicknessMm)
                .jointType(jointType)
                .materialCost(materialCost)
                .jointCost(jointCost)
                .totalCost(totalCost)
                .components(components)
                .pricingComplete(missingPriceEntries.isEmpty())
                .missingPriceEntries(missingPriceEntries)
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
     * Zwraca typ materiału blatu — priorytet: ściana A, fallback: ściana B, ostateczny: LAMINATE.
     */
    private CountertopMaterialType resolveMaterialType(CountertopResponse a, CountertopResponse b) {
        if (a != null && a.isEnabled() && a.getMaterialType() != null) {
            return a.getMaterialType();
        }
        if (b != null && b.isEnabled() && b.getMaterialType() != null) {
            return b.getMaterialType();
        }
        return CountertopMaterialType.LAMINATE;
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

    private CatalogPriceResult resolveNamedPrice(String entryName) {
        return KitchenPriceResolver.resolveNamedPrice(entryName, priceCatalogFacade);
    }
}
