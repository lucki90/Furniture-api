package pl.lucki.furniture_api.domain.component;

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
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.component.corner.CornerMechanismComponent;
import pl.lucki.furniture_api.domain.component.drainer.DrainerSystemComponent;
import pl.lucki.furniture_api.domain.component.gasLift.GasLiftCalculator;
import pl.lucki.furniture_api.domain.component.hanger.HangerComponent;
import pl.lucki.furniture_api.domain.component.hinge.HingeCalculator;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.model.StandardComponentDto;
import pl.lucki.furniture_api.domain.component.opening.OpeningComponent;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.component.veneer.VeneerComponent;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.ComponentPriceKey;
import pl.lucki.furniture_api.infrastructure.aspect.LogExecutionTime;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoBrandEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoMechanismWidthProfile;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoVariantEnum;

@Slf4j
@Service
@RequiredArgsConstructor
@LogExecutionTime
public class ComponentService {

    private static final int MM_IN_METER = 1000;
    private static final int HANGERS_QTY = 2;
    private static final String DASH = "_";
    private static final int LENGTH_SCALE = 2;
    private static final RoundingMode ROUND_HALF_UP = RoundingMode.HALF_UP;
    private static final RoundingMode ROUND_UP = RoundingMode.CEILING;

    private static final String DRAINER_SYSTEM_MODEL_PREFIX = "DRAINER_SYSTEM_";
    private static final String HINGE_MODEL_BLUM_STANDARD_QUIET = "BLUM_STANDARD_QUIET";
    private static final String HINGE_MODEL_BLUM_BIFOLD_170 = "BLUM_BIFOLD_170";
    private static final int BIFOLD_HINGE_QTY = 2;
    private static final String HANGER_MODEL_BLUM_STANDARD = "BLUM_STANDARD";
    private static final String COMPONENT_LIST_NOT_NULL = "componentList cannot be null";
    private static final String COMPONENT_SET_NOT_NULL = "componentSet cannot be null";
    private final HingeCalculator hingeCalculator;
    private final GasLiftCalculator gasLiftCalculator;
    private final ComponentCatalogService componentCatalogService;

    private static BigDecimal getFrontMillingLengthMeters(CabinetRequest cabinetRequest, BoardDto boardDto) {
        long millimeters = (long) (UPWARDS.equals(cabinetRequest.getFrontType())
                ? boardDto.getSideX()
                : boardDto.getSideY()) * boardDto.getQuantity();
        return BigDecimal.valueOf(millimeters)
                .divide(BigDecimal.valueOf(MM_IN_METER), LENGTH_SCALE, ROUND_UP);
    }

    private static BigDecimal millimetersToMeters(long lengthMm) {
        return BigDecimal.valueOf(lengthMm)
                .divide(BigDecimal.valueOf(MM_IN_METER), LENGTH_SCALE, ROUND_HALF_UP);
    }

    public Set<ComponentDto> getAllComponents(CabinetRequest cabinetRequest, Set<BoardDto> boardSet,
            List<ComponentDto> componentList, PriceCatalogFacade priceCatalogFacade) {
        Objects.requireNonNull(cabinetRequest, "cabinetRequest cannot be null");
        Objects.requireNonNull(boardSet, "boardSet cannot be null");
        Objects.requireNonNull(componentList, COMPONENT_LIST_NOT_NULL);
        Objects.requireNonNull(priceCatalogFacade, "priceCatalogFacade cannot be null");

        List<ComponentDto> calculatedComponents = new ArrayList<>(componentList);

        calculateVeneerLength(boardSet, calculatedComponents);
        calculateHinges(cabinetRequest, boardSet, calculatedComponents);
        calculateHangers(cabinetRequest, calculatedComponents);
        calculateGasLift(cabinetRequest, boardSet, calculatedComponents);
        calculateOpenings(cabinetRequest, boardSet, calculatedComponents);
        calculateCornerMechanism(cabinetRequest, calculatedComponents);
        calculateCargoMechanism(cabinetRequest, calculatedComponents);
        calculateDrainerSystem(cabinetRequest, calculatedComponents);

        Set<ComponentDto> componentSet = sumDuplicatesAndCastToSet(calculatedComponents);
        assignPriceInfoToComponents(componentSet, priceCatalogFacade);
        return componentSet;
    }

    private void calculateGasLift(CabinetRequest cabinetRequest, Set<BoardDto> boardSet,
            List<ComponentDto> componentList) {
        if (!UPWARDS.equals(cabinetRequest.getFrontType())) {
            return;
        }

        boardSet.stream()
                .filter(board -> BoardNameEnum.FRONT_NAME.name().equals(board.getBoardName()))
                .forEach(boardDto -> componentList.add(
                        gasLiftCalculator.calcGTV(
                                boardDto.getSideY(),
                                boardDto.getSideX(),
                                buildGasLiftContext(cabinetRequest, boardDto))));
    }

    private String buildGasLiftContext(CabinetRequest cabinetRequest, BoardDto boardDto) {
        return "cabinetType=" + cabinetRequest.getCabinetType()
                + ", kitchenType=" + cabinetRequest.getKitchenCabinetType()
                + ", cabinetWidth=" + cabinetRequest.getWidth()
                + ", cabinetHeight=" + cabinetRequest.getHeight()
                + ", frontWidth=" + boardDto.getSideY()
                + ", frontHeight=" + boardDto.getSideX();
    }

    private void calculateHangers(CabinetRequest cabinetRequest, List<ComponentDto> componentList) {
        if (!cabinetRequest.isHanging()) {
            return;
        }

        componentList.add(HangerComponent.builder()
                .category(ComponentCategoryEnum.HANGER.name())
                .model(HANGER_MODEL_BLUM_STANDARD)
                .translationKey(getTranslationKey(ComponentCategoryEnum.HANGER.name(), HANGER_MODEL_BLUM_STANDARD))
                .quantity(HANGERS_QTY)
                .build());
    }

    private void calculateCornerMechanism(CabinetRequest cabinetRequest, List<ComponentDto> componentList) {
        CornerCabinetRequest cornerRequest = cabinetRequest.getCornerRequest();
        if (cornerRequest == null) {
            return;
        }

        CornerMechanismTypeEnum mechanism = cornerRequest.getMechanism();
        if (mechanism == null
                || mechanism == CornerMechanismTypeEnum.FIXED_SHELVES
                || mechanism == CornerMechanismTypeEnum.NONE
                || mechanism == CornerMechanismTypeEnum.BLIND_CORNER) {
            return;
        }

        String modelCode = mechanism.name();
        componentList.add(CornerMechanismComponent.builder()
                .category(ComponentCategoryEnum.CORNER_MECHANISM.name())
                .model(modelCode)
                .translationKey(getTranslationKey(ComponentCategoryEnum.CORNER_MECHANISM.name(), modelCode))
                .quantity(1)
                .mechanismModel(modelCode)
                .cabinetWidthA(cornerRequest.getWidthA())
                .cabinetWidthB(cornerRequest.getWidthB())
                .build());
    }

    private void calculateDrainerSystem(CabinetRequest cabinetRequest, List<ComponentDto> componentList) {
        if (cabinetRequest.getCabinetType() != CabinetTypeEnum.DRAINER) {
            return;
        }

        String modelCode = DRAINER_SYSTEM_MODEL_PREFIX + cabinetRequest.getWidth();
        componentList.add(DrainerSystemComponent.builder()
                .category(ComponentCategoryEnum.DRAINER_SYSTEM.name())
                .model(modelCode)
                .translationKey(getTranslationKey(ComponentCategoryEnum.DRAINER_SYSTEM.name(), modelCode))
                .quantity(1)
                .build());
    }

    private void calculateCargoMechanism(CabinetRequest cabinetRequest, List<ComponentDto> componentList) {
        if (cabinetRequest.getCabinetType() != CabinetTypeEnum.CARGO
                || cabinetRequest.getCargoVariant() != CargoVariantEnum.MECHANISM) {
            return;
        }

        int drawerQuantity = cabinetRequest.getDrawerRequest() != null
                && cabinetRequest.getDrawerRequest().getDrawerQuantity() > 0
                ? cabinetRequest.getDrawerRequest().getDrawerQuantity()
                : 3;
        CargoBrandEnum brand = cabinetRequest.getCargoBrand() != null
                ? cabinetRequest.getCargoBrand()
                : CargoBrandEnum.defaultBrand();
        String modelCode = CargoMechanismWidthProfile.pickForWidth(cabinetRequest.getWidth())
                .toModelCode(brand, drawerQuantity);
        componentList.add(StandardComponentDto.builder()
                .category(ComponentCategoryEnum.CARGO_MECHANISM.name())
                .model(modelCode)
                .translationKey(getTranslationKey(ComponentCategoryEnum.CARGO_MECHANISM.name(), modelCode))
                .quantity(1)
                .build());
    }

    private void calculateOpenings(CabinetRequest cabinetRequest, Set<BoardDto> boardSet,
            List<ComponentDto> componentList) {
        if (cabinetRequest.getOpeningType() == null
                || cabinetRequest.getOpeningType() == OpeningModelEnum.NONE
                || cabinetRequest.getFrontType() == FrontTypeEnum.OPEN) {
            return;
        }

        switch (cabinetRequest.getOpeningType()) {
            case HANDLE -> addHandleOpening(boardSet, componentList);
            case CLICK -> addClickOpening(boardSet, componentList);
            case MILLED -> addMilledOpening(cabinetRequest, boardSet, componentList);
            default -> {
                // No additional opening component for unsupported/default opening types — intentional
            }
        }
    }

    private void addHandleOpening(Set<BoardDto> boardSet, List<ComponentDto> componentList) {
        int frontsQty = countFronts(boardSet);
        componentList.add(OpeningComponent.builder()
                .category(ComponentCategoryEnum.OPENING.name())
                .model(OpeningModelEnum.HANDLE.name())
                .translationKey(getTranslationKey(ComponentCategoryEnum.OPENING.name(), OpeningModelEnum.HANDLE.name()))
                .quantity(frontsQty)
                .build());
    }

    private void addClickOpening(Set<BoardDto> boardSet, List<ComponentDto> componentList) {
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
                .filter(board -> BoardNameEnum.FRONT_NAME.name().equals(board.getBoardName()))
                .forEach(boardDto -> componentList.add(OpeningComponent.builder()
                        .category(ComponentCategoryEnum.OPENING.name())
                        .model(OpeningModelEnum.MILLED.name())
                        .translationKey(getTranslationKey(
                                ComponentCategoryEnum.OPENING.name(),
                                OpeningModelEnum.MILLED.name()))
                        .quantity(getFrontMillingLengthMeters(cabinetRequest, boardDto).doubleValue())
                        .build()));
    }

    private int countFronts(Set<BoardDto> boardSet) {
        return boardSet.stream()
                .filter(board -> Set.of(BoardNameEnum.FRONT_NAME.name(), BoardNameEnum.FRONT_DRAWER_NAME.name())
                        .contains(board.getBoardName()))
                .mapToInt(BoardDto::getQuantity)
                .sum();
    }

    private void calculateHinges(CabinetRequest cabinetRequest, Set<BoardDto> boardSet,
            List<ComponentDto> componentList) {
        if (CabinetTypeEnum.DISHWASHER.equals(cabinetRequest.getCabinetType())) {
            return;
        }

        boolean upwards = UPWARDS.equals(cabinetRequest.getFrontType());
        boardSet.stream()
                .filter(board -> BoardNameEnum.FRONT_NAME.name().equals(board.getBoardName()))
                .forEach(boardDto -> componentList.add(buildHingeComponent(cabinetRequest, boardDto, upwards)));

        boardSet.stream()
                .filter(board -> BoardNameEnum.BIFOLD_INNER_FRONT.name().equals(board.getBoardName()))
                .forEach(boardDto -> componentList.add(HingeComponent.builder()
                        .category(ComponentCategoryEnum.HINGE.name())
                        .model(HINGE_MODEL_BLUM_BIFOLD_170)
                        .translationKey(getTranslationKey(
                                ComponentCategoryEnum.HINGE.name(),
                                HINGE_MODEL_BLUM_BIFOLD_170))
                        .quantity(BIFOLD_HINGE_QTY)
                        .build()));
    }

    private HingeComponent buildHingeComponent(CabinetRequest cabinetRequest, BoardDto boardDto, boolean upwards) {
        int hingeQuantityPerFront = hingeCalculator.hingeQuantityCalc(
                upwards ? boardDto.getSideY() : boardDto.getSideX(),
                upwards ? boardDto.getSideX() : boardDto.getSideY(),
                cabinetRequest.getMaterialRequest().getFrontBoardThickness(),
                cabinetRequest.getMaterialRequest().getFrontMaterial());
        int totalHingeQuantity = Math.multiplyExact(boardDto.getQuantity(), hingeQuantityPerFront);

        return HingeComponent.builder()
                .category(ComponentCategoryEnum.HINGE.name())
                .model(HINGE_MODEL_BLUM_STANDARD_QUIET)
                .translationKey(getTranslationKey(ComponentCategoryEnum.HINGE.name(), HINGE_MODEL_BLUM_STANDARD_QUIET))
                .quantity(totalHingeQuantity)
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
        for (ComponentDto component : componentSet) {
            assignPriceToComponent(component, cache, priceCatalogFacade);
        }
        log.debug("Assigned prices to components.");
    }

    private void assignPriceToComponent(ComponentDto component, Map<ComponentPriceKey, PriceEntryDto> cache,
            PriceCatalogFacade priceCatalogFacade) {
        if (component.getCategory() == null || component.getModel() == null) {
            log.warn("Skipping component pricing because category/model is missing: {}", component);
            ensurePriceEntryPresent(component);
            return;
        }

        try {
            ComponentPriceKey priceKey = ComponentPriceKey.from(component);
            PriceEntryDto catalogPrice = cache.computeIfAbsent(
                    priceKey,
                    key -> priceCatalogFacade.getPrice(key).orElse(null));

            PriceEntryDto effectivePrice = catalogPrice != null ? catalogPrice : component.getPriceEntry();
            component.setPriceEntry(effectivePrice != null ? effectivePrice : PriceEntryDto.empty());

            if (component.getPriceEntry().hasPrice()) {
                component.setTotalPrice(component.getPriceEntry().getPrice()
                        .multiply(BigDecimal.valueOf(component.getQuantity()))
                        .setScale(2, ROUND_HALF_UP));
            }
        } catch (IllegalArgumentException ex) {
            log.warn("Failed to assign price to component '{}-{}': {}",
                    component.getCategory(), component.getModel(), ex.getMessage());
            ensurePriceEntryPresent(component);
        }
    }

    private void ensurePriceEntryPresent(ComponentDto component) {
        if (component.getPriceEntry() == null) {
            component.setPriceEntry(PriceEntryDto.empty());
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

    private Set<ComponentDto> mergeDuplicates(Collection<ComponentDto> components) {
        Map<ComponentDto, ComponentDto> map = new HashMap<>();
        for (ComponentDto component : components) {
            if (component == null) {
                log.warn("Skipping null component in mergeDuplicates");
                continue;
            }
            ComponentDto accumulated = map.get(component);
            if (accumulated == null) {
                map.put(component, component.copy());
            } else {
                double sum = BigDecimal.valueOf(accumulated.getQuantity())
                        .add(BigDecimal.valueOf(component.getQuantity()))
                        .doubleValue();
                accumulated.setQuantity(sum);
            }
        }
        return new TreeSet<>(map.values());
    }

    public void calculateVeneerLength(Set<BoardDto> boardSet, List<ComponentDto> componentList) {
        Objects.requireNonNull(boardSet, "boardSet cannot be null");
        Objects.requireNonNull(componentList, COMPONENT_LIST_NOT_NULL);

        Map<String, Long> millimetersByKey = aggregateVeneerLengths(boardSet);
        for (Map.Entry<String, Long> entry : millimetersByKey.entrySet()) {
            addVeneerComponent(entry.getKey(), entry.getValue(), componentList);
        }
    }

    private Map<String, Long> aggregateVeneerLengths(Set<BoardDto> boardSet) {
        Map<String, Long> millimetersByKey = new HashMap<>();
        for (BoardDto board : boardSet) {
            long perBoardMm = (long) board.getVeneerX() * board.getSideX()
                    + (long) board.getVeneerY() * board.getSideY();
            long totalMm = perBoardMm * board.getQuantity();
            if (totalMm <= 0) {
                continue;
            }
            String key = board.getVeneerColor() + DASH + board.getBoardThickness();
            millimetersByKey.merge(key, totalMm, Long::sum);
        }
        return millimetersByKey;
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

    private String getTranslationKey(String componentCode, String modelCode) {
        return componentCatalogService.getVariant(componentCode, modelCode)
                .map(ComponentCatalogService.ComponentVariantDto::translationKey)
                .orElse(null);
    }
}
