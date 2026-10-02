package pl.lucki.furniture_api.kitchen.domain.countertop;

import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.DEFAULT_COUNTERTOP_DEPTH_MM;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.DEFAULT_LAMINATE_THICKNESS_MM;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.response.CornerCountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallCalculationSummary;
import pl.lucki.furniture_api.kitchen.domain.KitchenPriceCatalogKeys;
import pl.lucki.furniture_api.kitchen.domain.pricing.CatalogPriceResult;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Kalkuluje połączenie blatów dwóch ścian w narożniku (kuchnia L-kształtna lub U-kształtna).
 *
 * <p>Narożnik to prostokątny fragment w miejscu styku ściany A (poziomej: MAIN/CORNER_LEFT/CORNER_RIGHT) i ściany B
 * (pionowej: LEFT/RIGHT), o wymiarach {@code depthA × depthB}, np. 600×600mm. Kwadrat narożny należy do blatu
 * ściany z blatem przechodzącym ({@code CornerRunTrimResolver}); blat drugiej ściany kończy się na jego krawędzi albo,
 * przy cięciu 45°, też dochodzi do ściany. Materiał jest więc w blatach ścian, a serwis liczy tylko połączenie:
 * pracę przy złączu według typu (łyżwa, cięcie 45°) oraz wycenione śruby i listwę narożną.</p>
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
 * <p>Bez cennika (konstruktor bezargumentowy) wszystkie ceny są raportowane jako brakujące.</p>
 */
@Slf4j
@Service
public class CornerCountertopCalculationService {

    private final CountertopJoinComponents joinComponents;

    public CornerCountertopCalculationService() {
        this(null);
    }

    @Autowired
    public CornerCountertopCalculationService(@Nullable PriceCatalogFacade priceCatalogFacade) {
        this.joinComponents = new CountertopJoinComponents(priceCatalogFacade);
    }

    /**
     * Oblicza połączenie blatów dla podanego narożnika.
     *
     * <p>Gdy blaty w narożniku się nie łączą (brak właściciela), któraś ściana nie ma blatu albo jest wyspą, zwraca
     * odpowiedź z zerowymi wymiarami i kosztem.</p>
     *
     * @param wallA          wynik kalkulacji ściany A (poziomej: MAIN/CORNER_LEFT/CORNER_RIGHT)
     * @param wallB          wynik kalkulacji ściany B (pionowej: LEFT/RIGHT)
     * @param jointType      sposób łączenia blatów w narożniku
     * @param wallAIndex     indeks ściany A w tablicy walls[] requesta (do opisu wyniku)
     * @param wallBIndex     indeks ściany B w tablicy walls[] requesta (do opisu wyniku)
     * @param ownerWallIndex indeks ściany, której blat przechodzi przez narożnik; {@code null} — blaty się nie łączą
     * @return połączenie blatów z komponentami łączącymi
     */
    public CornerCountertopResponse calculateCornerCountertop(
            WallCalculationSummary wallA,
            WallCalculationSummary wallB,
            CornerJointType jointType,
            int wallAIndex,
            int wallBIndex,
            @Nullable Integer ownerWallIndex) {

        CountertopResponse countertopA = wallA.getCountertop();
        CountertopResponse countertopB = wallB.getCountertop();

        boolean aEnabled = countertopA != null && countertopA.isEnabled();
        boolean bEnabled = countertopB != null && countertopB.isEnabled();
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

        JointPricing pricing = priceJoint(jointType, thicknessMm);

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
                .jointCost(pricing.jointCost())
                .totalCost(pricing.totalCost())
                .components(pricing.components())
                .pricingComplete(pricing.missingPriceEntries().isEmpty())
                .missingPriceEntries(pricing.missingPriceEntries())
                .build();
    }

    // ============ helpers ============

    /**
     * Wycena połączenia: praca przy złączu ({@code jointCost}), komponenty i brakujące pozycje cennika.
     */
    private record JointPricing(BigDecimal jointCost, List<ComponentDto> components, List<String> missingPriceEntries) {

        BigDecimal totalCost() {
            return components.stream()
                    .map(ComponentDto::getTotalPrice)
                    .reduce(jointCost, BigDecimal::add);
        }
    }

    private JointPricing priceJoint(CornerJointType jointType, int thicknessMm) {
        CatalogPriceResult jointPrice = KitchenPriceCatalogKeys.countertopCornerJointPerJoint(jointType)
                .map(joinComponents::resolve)
                .orElseGet(CatalogPriceResult::notApplicable);
        List<CountertopJoinComponents.PricedComponent> priced = jointComponents(jointType, thicknessMm);
        List<ComponentDto> components = priced.stream()
                .map(CountertopJoinComponents.PricedComponent::component)
                .toList();
        return new JointPricing(jointPrice.price(), components, missingEntries(jointPrice, priced));
    }

    /**
     * Śruby blatowe przy każdym złączu, a przy połączeniu listwą także listwa narożna.
     */
    private List<CountertopJoinComponents.PricedComponent> jointComponents(CornerJointType jointType, int thicknessMm) {
        List<CountertopJoinComponents.PricedComponent> priced = new ArrayList<>();
        priced.add(joinComponents.joinBolts(1));
        if (jointType == CornerJointType.ALUMINUM_STRIP) {
            priced.add(joinComponents.cornerStrip(thicknessMm));
        }
        return priced;
    }

    private static List<String> missingEntries(
            CatalogPriceResult jointPrice,
            List<CountertopJoinComponents.PricedComponent> priced) {
        List<String> missing = new ArrayList<>();
        missing.add(jointPrice.missingEntry());
        priced.forEach(component -> missing.add(component.price().missingEntry()));
        return missing.stream().filter(Objects::nonNull).distinct().toList();
    }

    private CornerCountertopResponse disabledResponse(int wallAIndex, int wallBIndex, CornerJointType jointType) {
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

}
