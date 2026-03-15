package pl.lucki.furniture_api.domain.component;

import static pl.lucki.furniture_api.domain.board.front.FrontTypeEnum.ONE_DOOR;
import static pl.lucki.furniture_api.domain.board.front.FrontTypeEnum.TWO_DOORS;
import static pl.lucki.furniture_api.domain.board.front.FrontTypeEnum.UPWARDS;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.domain.component.corner.CornerMechanismComponent;
import pl.lucki.furniture_api.domain.component.feet.FeetComponent;
import pl.lucki.furniture_api.domain.component.gasLift.GasLiftCalculator;
import pl.lucki.furniture_api.domain.component.hanger.HangerComponent;
import pl.lucki.furniture_api.domain.component.hinge.HingeCalculator;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.opening.OpeningComponent;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.component.veneer.VeneerComponent;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.ComponentPriceKey;
import pl.lucki.furniture_api.infrastructure.aspect.LogExecutionTime;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

@Slf4j
@Service
@RequiredArgsConstructor
@LogExecutionTime
public class ComponentService {

    private static final int MM_IN_METER = 1000;
    private static final int HANGERS_QTY = 2;
    /**
     * Upper corner cabinet (L-shaped) needs 4 hangers — 2 per arm, each arm mounts to a separate wall.
     *
     * TODO [do potwierdzenia z montażystą]:
     *   Czy szafka narożna wisząca z typem otwarcia BLIND (CornerOpeningType.BLIND) wymaga 4 zawieszek?
     *   - Tak (4): ramię B montowane do ściany nawet bez frontu → pełne 2+2 zawieszki dla stabilności.
     *   - Być może 2–3: jeśli ramię B jest w martwym narożniku i opiera się o ścianę bez montażu na szynie.
     *   Aktualna logika: BLIND = 4 zawieszki (tak samo jak TWO_DOORS/BIFOLD).
     *   Zmień stałą lub dodaj warunek jeśli montaż BLIND wymaga mniej zawieszek.
     */
    private static final int HANGERS_QTY_CORNER = 4;
    private static final int FEET_QTY = 4;
    /** Corner cabinet (L-shaped) requires extra foot at the inner corner = 6 total. */
    private static final int FEET_QTY_CORNER = 6;
    private static final String DASH = "_";
    private static final int LENGTH_SCALE = 2; // 2 miejsca po przecinku dla metrów
    private static final RoundingMode ROUND_HALF_UP = RoundingMode.HALF_UP;
    private static final RoundingMode ROUND_UP = RoundingMode.CEILING;

    // Component model codes - match component_variant.model_code in database
    private static final String HINGE_MODEL_BLUM_STANDARD_QUIET = "BLUM_STANDARD_QUIET";
    /** Bifold hinge (170°) connecting inner panel to outer panel of BIFOLD corner cabinet. Fixed qty = 2 per pair. */
    private static final String HINGE_MODEL_BLUM_BIFOLD_170 = "BLUM_BIFOLD_170";
    private static final int BIFOLD_HINGE_QTY = 2;
    private static final String HANGER_MODEL_BLUM_STANDARD = "BLUM_STANDARD";
    private static final String FEET_MODEL_KITCHEN_STANDARD = "KITCHEN_STANDARD";

    private static final java.util.EnumSet<FrontTypeEnum> HINGE_SUPPORTED =
            java.util.EnumSet.of(ONE_DOOR, TWO_DOORS, UPWARDS);

    // Mapowanie aliasów kategorii dla pricingu
    private static final Map<String, String> CATEGORY_ALIASES = Map.of(
            "sheet_waste", "chipboard"
    );

    private final HingeCalculator hingeCalculator;
    private final GasLiftCalculator gasLiftCalculator;
    private final ComponentCatalogService componentCatalogService;

    private static final String COMPONENT_LIST_NOT_NULL = "componentList cannot be null";
    private static final String COMPONENT_SET_NOT_NULL = "componentSet cannot be null";

    public Set<ComponentDto> getAllComponents(CabinetRequest cabinetRequest, Set<BoardDto> boardSet,
            List<ComponentDto> componentList, PriceCatalogFacade priceCatalogFacade) {
        Objects.requireNonNull(cabinetRequest, "cabinetRequest cannot be null");
        Objects.requireNonNull(boardSet, "boardSet cannot be null");
        Objects.requireNonNull(componentList, COMPONENT_LIST_NOT_NULL);  // ← stała zamiast literału
        Objects.requireNonNull(priceCatalogFacade, "priceCatalogFacade cannot be null");

        calculateVeneerLength(boardSet, componentList);
        calculateHinges(cabinetRequest, boardSet, componentList);
        calculateHangers(cabinetRequest, componentList);
        calculateFeet(cabinetRequest, componentList);
        calculateGasLift(cabinetRequest, boardSet, componentList);
        calculateOpenings(cabinetRequest, boardSet, componentList);
        calculateCornerMechanism(cabinetRequest, componentList);

        Set<ComponentDto> componentSet = sumDuplicatesAndCastToSet(componentList);
        assignPriceInfoToComponents(componentSet, priceCatalogFacade);
        return componentSet;
    }

    private void calculateGasLift(CabinetRequest cabinetRequest, Set<BoardDto> boardSet,
            List<ComponentDto> componentList) {
        if (UPWARDS.equals(cabinetRequest.getFrontType())) {
            boardSet.stream()
                    .filter(board -> board.getBoardName().equals(BoardNameEnum.FRONT_NAME.name()))
                    .forEach(boardDto -> componentList.add(
                            gasLiftCalculator.calcGTV(boardDto.getSideY(), boardDto.getSideX())));
        }
    }

    private void calculateHangers(CabinetRequest cabinetRequest, List<ComponentDto> componentList) {
        if (!cabinetRequest.isHanging()) {
            return;
        }
        // Narożna szafka wisząca (L-kształt): 4 zawieszki — 2 na każde ramię (każde ramię montowane do osobnej ściany)
        boolean isCorner = CabinetTypeEnum.CORNER.equals(cabinetRequest.getCabinetType());
        int qty = isCorner ? HANGERS_QTY_CORNER : HANGERS_QTY;
        componentList.add(HangerComponent.builder()
                .category(ComponentCategoryEnum.HANGER.name())
                .model(HANGER_MODEL_BLUM_STANDARD)
                .translationKey(getTranslationKey(ComponentCategoryEnum.HANGER.name(), HANGER_MODEL_BLUM_STANDARD))
                .quantity(qty)
                .build());
    }

    private void calculateFeet(CabinetRequest cabinetRequest, List<ComponentDto> componentList) {
        // Zmywarka ma własne nóżki — nie wliczamy nóżek regulowanych
        if (CabinetTypeEnum.DISHWASHER.equals(cabinetRequest.getCabinetType())) {
            return;
        }
        if (cabinetRequest.isHanging() || !cabinetRequest.isStandingOnFeet()) {
            return;
        }
        // Szafka narożna (L-kształt): 6 nóżek — 4 na obwodzie + 2 przy wewnętrznym narożniku
        boolean isCorner = CabinetTypeEnum.CORNER.equals(cabinetRequest.getCabinetType())
                || CabinetTypeEnum.CORNER_BLIND.equals(cabinetRequest.getCabinetType());
        int feetQty = isCorner ? FEET_QTY_CORNER : FEET_QTY;
        componentList.add(FeetComponent.builder()
                .category(ComponentCategoryEnum.FEET.name())
                .model(FEET_MODEL_KITCHEN_STANDARD)
                .translationKey(getTranslationKey(ComponentCategoryEnum.FEET.name(), FEET_MODEL_KITCHEN_STANDARD))
                .quantity(feetQty)
                .build());
    }

    /**
     * Calculates corner cabinet mechanism component (Magic Corner, carousel, Le Mans, etc.). Only applicable when
     * cornerRequest is present and mechanism requires a purchasable fitting.
     *
     * <p>No component generated for:
     * <ul>
     *   <li>FIXED_SHELVES — regular shelves, no fitting needed</li>
     *   <li>NONE — kept for backward compatibility, same as FIXED_SHELVES</li>
     *   <li>BLIND_CORNER — swing-out door on standard hinges, no special fitting</li>
     * </ul>
     */
    private void calculateCornerMechanism(CabinetRequest cabinetRequest, List<ComponentDto> componentList) {
        CornerCabinetRequest cornerRequest = cabinetRequest.getCornerRequest();
        if (cornerRequest == null) {
            return;
        }

        CornerMechanismTypeEnum mechanism = cornerRequest.getMechanism();
        if (mechanism == null || mechanism == CornerMechanismTypeEnum.FIXED_SHELVES
                || mechanism == CornerMechanismTypeEnum.NONE
                || mechanism == CornerMechanismTypeEnum.BLIND_CORNER) {
            // No special mechanism to add - no purchasable fitting required
            return;
        }

        // Add corner mechanism component
        String modelCode = mechanism.name();
        componentList.add(CornerMechanismComponent.builder()
                .category(ComponentCategoryEnum.CORNER_MECHANISM.name())
                .model(modelCode)
                .translationKey(getTranslationKey(ComponentCategoryEnum.CORNER_MECHANISM.name(), modelCode))
                .quantity(1) // One mechanism per cabinet
                .mechanismModel(modelCode)
                .cabinetWidthA(cornerRequest.getWidthA())
                .cabinetWidthB(cornerRequest.getWidthB())
                .build());
    }

    private void calculateOpenings(CabinetRequest cabinetRequest, Set<BoardDto> boardSet,
            List<ComponentDto> componentList) {
        if (cabinetRequest.getOpeningType() == OpeningModelEnum.NONE
                || cabinetRequest.getFrontType() == FrontTypeEnum.OPEN) {
            return;
        }

        switch (cabinetRequest.getOpeningType()) {
            case HANDLE -> addHandleOpening(boardSet, componentList);
            case CLICK -> addClickOpening(boardSet, componentList);
            case MILLED -> addMilledOpening(cabinetRequest, boardSet, componentList);
            default -> { /* nothing */ }
        }
    }

    private void addHandleOpening(Set<BoardDto> boardSet,
            List<ComponentDto> componentList) {
        int frontsQty = countFronts(boardSet);
        componentList.add(OpeningComponent.builder()
                .category(ComponentCategoryEnum.OPENING.name())
                .model(OpeningModelEnum.HANDLE.name())
                .translationKey(getTranslationKey(ComponentCategoryEnum.OPENING.name(), OpeningModelEnum.HANDLE.name()))
                .quantity(frontsQty)
                .build());
    }

    private void addClickOpening(Set<BoardDto> boardSet,
            List<ComponentDto> componentList) {
        int frontsQty = countFronts(boardSet);
        componentList.add(OpeningComponent.builder()
                .category(ComponentCategoryEnum.OPENING.name())
                .model(OpeningModelEnum.CLICK.name())
                .translationKey(getTranslationKey(ComponentCategoryEnum.OPENING.name(), OpeningModelEnum.CLICK.name()))
                .quantity(frontsQty)
                .build());
    }

    private void addMilledOpening(CabinetRequest cabinetRequest, Set<BoardDto> boardSet,
            List<ComponentDto> componentList) {
        boardSet.stream()
                .filter(b -> b.getBoardName().equals(BoardNameEnum.FRONT_NAME.name()))
                .forEach(boardDto -> {
                    BigDecimal meters = getFrontMillingLengthMeters(cabinetRequest, boardDto);
                    componentList.add(OpeningComponent.builder()
                            .category(ComponentCategoryEnum.OPENING.name())
                            .model(OpeningModelEnum.MILLED.name())
                            .translationKey(getTranslationKey(ComponentCategoryEnum.OPENING.name(),
                                    OpeningModelEnum.MILLED.name()))
                            .quantity(meters.doubleValue())
                            .build());
                });
    }

    private int countFronts(Set<BoardDto> boardSet) {
        return boardSet.stream()
                .filter(b -> Set.of(BoardNameEnum.FRONT_NAME.name(), BoardNameEnum.FRONT_DRAWER_NAME.name())
                        .contains(b.getBoardName()))
                .mapToInt(BoardDto::getQuantity)
                .sum();
    }

    // Długość frezowania frontu w metrach (z precyzją 2 miejsc, zaokrąglenie w górę)
    private static BigDecimal getFrontMillingLengthMeters(CabinetRequest cabinetRequest, BoardDto boardDto) {
        long mm = (long) (UPWARDS.equals(cabinetRequest.getFrontType())
                ? boardDto.getSideX()
                : boardDto.getSideY()) * boardDto.getQuantity();
        return BigDecimal.valueOf(mm)
                .divide(BigDecimal.valueOf(MM_IN_METER), LENGTH_SCALE, ROUND_UP);
    }

    private void calculateHinges(CabinetRequest cabinetRequest, Set<BoardDto> boardSet,
            List<ComponentDto> componentList) {
        // Zmywarka ma własne zawiasy — nie wliczamy zawiasów meblarskich
        if (CabinetTypeEnum.DISHWASHER.equals(cabinetRequest.getCabinetType())) {
            return;
        }
        boolean upwards = UPWARDS.equals(cabinetRequest.getFrontType());
        // Outer fronts — standard hinges (110°)
        boardSet.stream()
                .filter(board -> board.getBoardName().equals(BoardNameEnum.FRONT_NAME.name()))
                .forEach(boardDto -> componentList.add(buildHingeComponent(cabinetRequest, boardDto, upwards)));
        // Bifold inner panels — bifold hinges (170°), fixed 2 per panel
        boardSet.stream()
                .filter(board -> board.getBoardName().equals(BoardNameEnum.BIFOLD_INNER_FRONT.name()))
                .forEach(boardDto -> componentList.add(HingeComponent.builder()
                        .category(ComponentCategoryEnum.HINGE.name())
                        .model(HINGE_MODEL_BLUM_BIFOLD_170)
                        .translationKey(getTranslationKey(ComponentCategoryEnum.HINGE.name(), HINGE_MODEL_BLUM_BIFOLD_170))
                        .quantity(BIFOLD_HINGE_QTY)
                        .build()));
    }

    private HingeComponent buildHingeComponent(CabinetRequest cabinetRequest, BoardDto boardDto, boolean upwards) {
        return HingeComponent.builder()
                .category(ComponentCategoryEnum.HINGE.name())
                .model(HINGE_MODEL_BLUM_STANDARD_QUIET)
                .translationKey(getTranslationKey(ComponentCategoryEnum.HINGE.name(), HINGE_MODEL_BLUM_STANDARD_QUIET))
                .quantity(boardDto.getQuantity() * hingeCalculator.hingeQuantityCalc(
                        upwards ? boardDto.getSideY() : boardDto.getSideX(),
                        upwards ? boardDto.getSideX() : boardDto.getSideY(),
                        cabinetRequest.getMaterialRequest().getFrontBoardThickness(),
                        cabinetRequest.getMaterialRequest().getFrontMaterial()))
                .build();
    }

    public void assignPriceInfoToComponents(Set<ComponentDto> componentSet, PriceCatalogFacade priceCatalogFacade) {
        Objects.requireNonNull(componentSet, COMPONENT_SET_NOT_NULL);
        Objects.requireNonNull(priceCatalogFacade, "priceCatalogFacade cannot be null");
        if (componentSet.isEmpty()) {
            log.debug("No components to price.");
            return;
        }

        Map<ComponentPriceKey, PriceEntryDto> cache = new HashMap<>(Math.max(16, componentSet.size()));

        for (ComponentDto c : componentSet) {
            assignPriceToComponent(c, cache, priceCatalogFacade);
        }
        log.debug("Assigned prices to components.");
    }

    private void assignPriceToComponent(ComponentDto c, Map<ComponentPriceKey, PriceEntryDto> cache,
            PriceCatalogFacade priceCatalogFacade) {
        try {
            if (c.getCategory() == null || c.getModel() == null) {
                log.warn("Pomijam pricing komponentu z brakującą kategorią/model: {}", c);
                c.setPriceEntry(PriceEntryDto.empty());
                return;
            }

            ComponentPriceKey priceKey = ComponentPriceKey.from(c);
            PriceEntryDto priceEntry = cache.computeIfAbsent(
                    priceKey, k -> priceCatalogFacade.getPrice(k).orElse(null)
            );

            priceEntry = resolveAliasPrice(c, priceEntry, cache, priceCatalogFacade);

            c.setPriceEntry(priceEntry != null ? priceEntry : PriceEntryDto.empty());
            if (priceEntry != null && priceEntry.hasPrice()) {
                c.setTotalPrice(priceEntry.getPrice()
                        .multiply(BigDecimal.valueOf(c.getQuantity()))
                        .setScale(2, ROUND_HALF_UP));
            }
        } catch (Exception ex) {
            log.warn("Błąd przypisywania ceny do komponentu '{}-{}': {}", c.getCategory(), c.getModel(),
                    ex.getMessage());
            if (c.getPriceEntry() == null) {
                c.setPriceEntry(PriceEntryDto.empty());
            }
        }
    }

    private PriceEntryDto resolveAliasPrice(ComponentDto c, PriceEntryDto priceEntry,
            Map<ComponentPriceKey, PriceEntryDto> cache, PriceCatalogFacade priceCatalogFacade) {
        if (priceEntry != null) {
            return priceEntry;
        }
        String alias = CATEGORY_ALIASES.getOrDefault(c.getCategory(), c.getCategory());
        if (alias.equals(c.getCategory())) {
            return null;
        }
        try {
            ComponentPriceKey aliasKey = ComponentPriceKey.fromStrings(alias.toUpperCase(), c.getModel());
            return cache.computeIfAbsent(aliasKey, k -> priceCatalogFacade.getPrice(k).orElse(null));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public Set<ComponentDto> sumDuplicatesAndCastToSet(List<ComponentDto> componentList) {
        Objects.requireNonNull(componentList, COMPONENT_LIST_NOT_NULL);
        return mergeDuplicates(componentList);
    }

    public Set<ComponentDto> sumDuplicates(Collection<ComponentDto> newComponents,
            Set<ComponentDto> existingComponents) {
        Objects.requireNonNull(newComponents, "newComponents cannot be null");
        Objects.requireNonNull(existingComponents, "existingComponents cannot be null");
        List<ComponentDto> all = new ArrayList<>(existingComponents.size() + newComponents.size());
        all.addAll(existingComponents);
        all.addAll(newComponents);
        Set<ComponentDto> merged = mergeDuplicates(all);
        existingComponents.clear();
        existingComponents.addAll(merged);
        return existingComponents;
    }

    // O(n) agregacja ilości + finalnie TreeSet dla porządku (sumowanie precyzyjne)
    private Set<ComponentDto> mergeDuplicates(Collection<ComponentDto> components) {
        Map<ComponentDto, ComponentDto> map = new HashMap<>();
        for (ComponentDto c : components) {
            if (c == null) {
                log.warn("Skipping null component in mergeDuplicates");
                continue;
            }
            ComponentDto acc = map.get(c);
            if (acc == null) {
                map.put(c, c.copy());
            } else {
                double sum = BigDecimal.valueOf(acc.getQuantity())
                        .add(BigDecimal.valueOf(c.getQuantity()))
                        .doubleValue();
                acc.setQuantity(sum);
            }
        }
        return new TreeSet<>(map.values());
    }

    public void calculateVeneerLength(Set<BoardDto> boardSet, List<ComponentDto> componentList) {
        Objects.requireNonNull(boardSet, "boardSet cannot be null");
        Objects.requireNonNull(componentList, COMPONENT_LIST_NOT_NULL);

        Map<String, Long> mmByKey = aggregateVeneerLengths(boardSet);

        for (Map.Entry<String, Long> e : mmByKey.entrySet()) {
            addVeneerComponent(e.getKey(), e.getValue(), componentList);
        }
    }

    private Map<String, Long> aggregateVeneerLengths(Set<BoardDto> boardSet) {
        Map<String, Long> mmByKey = new HashMap<>();
        for (BoardDto b : boardSet) {
            long perBoardMm = (long) ((double) b.getVeneerX() * b.getSideX() + (double) b.getVeneerY() * b.getSideY());
            long totalMm = perBoardMm * b.getQuantity();
            if (totalMm <= 0) {
                continue;
            }
            String key = b.getVeneerColor() + DASH + b.getBoardThickness();
            mmByKey.merge(key, totalMm, Long::sum);
        }
        return mmByKey;
    }

    private void addVeneerComponent(String key, long lengthMm, List<ComponentDto> componentList) {
        if (lengthMm <= 0) {
            return;
        }
        BigDecimal meters = millimetersToMeters(lengthMm);
        String modelCode = key.toUpperCase();
        componentList.add(VeneerComponent.builder()
                .category(ComponentCategoryEnum.VENEER.name())
                .model(modelCode)
                .translationKey(getTranslationKey(ComponentCategoryEnum.VENEER.name(), modelCode))
                .quantity(meters.doubleValue())
                .build());
    }

    private static BigDecimal millimetersToMeters(long lengthMm) {
        return BigDecimal.valueOf(lengthMm)
                .divide(BigDecimal.valueOf(MM_IN_METER), LENGTH_SCALE, ROUND_HALF_UP);
    }

    /**
     * Gets translation key from component catalog for given category and model. Returns null if not found.
     */
    private String getTranslationKey(String componentCode, String modelCode) {
        return componentCatalogService.getVariant(componentCode, modelCode)
                .map(ComponentCatalogService.ComponentVariantDto::translationKey)
                .orElse(null);
    }
}
