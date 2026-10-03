package pl.lucki.furniture_api.domain.component;

import static pl.lucki.furniture_api.domain.board.front.FrontTypeEnum.DOWNWARDS;
import static pl.lucki.furniture_api.domain.board.front.FrontTypeEnum.UPWARDS;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.board.structure.SegmentCabinetRequests;
import pl.lucki.furniture_api.domain.board.structure.SegmentCalculator;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetCalculationProfileResolver;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.domain.component.corner.CornerMechanismComponent;
import pl.lucki.furniture_api.domain.component.drainer.DrainerSystemComponent;
import pl.lucki.furniture_api.domain.component.hanger.HangerComponent;
import pl.lucki.furniture_api.domain.component.hinge.HingeCalculator;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.component.hinge.HingeModelResolver;
import pl.lucki.furniture_api.domain.component.lift.LiftCalculationInput;
import pl.lucki.furniture_api.domain.component.lift.LiftMechanismResolver;
import pl.lucki.furniture_api.domain.component.lift.LiftMechanismStrategy;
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
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;

@Slf4j
@Service
@RequiredArgsConstructor
@LogExecutionTime
public class ComponentService {

    private static final int MM_IN_METER = 1000;
    private static final int HANGERS_QTY = 2;
    /**
     * Zastępcza waga uchwytu (kg) dla frontu z uchwytem (OpeningModelEnum.HANDLE). Sygnalizuje silnikowi doboru
     * Aventos, że front NIE jest bezuchwytowy (push-to-open), więc nie wybiera wariantu Tip-On. Wartość celowo mała —
     * uchwyt nieznacznie podnosi efektywną wagę frontu (FG), a tym samym LF.
     */
    private static final double DEFAULT_HANDLE_WEIGHT_KG = 0.1;
    private static final String DASH = "_";
    private static final int LENGTH_SCALE = 2;
    private static final RoundingMode ROUND_HALF_UP = RoundingMode.HALF_UP;
    private static final RoundingMode ROUND_UP = RoundingMode.CEILING;

    private static final String DRAINER_SYSTEM_MODEL_PREFIX = "DRAINER_SYSTEM_";
    private static final String HINGE_MODEL_BLUM_BIFOLD_170 = "BLUM_BIFOLD_170";
    private static final int BIFOLD_HINGE_QTY = 2;
    private static final String HANGER_MODEL_BLUM_STANDARD = "BLUM_STANDARD";
    private static final String COMPONENT_LIST_NOT_NULL = "componentList cannot be null";
    private static final String COMPONENT_SET_NOT_NULL = "componentSet cannot be null";
    private final HingeCalculator hingeCalculator;
    private final LiftMechanismResolver liftMechanismResolver;
    private final ComponentCatalogService componentCatalogService;
    private final CabinetCalculationProfileResolver profileResolver;
    private final HingeModelResolver hingeModelResolver;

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
        calculateLiftMechanism(cabinetRequest, boardSet, calculatedComponents);
        calculateOpenings(cabinetRequest, boardSet, calculatedComponents);
        calculateCornerMechanism(cabinetRequest, calculatedComponents);
        calculateCargoMechanism(cabinetRequest, calculatedComponents);
        calculateDrainerSystem(cabinetRequest, calculatedComponents);

        Set<ComponentDto> componentSet = sumDuplicatesAndCastToSet(calculatedComponents);
        assignPriceInfoToComponents(componentSet, priceCatalogFacade);
        return componentSet;
    }

    private void calculateLiftMechanism(CabinetRequest cabinetRequest, Set<BoardDto> boardSet,
            List<ComponentDto> componentList) {
        calculateSegmentLiftMechanisms(cabinetRequest, boardSet, componentList);
        if (!UPWARDS.equals(cabinetRequest.getFrontType())) {
            return;
        }

        LiftMechanismStrategy strategy = liftMechanismResolver.resolve(cabinetRequest.getLiftMechanismType());
        List<BoardDto> frontBoards = boardSet.stream()
                .filter(board -> BoardNameEnum.FRONT_NAME.name().equals(board.getBoardName()))
                .toList();

        if (isFoldingFront(cabinetRequest)) {
            // Front składany HF top (symetryczny lub asymetryczny): 2 płyty frontu = JEDEN komplet mechanizmów —
            // strategia wołana raz (per-board emitowałaby zdublowany osprzęt z błędnymi wagami pojedynczych skrzydeł).
            if (!frontBoards.isEmpty()) {
                componentList.addAll(strategy.calculateLift(buildFoldingLiftInput(cabinetRequest, frontBoards)));
            }
            return;
        }

        frontBoards.forEach(boardDto -> componentList.addAll(
                strategy.calculateLift(buildLiftInput(cabinetRequest, boardDto, false))));
    }

    /**
     * Czy front szafki jest frontem składanym z dwóch skrzydeł (Aventos HF top) — niezależnie od symetrii.
     */
    private boolean isFoldingFront(CabinetRequest cabinetRequest) {
        LiftMechanismTypeEnum type = cabinetRequest.getLiftMechanismType();
        return type != null && type.isFoldingFront();
    }

    private LiftCalculationInput buildLiftInput(CabinetRequest cabinetRequest, BoardDto boardDto, boolean dropDown) {
        MaterialRequest materialRequest = cabinetRequest.getMaterialRequest();
        return LiftCalculationInput.builder()
                .frontWidthMm(boardDto.getSideY())
                .frontHeightMm(boardDto.getSideX())
                .frontThicknessMm(materialRequest != null ? materialRequest.getFrontBoardThickness() : 0)
                .frontMaterial(materialRequest != null ? materialRequest.getFrontMaterial() : null)
                .cabinetHeightMm(cabinetRequest.getHeight())
                .cabinetWidthMm(cabinetRequest.getWidth())
                .internalDepthMm(resolveInternalDepthMm(cabinetRequest))
                .frontWeightOverrideKg(null)
                .handleWeightKg(resolveHandleWeightKg(cabinetRequest))
                .allowThirdMechanism(cabinetRequest.isAllowThirdLiftMechanism())
                .preferTipOn(resolvePreferTipOn(cabinetRequest))
                .frontQuantity(boardDto.getQuantity())
                .asymmetricUpperFrontHeightMm(null)
                .asymmetricLowerFrontHeightMm(null)
                .frontsGapMm(0)
                .dropDown(dropDown)
                .context(buildLiftContext(cabinetRequest, boardDto))
                .build();
    }

    /**
     * Wejście doboru dla frontu składanego HF top (doc §10.4): dwie płyty {@code FRONT_NAME} składają się na JEDEN
     * front systemu — łączna wysokość/waga to suma płyt. {@code frontQuantity = 1}, bo komplet mechanizmów obsługuje
     * całą klapę, nie pojedyncze skrzydło.
     *
     * <p>Tryb asymetryczny ({@code hfUpperFrontHeightMm != null}): pola asymetrii niosą nominalne wysokości skrzydeł,
     * a kalkulator dobiera ramię po {@code TKH = 2 × górny front + szczelina}. Tryb symetryczny
     * ({@code hfUpperFrontHeightMm == null}): pola asymetrii puste → kalkulator dobiera po realnej wysokości
     * szafki.</p>
     */
    private LiftCalculationInput buildFoldingLiftInput(CabinetRequest cabinetRequest, List<BoardDto> frontBoards) {
        MaterialRequest materialRequest = cabinetRequest.getMaterialRequest();
        int combinedFrontHeightMm = frontBoards.stream()
                .mapToInt(board -> Math.multiplyExact(board.getSideX(), board.getQuantity()))
                .sum();
        int frontWidthMm = frontBoards.get(0).getSideY();
        int gapMm = resolveFrontsGapMm(cabinetRequest);
        Integer upperNominalMm = cabinetRequest.getHfUpperFrontHeightMm();
        boolean asymmetric = upperNominalMm != null;
        return LiftCalculationInput.builder()
                .frontWidthMm(frontWidthMm)
                .frontHeightMm(combinedFrontHeightMm)
                .frontThicknessMm(materialRequest != null ? materialRequest.getFrontBoardThickness() : 0)
                .frontMaterial(materialRequest != null ? materialRequest.getFrontMaterial() : null)
                .cabinetHeightMm(cabinetRequest.getHeight())
                .cabinetWidthMm(cabinetRequest.getWidth())
                .internalDepthMm(resolveInternalDepthMm(cabinetRequest))
                .frontWeightOverrideKg(null)
                .handleWeightKg(resolveHandleWeightKg(cabinetRequest))
                .allowThirdMechanism(cabinetRequest.isAllowThirdLiftMechanism())
                .preferTipOn(resolvePreferTipOn(cabinetRequest))
                .frontQuantity(1)
                .asymmetricUpperFrontHeightMm(upperNominalMm)
                .asymmetricLowerFrontHeightMm(
                        asymmetric ? resolveAsymmetricLowerFrontHeightMm(cabinetRequest, gapMm) : null)
                .frontsGapMm(asymmetric ? gapMm : 0)
                .context("asymmetricHf=" + asymmetric + ", cabinetType=" + cabinetRequest.getCabinetType()
                        + ", kitchenType=" + cabinetRequest.getKitchenCabinetType()
                        + ", cabinetWidth=" + cabinetRequest.getWidth()
                        + ", cabinetHeight=" + cabinetRequest.getHeight()
                        + ", combinedFrontHeight=" + combinedFrontHeightMm
                        + ", upperFrontNominal=" + upperNominalMm)
                .build();
    }

    /**
     * Szczelina między skrzydłami frontu składanego — kanoniczna wartość formuły typu szafki
     * ({@code horizontallySpaceBetweenTwoFronts}); fallback do domyślnych ustawień wymiarowych, gdy request nie niesie
     * typu szafki (ścieżki testowe).
     */
    private int resolveFrontsGapMm(CabinetRequest cabinetRequest) {
        if (cabinetRequest.getCabinetType() == null) {
            return UserDimensionSettings.defaults().getHorizontallySpaceBetweenTwoFrontsMm();
        }
        UserDimensionSettings dimensionSettings = cabinetRequest.getDimensionSettings() != null
                ? cabinetRequest.getDimensionSettings()
                : UserDimensionSettings.defaults();
        return profileResolver.resolve(cabinetRequest)
                .createCalculator(dimensionSettings)
                .horizontallySpaceBetweenTwoFronts();
    }

    /**
     * Nominalna wysokość DOLNEGO skrzydła asymetrycznego HF — wyliczana tą samą formułą, którą strategia frontu dzieli
     * płyty: {@code dolny = łączna wysokość frontu − szczelina − górny}. Null gdy brak formuły (brak typu
     * szafki/materiału) — kalkulator pominie wtedy walidację „większy front u góry".
     */
    private Integer resolveAsymmetricLowerFrontHeightMm(CabinetRequest cabinetRequest, int gapMm) {
        if (cabinetRequest.getCabinetType() == null || cabinetRequest.getMaterialRequest() == null) {
            return null;
        }
        UserDimensionSettings dimensionSettings = cabinetRequest.getDimensionSettings() != null
                ? cabinetRequest.getDimensionSettings()
                : UserDimensionSettings.defaults();
        CabinetTypeCalcFormulaInterface calculator = profileResolver.resolve(cabinetRequest)
                .createCalculator(dimensionSettings);
        int veneerQ = cabinetRequest.isVarnishedFront() ? 0 : 2;
        int totalBoardHeightMm = calculator.frontHeight(cabinetRequest, veneerQ);
        return totalBoardHeightMm - gapMm - cabinetRequest.getHfUpperFrontHeightMm();
    }

    /**
     * Realna głębokość wewnętrzna korpusu (LT) liczona kanoniczną formułą typu szafki — ta sama wartość, która decyduje
     * o walidacji LT w {@code AventosLiftCalculator}. Wcześniej przekazywano tu zewnętrzną głębokość z UI
     * ({@code getDepth()}), co zawyżało LT i fałszywie przepuszczało zbyt płytkie korpusy. Null-safe: gdy brak typu
     * szafki lub materiału (np. ścieżki testowe bez pełnego requestu) — fallback do głębokości zewnętrznej.
     */
    private int resolveInternalDepthMm(CabinetRequest cabinetRequest) {
        if (cabinetRequest.getCabinetType() == null || cabinetRequest.getMaterialRequest() == null) {
            return cabinetRequest.getDepth();
        }
        UserDimensionSettings dimensionSettings = cabinetRequest.getDimensionSettings() != null
                ? cabinetRequest.getDimensionSettings()
                : UserDimensionSettings.defaults();
        CabinetTypeCalcFormulaInterface calculator = profileResolver.resolve(cabinetRequest)
                .createCalculator(dimensionSettings);
        return calculator.internalDepth(cabinetRequest);
    }

    /**
     * Waga uchwytu (kg) na potrzeby efektywnej wagi frontu FG. Tylko front z fizycznym uchwytem
     * ({@link OpeningModelEnum#HANDLE}) wnosi wagę uchwytu; fronty bezuchwytowe (CLICK/MILLED/NONE) → 0.
     */
    private double resolveHandleWeightKg(CabinetRequest cabinetRequest) {
        return cabinetRequest.getOpeningType() == OpeningModelEnum.HANDLE ? DEFAULT_HANDLE_WEIGHT_KG : 0.0;
    }

    /**
     * Czy front jest bezuchwytowy push-to-open (Tip-On). Tylko {@link OpeningModelEnum#CLICK} oznacza otwieranie przez
     * naciśnięcie → wariant Tip-On. Front frezowany (MILLED) ma uchwyt wpuszczany (chwyt, nie push) → NIE Tip-On.
     */
    private boolean resolvePreferTipOn(CabinetRequest cabinetRequest) {
        return cabinetRequest.getOpeningType() == OpeningModelEnum.CLICK;
    }

    private String buildLiftContext(CabinetRequest cabinetRequest, BoardDto boardDto) {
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
            case CLICK -> {
                if (!clickOpeningHandledByLiftMechanism(cabinetRequest)) {
                    addClickOpening(boardSet, componentList);
                }
            }
            case MILLED -> addMilledOpening(cabinetRequest, boardSet, componentList);
            default -> {
                // No additional opening component for unsupported/default opening types — intentional
            }
        }
    }

    private boolean clickOpeningHandledByLiftMechanism(CabinetRequest cabinetRequest) {
        if (!UPWARDS.equals(cabinetRequest.getFrontType())) {
            return false;
        }
        LiftMechanismTypeEnum liftMechanismType = cabinetRequest.getLiftMechanismType() != null
                ? cabinetRequest.getLiftMechanismType()
                : LiftMechanismTypeEnum.defaultMechanism();
        return liftMechanismType.supportsIntegratedTipOn();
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
                .filter(board -> Set.of(BoardNameEnum.FRONT_NAME.name(), BoardNameEnum.FRONT_DRAWER_NAME.name(),
                                BoardNameEnum.DISHWASHER_FRONT.name())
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
        if (!upwards || liftMechanismRequiresClassicHinges(cabinetRequest)) {
            boardSet.stream()
                    .filter(board -> BoardNameEnum.FRONT_NAME.name().equals(board.getBoardName()))
                    .filter(board -> board.getSegmentIndex() == null)
                    .forEach(boardDto -> componentList.add(buildHingeComponent(cabinetRequest, boardDto, upwards)));
        }
        calculateSegmentFlapHinges(cabinetRequest, boardSet, componentList);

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

    /**
     * Klapa w segmencie słupka ({@code BoardDto.segmentIndex}): klasyczne zawiasy na krawędzi szerokości — dla klapy
     * do góry tylko przy podnośniku, który ich wymaga (GTV; Aventos montuje się na froncie bez zawiasów), dla klapy
     * w dół zawsze (zawiasy na dolnej krawędzi).
     */
    private void calculateSegmentFlapHinges(CabinetRequest cabinetRequest, Set<BoardDto> boardSet,
            List<ComponentDto> componentList) {
        segmentFlapFronts(cabinetRequest, boardSet).forEach((boardDto, segmentRequest) -> {
            if (isDropDownFlap(segmentRequest) || liftMechanismRequiresClassicHinges(segmentRequest)) {
                componentList.add(buildHingeComponent(segmentRequest, boardDto, true));
            }
        });
    }

    /**
     * Podnośniki klap w segmentach: dobór dla frontu segmentu z wysokością segmentu jako wysokością korpusu. Klapa
     * w dół zawsze dostaje siłowniki odwrócone GTV, niezależnie od podanego podnośnika.
     */
    private void calculateSegmentLiftMechanisms(CabinetRequest cabinetRequest, Set<BoardDto> boardSet,
            List<ComponentDto> componentList) {
        segmentFlapFronts(cabinetRequest, boardSet).forEach((boardDto, segmentRequest) -> {
            boolean dropDown = isDropDownFlap(segmentRequest);
            LiftMechanismTypeEnum mechanism = dropDown
                    ? LiftMechanismTypeEnum.GAS_GTV
                    : segmentRequest.getLiftMechanismType();
            componentList.addAll(liftMechanismResolver.resolve(mechanism)
                    .calculateLift(buildLiftInput(segmentRequest, boardDto, dropDown)));
        });
    }

    private static boolean isDropDownFlap(CabinetRequest segmentRequest) {
        return segmentRequest.getFrontType() == DOWNWARDS;
    }

    /**
     * Fronty klap segmentów z requestem segmentu (front klapy segmentu, podnośnik segmentu), w kolejności segmentów.
     */
    private Map<BoardDto, CabinetRequest> segmentFlapFronts(CabinetRequest cabinetRequest, Set<BoardDto> boardSet) {
        List<SegmentRequest> segments = SegmentCalculator.sortedSegments(cabinetRequest);
        Map<BoardDto, CabinetRequest> flaps = new LinkedHashMap<>();
        boardSet.stream()
                .filter(board -> BoardNameEnum.FRONT_NAME.name().equals(board.getBoardName()))
                .filter(board -> board.getSegmentIndex() != null && board.getSegmentIndex() < segments.size())
                .sorted(Comparator.comparing(BoardDto::getSegmentIndex))
                .forEach(board -> {
                    SegmentRequest segment = segments.get(board.getSegmentIndex());
                    flaps.put(board, SegmentCabinetRequests.forSegment(cabinetRequest, segment,
                            segment.getFrontType() == DOWNWARDS ? DOWNWARDS : UPWARDS));
                });
        return flaps;
    }

    private boolean liftMechanismRequiresClassicHinges(CabinetRequest cabinetRequest) {
        return liftMechanismResolver.resolve(cabinetRequest.getLiftMechanismType()).requiresClassicHinges();
    }

    /**
     * Dobiera zawiasy dla frontu i zaznacza na nim wiercenie puszek (liczba na sztukę i krawędź), żeby uwagi
     * produkcyjne wynikały z tego samego wyliczenia co ilość zawiasów w BOM.
     */
    private HingeComponent buildHingeComponent(CabinetRequest cabinetRequest, BoardDto boardDto, boolean upwards) {
        int hingeEdgeLengthMm = upwards ? boardDto.getSideY() : boardDto.getSideX();
        int hingeQuantityPerFront = hingeCalculator.hingeQuantityCalc(
                hingeEdgeLengthMm,
                upwards ? boardDto.getSideX() : boardDto.getSideY(),
                cabinetRequest.getMaterialRequest().getFrontBoardThickness(),
                cabinetRequest.getMaterialRequest().getFrontMaterial());
        boardDto.setHingeCountPerPiece(hingeQuantityPerFront);
        boardDto.setHingeEdgeLengthMm(hingeEdgeLengthMm);
        int totalHingeQuantity = Math.multiplyExact(boardDto.getQuantity(), hingeQuantityPerFront);
        FrontMountingTypeEnum mountingType = resolveFrontMountingType(cabinetRequest);
        String hingeModel = hingeModelResolver.resolve(mountingType);

        HingeComponent.HingeComponentBuilder<?, ?> builder = HingeComponent.builder()
                .category(ComponentCategoryEnum.HINGE.name())
                .model(hingeModel)
                .translationKey(getTranslationKey(ComponentCategoryEnum.HINGE.name(), hingeModel))
                .quantity(totalHingeQuantity);
        if (mountingType == FrontMountingTypeEnum.INSET) {
            builder.additionalInfo(List.of(
                    "application=INSET",
                    "manufacturerCode=" + HingeModelResolver.INSET_MANUFACTURER_CODE,
                    "includesMountingPlate=true"));
        }
        return builder.build();
    }

    private FrontMountingTypeEnum resolveFrontMountingType(CabinetRequest cabinetRequest) {
        if (cabinetRequest.getCabinetType() == null) {
            return cabinetRequest.getFrontMountingType() != null
                    ? cabinetRequest.getFrontMountingType()
                    : FrontMountingTypeEnum.OVERLAY;
        }
        return profileResolver.resolve(cabinetRequest).frontMountingType();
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
