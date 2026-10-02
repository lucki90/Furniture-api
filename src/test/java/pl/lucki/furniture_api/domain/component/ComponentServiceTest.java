package pl.lucki.furniture_api.domain.component;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetCalculationProfileResolver;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.domain.component.drainer.DrainerSystemComponent;
import pl.lucki.furniture_api.domain.component.feet.FeetComponent;
import pl.lucki.furniture_api.domain.component.gasLift.LiftComponent;
import pl.lucki.furniture_api.domain.component.hanger.HangerComponent;
import pl.lucki.furniture_api.domain.component.hinge.HingeCalculator;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.component.hinge.HingeModelResolver;
import pl.lucki.furniture_api.domain.component.lift.AbstractAventosLiftMechanismStrategy;
import pl.lucki.furniture_api.domain.component.lift.AventosHfTopLiftMechanismStrategy;
import pl.lucki.furniture_api.domain.component.lift.AventosHkSLiftMechanismStrategy;
import pl.lucki.furniture_api.domain.component.lift.AventosHkTopLiftMechanismStrategy;
import pl.lucki.furniture_api.domain.component.lift.AventosLiftCalculator;
import pl.lucki.furniture_api.domain.component.lift.LiftCalculationInput;
import pl.lucki.furniture_api.domain.component.lift.LiftMechanismResolver;
import pl.lucki.furniture_api.domain.component.lift.LiftMechanismStrategy;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.component.veneer.VeneerComponent;
import pl.lucki.furniture_api.domain.job.cutting.SheetWasteDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.ComponentPriceKey;
import pl.lucki.furniture_api.infrastructure.exception.BaseCalculationException;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoBrandEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoVariantEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

@ExtendWith(MockitoExtension.class)
class ComponentServiceTest {

    // Component model codes - match component_variant.model_code in database
    private static final String HINGE_MODEL_BLUM_STANDARD_QUIET = "BLUM_STANDARD_QUIET";
    private static final String HANGER_MODEL_BLUM_STANDARD = "BLUM_STANDARD";
    private static final String FEET_MODEL_KITCHEN_STANDARD = "KITCHEN_STANDARD";

    @Mock
    private PriceCatalogFacade priceCatalogFacade;

    @Mock
    private HingeCalculator hingeCalculator;

    @Mock
    private LiftMechanismResolver liftMechanismResolver;

    @Mock
    private LiftMechanismStrategy liftMechanismStrategy;

    @Mock
    private pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService componentCatalogService;

    private ComponentService componentService;

    @BeforeEach
    void setUp() {
        componentService = new ComponentService(
                hingeCalculator,
                liftMechanismResolver,
                componentCatalogService,
                new CabinetCalculationProfileResolver(),
                new HingeModelResolver());
    }

    @Nested
    class GetAllComponents {

        @Test
        void shouldThrowExceptionWhenCabinetRequestIsNull() {
            // given
            Set<BoardDto> boardSet = new HashSet<>();
            List<ComponentDto> componentList = new ArrayList<>();

            // when/then
            assertThatThrownBy(() ->
                    componentService.getAllComponents(null, boardSet, componentList, priceCatalogFacade))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("cabinetRequest cannot be null");
        }

        @Test
        void shouldThrowExceptionWhenBoardSetIsNull() {
            // given
            CabinetRequest request = CabinetRequest.builder().build();
            List<ComponentDto> componentList = new ArrayList<>();

            // when/then
            assertThatThrownBy(() ->
                    componentService.getAllComponents(request, null, componentList, priceCatalogFacade))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("boardSet cannot be null");
        }

        @Test
        void shouldThrowExceptionWhenComponentListIsNull() {
            // given
            CabinetRequest request = CabinetRequest.builder().build();
            Set<BoardDto> boardSet = new HashSet<>();

            // when/then
            assertThatThrownBy(() ->
                    componentService.getAllComponents(request, boardSet, null, priceCatalogFacade))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("componentList cannot be null");
        }

        @Test
        void shouldThrowExceptionWhenPriceCatalogFacadeIsNull() {
            // given
            CabinetRequest request = CabinetRequest.builder().build();
            Set<BoardDto> boardSet = new HashSet<>();
            List<ComponentDto> componentList = new ArrayList<>();

            // when/then
            assertThatThrownBy(() ->
                    componentService.getAllComponents(request, boardSet, componentList, null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("priceCatalogFacade cannot be null");
        }

        @Test
        void shouldReturnEmptySetForEmptyInputs() {
            // given
            CabinetRequest request = CabinetRequest.builder()
                    .openingType(OpeningModelEnum.NONE)
                    .frontType(FrontTypeEnum.OPEN)
                    .build();
            Set<BoardDto> boardSet = new HashSet<>();
            List<ComponentDto> componentList = new ArrayList<>();

            // when
            Set<ComponentDto> result = componentService.getAllComponents(
                    request, boardSet, componentList, priceCatalogFacade);

            // then
            assertThat(result).isEmpty();
        }

        @Test
        void shouldNotMutateInputComponentList() {
            // given
            CabinetRequest request = CabinetRequest.builder()
                    .isHanging(true)
                    .openingType(OpeningModelEnum.NONE)
                    .frontType(FrontTypeEnum.OPEN)
                    .build();
            Set<BoardDto> boardSet = new HashSet<>();
            List<ComponentDto> componentList = new ArrayList<>();

            // when
            Set<ComponentDto> result = componentService.getAllComponents(
                    request, boardSet, componentList, priceCatalogFacade);

            // then
            assertThat(componentList).isEmpty();
            assertThat(result)
                    .singleElement()
                    .isInstanceOf(HangerComponent.class);
        }
    }

    @Nested
    class CalculateVeneerLength {

        @Test
        void shouldThrowExceptionWhenBoardSetIsNull() {
            // when/then
            List<ComponentDto> emptyList = new ArrayList<>();
            assertThatThrownBy(() ->
                    componentService.calculateVeneerLength(null, emptyList))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("boardSet cannot be null");
        }

        @Test
        void shouldThrowExceptionWhenComponentListIsNull() {
            // when/then
            Set<BoardDto> emptySet = new HashSet<>();
            assertThatThrownBy(() ->
                    componentService.calculateVeneerLength(emptySet, null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("componentList cannot be null");
        }

        @Test
        void shouldNotAddVeneerForBoardsWithNoVeneer() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(600)
                    .sideY(400)
                    .veneerX(0) // no veneer on X
                    .veneerY(0) // no veneer on Y
                    .quantity(1)
                    .build();
            Set<BoardDto> boardSet = Set.of(board);
            List<ComponentDto> componentList = new ArrayList<>();

            // when
            componentService.calculateVeneerLength(boardSet, componentList);

            // then
            assertThat(componentList).isEmpty();
        }

        @Test
        void shouldCalculateVeneerLengthForSingleBoard() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(600)
                    .sideY(400)
                    .veneerX(2) // veneer on both X sides
                    .veneerY(0)
                    .veneerColor("WHITE")
                    .boardThickness(18)
                    .quantity(1)
                    .build();
            Set<BoardDto> boardSet = Set.of(board);
            List<ComponentDto> componentList = new ArrayList<>();

            // when
            componentService.calculateVeneerLength(boardSet, componentList);

            // then
            assertThat(componentList).hasSize(1);
            VeneerComponent veneer = (VeneerComponent) componentList.get(0);
            assertThat(veneer.getCategory()).isEqualTo("VENEER");
            assertThat(veneer.getModel()).isEqualTo("WHITE_18");
            // 2 * 600mm = 1200mm = 1.2m
            assertThat(veneer.getQuantity()).isEqualTo(1.2);
        }

        @Test
        void shouldCalculateVeneerLengthForBothSides() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(600)
                    .sideY(400)
                    .veneerX(2) // veneer on both X sides
                    .veneerY(2) // veneer on both Y sides
                    .veneerColor("BLACK")
                    .boardThickness(18)
                    .quantity(1)
                    .build();
            Set<BoardDto> boardSet = Set.of(board);
            List<ComponentDto> componentList = new ArrayList<>();

            // when
            componentService.calculateVeneerLength(boardSet, componentList);

            // then
            assertThat(componentList).hasSize(1);
            VeneerComponent veneer = (VeneerComponent) componentList.get(0);
            // 2*600 + 2*400 = 1200 + 800 = 2000mm = 2.0m
            assertThat(veneer.getQuantity()).isEqualTo(2.0);
            assertThat(veneer.getModel()).isEqualTo("BLACK_18");
        }

        @Test
        void shouldMultiplyByQuantity() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(1000)
                    .sideY(500)
                    .veneerX(1)
                    .veneerY(0)
                    .veneerColor("RED")
                    .boardThickness(18)
                    .quantity(3)
                    .build();
            Set<BoardDto> boardSet = Set.of(board);
            List<ComponentDto> componentList = new ArrayList<>();

            // when
            componentService.calculateVeneerLength(boardSet, componentList);

            // then
            assertThat(componentList).hasSize(1);
            VeneerComponent veneer = (VeneerComponent) componentList.get(0);
            // 1*1000*3 = 3000mm = 3.0m
            assertThat(veneer.getQuantity()).isEqualTo(3.0);
        }

        @Test
        void shouldGroupVeneerByColorAndThickness() {
            // given
            BoardDto board1 = BoardDto.builder()
                    .sideX(500).sideY(300)
                    .veneerX(1).veneerY(0)
                    .veneerColor("WHITE").boardThickness(18)
                    .quantity(1)
                    .build();
            BoardDto board2 = BoardDto.builder()
                    .sideX(400).sideY(200)
                    .veneerX(1).veneerY(0)
                    .veneerColor("WHITE").boardThickness(18)
                    .quantity(1)
                    .build();
            Set<BoardDto> boardSet = Set.of(board1, board2);
            List<ComponentDto> componentList = new ArrayList<>();

            // when
            componentService.calculateVeneerLength(boardSet, componentList);

            // then
            assertThat(componentList).hasSize(1); // grouped by color_thickness
            VeneerComponent veneer = (VeneerComponent) componentList.get(0);
            // 500 + 400 = 900mm = 0.9m
            assertThat(veneer.getQuantity()).isEqualTo(0.9);
        }

        @Test
        void shouldSeparateVeneerByDifferentColorOrThickness() {
            // given
            BoardDto board1 = BoardDto.builder()
                    .sideX(500).sideY(300)
                    .veneerX(1).veneerY(0)
                    .veneerColor("WHITE").boardThickness(18)
                    .quantity(1)
                    .build();
            BoardDto board2 = BoardDto.builder()
                    .sideX(400).sideY(200)
                    .veneerX(1).veneerY(0)
                    .veneerColor("BLACK").boardThickness(18)
                    .quantity(1)
                    .build();
            Set<BoardDto> boardSet = Set.of(board1, board2);
            List<ComponentDto> componentList = new ArrayList<>();

            // when
            componentService.calculateVeneerLength(boardSet, componentList);

            // then
            assertThat(componentList).hasSize(2); // different colors
        }
    }

    @Nested
    class SumDuplicatesAndCastToSet {

        @Test
        void shouldThrowExceptionWhenComponentListIsNull() {
            // when/then
            assertThatThrownBy(() -> componentService.sumDuplicatesAndCastToSet(null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("componentList cannot be null");
        }

        @Test
        void shouldReturnEmptySetForEmptyList() {
            // given
            List<ComponentDto> componentList = new ArrayList<>();

            // when
            Set<ComponentDto> result = componentService.sumDuplicatesAndCastToSet(componentList);

            // then
            assertThat(result).isEmpty();
        }

        @Test
        void shouldMergeDuplicateComponents() {
            // given
            HingeComponent hinge1 = HingeComponent.builder()
                    .category(ComponentCategoryEnum.HINGE.name())
                    .model(HINGE_MODEL_BLUM_STANDARD_QUIET)
                    .quantity(2)
                    .build();
            HingeComponent hinge2 = HingeComponent.builder()
                    .category(ComponentCategoryEnum.HINGE.name())
                    .model(HINGE_MODEL_BLUM_STANDARD_QUIET)
                    .quantity(3)
                    .build();
            List<ComponentDto> componentList = List.of(hinge1, hinge2);

            // when
            Set<ComponentDto> result = componentService.sumDuplicatesAndCastToSet(new ArrayList<>(componentList));

            // then
            assertThat(result).hasSize(1);
            ComponentDto merged = result.iterator().next();
            assertThat(merged.getQuantity()).isEqualTo(5); // 2 + 3
        }

        @Test
        void shouldNotMergeDifferentComponents() {
            // given
            HingeComponent hinge = HingeComponent.builder()
                    .category(ComponentCategoryEnum.HINGE.name())
                    .model(HINGE_MODEL_BLUM_STANDARD_QUIET)
                    .quantity(2)
                    .build();
            FeetComponent feet = FeetComponent.builder()
                    .category(ComponentCategoryEnum.FEET.name())
                    .model(FEET_MODEL_KITCHEN_STANDARD)
                    .quantity(4)
                    .build();
            List<ComponentDto> componentList = List.of(hinge, feet);

            // when
            Set<ComponentDto> result = componentService.sumDuplicatesAndCastToSet(new ArrayList<>(componentList));

            // then
            assertThat(result).hasSize(2);
        }

        @Test
        void shouldSkipNullComponents() {
            // given
            HingeComponent hinge = HingeComponent.builder()
                    .category(ComponentCategoryEnum.HINGE.name())
                    .model(HINGE_MODEL_BLUM_STANDARD_QUIET)
                    .quantity(2)
                    .build();
            List<ComponentDto> componentList = new ArrayList<>();
            componentList.add(hinge);
            componentList.add(null);

            // when
            Set<ComponentDto> result = componentService.sumDuplicatesAndCastToSet(componentList);

            // then
            assertThat(result).hasSize(1);
        }

        @Test
        void shouldReturnTreeSetForSortedOutput() {
            // given
            FeetComponent feet = FeetComponent.builder()
                    .category(ComponentCategoryEnum.FEET.name())
                    .model(FEET_MODEL_KITCHEN_STANDARD)
                    .quantity(4)
                    .build();
            HingeComponent hinge = HingeComponent.builder()
                    .category(ComponentCategoryEnum.HINGE.name())
                    .model(HINGE_MODEL_BLUM_STANDARD_QUIET)
                    .quantity(2)
                    .build();
            List<ComponentDto> componentList = List.of(feet, hinge);

            // when
            Set<ComponentDto> result = componentService.sumDuplicatesAndCastToSet(new ArrayList<>(componentList));

            // then
            assertThat(result).isInstanceOf(TreeSet.class);
        }
    }

    @Nested
    class SumDuplicates {

        @Test
        void shouldThrowExceptionWhenNewComponentsIsNull() {
            // when/then
            TreeSet<ComponentDto> emptySet = new TreeSet<>();
            assertThatThrownBy(() ->
                    componentService.sumDuplicates(null, emptySet))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("newComponents cannot be null");
        }

        @Test
        void shouldThrowExceptionWhenExistingComponentsIsNull() {
            // when/then
            List<ComponentDto> emptyList = new ArrayList<>();
            assertThatThrownBy(() ->
                    componentService.sumDuplicates(emptyList, null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("existingComponents cannot be null");
        }

        @Test
        void shouldMergeNewComponentsIntoExisting() {
            // given
            HingeComponent existing = HingeComponent.builder()
                    .category(ComponentCategoryEnum.HINGE.name())
                    .model(HINGE_MODEL_BLUM_STANDARD_QUIET)
                    .quantity(2)
                    .build();
            HingeComponent newComponent = HingeComponent.builder()
                    .category(ComponentCategoryEnum.HINGE.name())
                    .model(HINGE_MODEL_BLUM_STANDARD_QUIET)
                    .quantity(3)
                    .build();

            Set<ComponentDto> existingSet = new TreeSet<>();
            existingSet.add(existing);
            List<ComponentDto> newComponents = List.of(newComponent);

            // when
            Set<ComponentDto> result = componentService.sumDuplicates(newComponents, existingSet);

            // then
            assertThat(result).hasSize(1);
            assertThat(result.iterator().next().getQuantity()).isEqualTo(5);
        }
    }

    @Nested
    class AssignPriceInfoToComponents {

        @Test
        void shouldThrowExceptionWhenComponentSetIsNull() {
            // when/then
            assertThatThrownBy(() ->
                    componentService.assignPriceInfoToComponents(null, priceCatalogFacade))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("componentSet cannot be null");
        }

        @Test
        void shouldThrowExceptionWhenPriceCatalogFacadeIsNull() {
            // when/then
            TreeSet<ComponentDto> emptySet = new TreeSet<>();
            assertThatThrownBy(() ->
                    componentService.assignPriceInfoToComponents(emptySet, null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("priceCatalogFacade cannot be null");
        }

        @Test
        void shouldDoNothingForEmptySet() {
            // given
            Set<ComponentDto> emptySet = new TreeSet<>();

            // when
            componentService.assignPriceInfoToComponents(emptySet, priceCatalogFacade);

            // then - no exception, no changes
            assertThat(emptySet).isEmpty();
        }

        @Test
        void shouldAssignPriceFromCatalog() {
            // given
            HingeComponent hinge = HingeComponent.builder()
                    .category(ComponentCategoryEnum.HINGE.name())
                    .model(HINGE_MODEL_BLUM_STANDARD_QUIET)
                    .quantity(4)
                    .build();
            Set<ComponentDto> componentSet = new TreeSet<>();
            componentSet.add(hinge);

            PriceEntryDto priceEntry = PriceEntryDto.builder()
                    .price(new BigDecimal("15.00"))
                    .unit("szt")
                    .build();

            when(priceCatalogFacade.getPrice(any(ComponentPriceKey.class)))
                    .thenReturn(Optional.of(priceEntry));

            // when
            componentService.assignPriceInfoToComponents(componentSet, priceCatalogFacade);

            // then
            ComponentDto result = componentSet.iterator().next();
            assertThat(result.getPriceEntry()).isEqualTo(priceEntry);
            assertThat(result.getTotalPrice()).isEqualTo(new BigDecimal("60.00")); // 15 * 4
        }

        @Test
        void shouldSetEmptyPriceEntryWhenComponentHasNullCategory() {
            // given
            HingeComponent hinge = HingeComponent.builder()
                    .category(null)
                    .model(HINGE_MODEL_BLUM_STANDARD_QUIET)
                    .quantity(2)
                    .build();
            Set<ComponentDto> componentSet = new TreeSet<>();
            componentSet.add(hinge);

            // when
            componentService.assignPriceInfoToComponents(componentSet, priceCatalogFacade);

            // then
            ComponentDto result = componentSet.iterator().next();
            assertThat(result.getPriceEntry()).isNotNull();
            assertThat(result.getPriceEntry().getPrice()).isNull();
        }

        @Test
        void shouldSetEmptyPriceEntryWhenComponentHasNullModel() {
            // given
            HingeComponent hinge = HingeComponent.builder()
                    .category(ComponentCategoryEnum.HINGE.name())
                    .model(null)
                    .quantity(2)
                    .build();
            Set<ComponentDto> componentSet = new TreeSet<>();
            componentSet.add(hinge);

            // when
            componentService.assignPriceInfoToComponents(componentSet, priceCatalogFacade);

            // then
            ComponentDto result = componentSet.iterator().next();
            assertThat(result.getPriceEntry()).isNotNull();
        }

        @Test
        void shouldSetEmptyPriceEntryWhenComponentPriceLookupFails() {
            // given
            HingeComponent hinge = HingeComponent.builder()
                    .category(ComponentCategoryEnum.HINGE.name())
                    .model(HINGE_MODEL_BLUM_STANDARD_QUIET)
                    .quantity(2)
                    .build();
            Set<ComponentDto> componentSet = new TreeSet<>();
            componentSet.add(hinge);

            when(priceCatalogFacade.getPrice(any(ComponentPriceKey.class)))
                    .thenReturn(Optional.empty());

            // when
            componentService.assignPriceInfoToComponents(componentSet, priceCatalogFacade);

            // then
            ComponentDto result = componentSet.iterator().next();
            assertThat(result.getPriceEntry()).isNotNull();
            assertThat(result.getPriceEntry().getPrice()).isNull();
        }

        @Test
        void shouldPreserveExistingWastePriceWhenCatalogHasNoComponentPrice() {
            // given
            SheetWasteDto waste = SheetWasteDto.builder()
                    .category(ComponentCategoryEnum.SHEET_WASTE.name())
                    .model("CHIPBOARD_WHITE_18")
                    .quantity(2.5)
                    .priceEntry(PriceEntryDto.builder()
                            .price(new BigDecimal("40.00"))
                            .unit("m2")
                            .build())
                    .build();
            Set<ComponentDto> componentSet = new TreeSet<>();
            componentSet.add(waste);

            when(priceCatalogFacade.getPrice(any(ComponentPriceKey.class)))
                    .thenReturn(Optional.empty());

            // when
            componentService.assignPriceInfoToComponents(componentSet, priceCatalogFacade);

            // then
            ComponentDto result = componentSet.iterator().next();
            assertThat(result.getPriceEntry().getPrice()).isEqualByComparingTo("40.00");
            assertThat(result.getTotalPrice()).isEqualByComparingTo("100.00");
        }

        @Test
        void shouldPropagateUnexpectedPricingRuntimeExceptions() {
            // given
            HingeComponent hinge = HingeComponent.builder()
                    .category(ComponentCategoryEnum.HINGE.name())
                    .model(HINGE_MODEL_BLUM_STANDARD_QUIET)
                    .quantity(2)
                    .build();
            Set<ComponentDto> componentSet = new TreeSet<>();
            componentSet.add(hinge);

            when(priceCatalogFacade.getPrice(any(ComponentPriceKey.class)))
                    .thenThrow(new RuntimeException("catalog failure"));

            // when/then
            assertThatThrownBy(() -> componentService.assignPriceInfoToComponents(componentSet, priceCatalogFacade))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("catalog failure");
        }
    }

    @Nested
    class HingeCalculation {

        @Test
        void shouldNotAddHingesForOpenFront() {
            // given
            CabinetRequest request = CabinetRequest.builder()
                    .frontType(FrontTypeEnum.OPEN)
                    .openingType(OpeningModelEnum.NONE)
                    .build();
            Set<BoardDto> boardSet = new HashSet<>();
            List<ComponentDto> componentList = new ArrayList<>();

            // when
            Set<ComponentDto> result = componentService.getAllComponents(
                    request, boardSet, componentList, priceCatalogFacade);

            // then
            assertThat(result.stream()
                    .filter(c -> ComponentCategoryEnum.HINGE.name().equals(c.getCategory()))
                    .findAny()).isEmpty();
        }

        @Test
        void shouldAddHingesForOneDoorFront() {
            // given
            MaterialRequest materialRequest = MaterialRequest.builder()
                    .frontBoardThickness(18)
                    .frontMaterial("CHIPBOARD")
                    .build();
            CabinetRequest request = CabinetRequest.builder()
                    .frontType(FrontTypeEnum.ONE_DOOR)
                    .openingType(OpeningModelEnum.NONE)
                    .materialRequest(materialRequest)
                    .build();

            BoardDto frontBoard = BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(500)
                    .sideY(700)
                    .quantity(1)
                    .veneerX(0)
                    .veneerY(0)
                    .build();
            Set<BoardDto> boardSet = Set.of(frontBoard);
            List<ComponentDto> componentList = new ArrayList<>();

            when(hingeCalculator.hingeQuantityCalc(anyInt(), anyInt(), anyInt(), anyString()))
                    .thenReturn(2);

            // when
            Set<ComponentDto> result = componentService.getAllComponents(
                    request, boardSet, componentList, priceCatalogFacade);

            // then
            Optional<ComponentDto> hingeOpt = result.stream()
                    .filter(c -> ComponentCategoryEnum.HINGE.name().equals(c.getCategory()))
                    .findFirst();
            assertThat(hingeOpt).isPresent();
            assertThat(hingeOpt.get().getModel()).isEqualTo(HINGE_MODEL_BLUM_STANDARD_QUIET);
        }

        @Test
        @DisplayName("drzwi: puszki na sztukę wzdłuż wysokości frontu (sideX), szuflada bez puszek")
        void shouldMarkHingeDrillingAlongDoorHeight() {
            // given — dwa jednakowe fronty drzwi 712 × 394 i front szuflady
            CabinetRequest request = CabinetRequest.builder()
                    .frontType(FrontTypeEnum.TWO_DOORS)
                    .openingType(OpeningModelEnum.NONE)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .frontMaterial("CHIPBOARD")
                            .build())
                    .build();
            BoardDto doors = BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(712)
                    .sideY(394)
                    .quantity(2)
                    .build();
            BoardDto drawerFront = BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_DRAWER_NAME.name())
                    .sideX(140)
                    .sideY(794)
                    .quantity(1)
                    .build();
            when(hingeCalculator.hingeQuantityCalc(eq(712), eq(394), anyInt(), anyString())).thenReturn(2);

            // when
            Set<ComponentDto> result = componentService.getAllComponents(
                    request, Set.of(doors, drawerFront), new ArrayList<>(), priceCatalogFacade);

            // then
            assertThat(doors.getHingeCountPerPiece()).isEqualTo(2);
            assertThat(doors.getHingeEdgeLengthMm()).isEqualTo(712);
            assertThat(drawerFront.getHingeCountPerPiece()).isNull();
            assertThat(drawerFront.getHingeEdgeLengthMm()).isNull();
            assertThat(result.stream()
                    .filter(c -> ComponentCategoryEnum.HINGE.name().equals(c.getCategory()))
                    .mapToDouble(ComponentDto::getQuantity)
                    .sum()).isEqualTo(4.0);
        }

        @Test
        void shouldUseInsetHingeSetWithoutChangingCalculatedQuantity() {
            MaterialRequest materialRequest = MaterialRequest.builder()
                    .frontBoardThickness(18)
                    .frontMaterial("CHIPBOARD")
                    .build();
            CabinetRequest request = CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.STANDARD)
                    .frontMountingType(FrontMountingTypeEnum.INSET)
                    .frontType(FrontTypeEnum.ONE_DOOR)
                    .openingType(OpeningModelEnum.NONE)
                    .materialRequest(materialRequest)
                    .build();
            BoardDto frontBoard = BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(676)
                    .sideY(558)
                    .quantity(1)
                    .build();
            when(hingeCalculator.hingeQuantityCalc(anyInt(), anyInt(), anyInt(), anyString()))
                    .thenReturn(2);

            Set<ComponentDto> result = componentService.getAllComponents(
                    request, Set.of(frontBoard), new ArrayList<>(), priceCatalogFacade);

            assertThat(result)
                    .filteredOn(HingeComponent.class::isInstance)
                    .singleElement()
                    .satisfies(hinge -> {
                        assertThat(hinge.getModel()).isEqualTo(HingeModelResolver.INSET_MODEL);
                        assertThat(hinge.getQuantity()).isEqualTo(2);
                        assertThat(hinge.getAdditionalInfo()).containsExactly(
                                "application=INSET",
                                "manufacturerCode=71B3750",
                                "includesMountingPlate=true");
                    });
        }

        @Test
        void shouldAddBifoldHingesForInnerBifoldFront() {
            // given
            CabinetRequest request = CabinetRequest.builder()
                    .frontType(FrontTypeEnum.ONE_DOOR)
                    .openingType(OpeningModelEnum.NONE)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .frontMaterial("CHIPBOARD")
                            .build())
                    .build();
            BoardDto bifoldInnerFront = BoardDto.builder()
                    .boardName(BoardNameEnum.BIFOLD_INNER_FRONT.name())
                    .sideX(700)
                    .sideY(250)
                    .quantity(1)
                    .build();
            Set<BoardDto> boardSet = Set.of(bifoldInnerFront);

            // when
            Set<ComponentDto> result = componentService.getAllComponents(
                    request, boardSet, new ArrayList<>(), priceCatalogFacade);

            // then
            assertThat(result)
                    .singleElement()
                    .extracting(ComponentDto::getModel, ComponentDto::getQuantity)
                    .containsExactly("BLUM_BIFOLD_170", 2.0);
        }
    }

    @Nested
    class LiftMechanismCalculation {

        @Test
        void shouldAddLiftForUpwardsFrontAndAddClassicHingesWhenMechanismRequiresThem() {
            // given — GAS_GTV-like mechanism: lift component + classic hinges
            CabinetRequest request = CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.STANDARD)
                    .frontType(FrontTypeEnum.UPWARDS)
                    .liftMechanismType(LiftMechanismTypeEnum.GAS_GTV)
                    .openingType(OpeningModelEnum.NONE)
                    .width(600)
                    .height(720)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .frontMaterial("CHIPBOARD")
                            .build())
                    .build();
            BoardDto frontBoard = BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(400)
                    .sideY(600)
                    .quantity(1)
                    .build();
            LiftComponent lift = LiftComponent.builder()
                    .category(ComponentCategoryEnum.LIFT.name())
                    .model("GTV_80N")
                    .quantity(2)
                    .force("80N")
                    .build();

            when(liftMechanismResolver.resolve(LiftMechanismTypeEnum.GAS_GTV)).thenReturn(liftMechanismStrategy);
            when(liftMechanismStrategy.calculateLift(any(LiftCalculationInput.class))).thenReturn(List.of(lift));
            when(liftMechanismStrategy.requiresClassicHinges()).thenReturn(true);
            when(hingeCalculator.hingeQuantityCalc(anyInt(), anyInt(), anyInt(), anyString())).thenReturn(2);

            // when
            Set<ComponentDto> result = componentService.getAllComponents(
                    request, Set.of(frontBoard), new ArrayList<>(), priceCatalogFacade);

            // then
            assertThat(result.stream().anyMatch(LiftComponent.class::isInstance)).isTrue();
            assertThat(result.stream()
                    .anyMatch(c -> ComponentCategoryEnum.HINGE.name().equals(c.getCategory()))).isTrue();
            // klapa na klasycznych zawiasach — puszki wzdłuż szerokości frontu (sideY)
            assertThat(frontBoard.getHingeCountPerPiece()).isEqualTo(2);
            assertThat(frontBoard.getHingeEdgeLengthMm()).isEqualTo(600);
        }

        @Test
        void shouldAddLiftButSuppressClassicHingesWhenMechanismIsFrontMountedOnly() {
            // given — HK-top-like mechanism: lift component, NO classic hinges
            CabinetRequest request = CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.STANDARD)
                    .frontType(FrontTypeEnum.UPWARDS)
                    .liftMechanismType(LiftMechanismTypeEnum.AVENTOS_HK_TOP)
                    .openingType(OpeningModelEnum.NONE)
                    .width(600)
                    .height(720)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .frontMaterial("CHIPBOARD")
                            .build())
                    .build();
            BoardDto frontBoard = BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(400)
                    .sideY(600)
                    .quantity(1)
                    .build();
            LiftComponent lift = LiftComponent.builder()
                    .category(ComponentCategoryEnum.LIFT.name())
                    .model("HK_TOP")
                    .quantity(2)
                    .build();

            when(liftMechanismResolver.resolve(LiftMechanismTypeEnum.AVENTOS_HK_TOP)).thenReturn(liftMechanismStrategy);
            when(liftMechanismStrategy.calculateLift(any(LiftCalculationInput.class))).thenReturn(List.of(lift));
            when(liftMechanismStrategy.requiresClassicHinges()).thenReturn(false);

            // when
            Set<ComponentDto> result = componentService.getAllComponents(
                    request, Set.of(frontBoard), new ArrayList<>(), priceCatalogFacade);

            // then
            assertThat(result.stream().anyMatch(LiftComponent.class::isInstance)).isTrue();
            assertThat(result.stream()
                    .anyMatch(c -> ComponentCategoryEnum.HINGE.name().equals(c.getCategory()))).isFalse();
        }

        @Test
        void shouldDeriveCanonicalInternalDepthAndHandleWeightForHandledFront() {
            // [P1 #2 / #3] front z uchwytem (HANDLE): LT = realna głębokość wewnętrzna z formuły STANDARD
            // (300 − 18 frontu − 2 frontShift = 280, brak pleców), handleWeight = 0.1, preferTipOn = false
            CabinetRequest request = CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.STANDARD)
                    .frontType(FrontTypeEnum.UPWARDS)
                    .liftMechanismType(LiftMechanismTypeEnum.AVENTOS_HK_TOP)
                    .openingType(OpeningModelEnum.HANDLE)
                    .width(600)
                    .height(720)
                    .depth(300)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .boxBoardThickness(18)
                            .frontMaterial("MDF")
                            .build())
                    .build();
            BoardDto frontBoard = BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(400)
                    .sideY(600)
                    .quantity(1)
                    .build();

            when(liftMechanismResolver.resolve(LiftMechanismTypeEnum.AVENTOS_HK_TOP)).thenReturn(liftMechanismStrategy);
            when(liftMechanismStrategy.calculateLift(any(LiftCalculationInput.class))).thenReturn(List.of());
            when(liftMechanismStrategy.requiresClassicHinges()).thenReturn(false);

            componentService.getAllComponents(request, Set.of(frontBoard), new ArrayList<>(), priceCatalogFacade);

            ArgumentCaptor<LiftCalculationInput> captor = ArgumentCaptor.forClass(LiftCalculationInput.class);
            verify(liftMechanismStrategy).calculateLift(captor.capture());
            LiftCalculationInput input = captor.getValue();
            assertThat(input.internalDepthMm()).isEqualTo(280);
            assertThat(input.handleWeightKg()).isEqualTo(0.1);
            assertThat(input.preferTipOn()).isFalse();
        }

        @Test
        void shouldFlagPreferTipOnForClickFrontWithoutHandleWeight() {
            // [P1 #3] front bezuchwytowy push-to-open (CLICK): handleWeight = 0.0, preferTipOn = true
            CabinetRequest request = CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.STANDARD)
                    .frontType(FrontTypeEnum.UPWARDS)
                    .liftMechanismType(LiftMechanismTypeEnum.AVENTOS_HK_S)
                    .openingType(OpeningModelEnum.CLICK)
                    .width(450)
                    .height(400)
                    .depth(300)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .boxBoardThickness(18)
                            .frontMaterial("MDF")
                            .build())
                    .build();
            BoardDto frontBoard = BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(350)
                    .sideY(450)
                    .quantity(1)
                    .build();

            when(liftMechanismResolver.resolve(LiftMechanismTypeEnum.AVENTOS_HK_S)).thenReturn(liftMechanismStrategy);
            when(liftMechanismStrategy.calculateLift(any(LiftCalculationInput.class))).thenReturn(List.of());
            when(liftMechanismStrategy.requiresClassicHinges()).thenReturn(false);

            componentService.getAllComponents(request, Set.of(frontBoard), new ArrayList<>(), priceCatalogFacade);

            ArgumentCaptor<LiftCalculationInput> captor = ArgumentCaptor.forClass(LiftCalculationInput.class);
            verify(liftMechanismStrategy).calculateLift(captor.capture());
            LiftCalculationInput input = captor.getValue();
            assertThat(input.handleWeightKg()).isEqualTo(0.0);
            assertThat(input.preferTipOn()).isTrue();
        }

        @Test
        void shouldNotAllowThirdMechanismByDefault() {
            // [P1] domyślnie flaga jest false → zbyt ciężki front kończy się błędem doboru (HTTP 422), a nie cichym
            // dobraniem trzeciego mechanizmu
            CabinetRequest request = liftCabinetRequest(false);
            BoardDto frontBoard = liftFrontBoard();

            when(liftMechanismResolver.resolve(LiftMechanismTypeEnum.AVENTOS_HK_S)).thenReturn(liftMechanismStrategy);
            when(liftMechanismStrategy.calculateLift(any(LiftCalculationInput.class))).thenReturn(List.of());
            when(liftMechanismStrategy.requiresClassicHinges()).thenReturn(false);

            componentService.getAllComponents(request, Set.of(frontBoard), new ArrayList<>(), priceCatalogFacade);

            ArgumentCaptor<LiftCalculationInput> captor = ArgumentCaptor.forClass(LiftCalculationInput.class);
            verify(liftMechanismStrategy).calculateLift(captor.capture());
            assertThat(captor.getValue().allowThirdMechanism()).isFalse();
        }

        @Test
        void shouldPassAllowThirdMechanismFlagWhenOptedIn() {
            // [P1] gdy użytkownik włączy „zezwól na trzeci mechanizm", flaga jest przekazywana do AventosLiftCalculator
            // (wcześniej ComponentService.buildLiftInput hardkodował allowThirdMechanism=false → ścieżka była martwa)
            CabinetRequest request = liftCabinetRequest(true);
            BoardDto frontBoard = liftFrontBoard();

            when(liftMechanismResolver.resolve(LiftMechanismTypeEnum.AVENTOS_HK_S)).thenReturn(liftMechanismStrategy);
            when(liftMechanismStrategy.calculateLift(any(LiftCalculationInput.class))).thenReturn(List.of());
            when(liftMechanismStrategy.requiresClassicHinges()).thenReturn(false);

            componentService.getAllComponents(request, Set.of(frontBoard), new ArrayList<>(), priceCatalogFacade);

            ArgumentCaptor<LiftCalculationInput> captor = ArgumentCaptor.forClass(LiftCalculationInput.class);
            verify(liftMechanismStrategy).calculateLift(captor.capture());
            assertThat(captor.getValue().allowThirdMechanism()).isTrue();
        }

        @Test
        void shouldCallStrategyOnceWithCombinedInputForAsymmetricHfFront() {
            // Asymetryczny HF top (doc §10.4): 2 płyty FRONT_NAME = JEDEN komplet mechanizmów — strategia wołana
            // dokładnie raz z łączną wysokością/szerokością frontu i polami asymetrii (per-board zdublowałoby BOM)
            CabinetRequest request = CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.STANDARD)
                    .frontType(FrontTypeEnum.UPWARDS)
                    .liftMechanismType(LiftMechanismTypeEnum.AVENTOS_HF_TOP)
                    .openingType(OpeningModelEnum.HANDLE)
                    .hfUpperFrontHeightMm(550)
                    .varnishedFront(true)
                    .width(600)
                    .height(700)
                    .depth(340)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .boxBoardThickness(18)
                            .frontMaterial("MDF")
                            .build())
                    .build();
            // Płyty jak z UpwardsFrontStrategy (lakierowane, totalBoardH=694, gap=3): górna 550, dolna 141
            BoardDto upperBoard = BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(550)
                    .sideY(596)
                    .quantity(1)
                    .build();
            BoardDto lowerBoard = BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(141)
                    .sideY(596)
                    .quantity(1)
                    .build();

            when(liftMechanismResolver.resolve(LiftMechanismTypeEnum.AVENTOS_HF_TOP)).thenReturn(liftMechanismStrategy);
            when(liftMechanismStrategy.calculateLift(any(LiftCalculationInput.class))).thenReturn(List.of());
            when(liftMechanismStrategy.requiresClassicHinges()).thenReturn(false);

            componentService.getAllComponents(
                    request, Set.of(upperBoard, lowerBoard), new ArrayList<>(), priceCatalogFacade);

            ArgumentCaptor<LiftCalculationInput> captor = ArgumentCaptor.forClass(LiftCalculationInput.class);
            verify(liftMechanismStrategy).calculateLift(captor.capture()); // dokładnie 1 wywołanie mimo 2 płyt
            LiftCalculationInput input = captor.getValue();
            assertThat(input.frontHeightMm()).isEqualTo(691); // 550 + 141 (suma płyt)
            assertThat(input.frontWidthMm()).isEqualTo(596);
            assertThat(input.frontQuantity()).isEqualTo(1);
            assertThat(input.asymmetricUpperFrontHeightMm()).isEqualTo(550);
            assertThat(input.asymmetricLowerFrontHeightMm()).isEqualTo(141); // 694 − 3 − 550 (formuła splitu)
            assertThat(input.frontsGapMm()).isEqualTo(3);
            assertThat(input.context()).contains("asymmetricHf=true");
        }

        @Test
        void shouldIncludeMergedBoardQuantityWhenBuildingSymmetricHfInput() {
            CabinetRequest request = CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.STANDARD)
                    .frontType(FrontTypeEnum.UPWARDS)
                    .liftMechanismType(LiftMechanismTypeEnum.AVENTOS_HF_TOP)
                    .openingType(OpeningModelEnum.HANDLE)
                    .varnishedFront(true)
                    .width(600)
                    .height(701)
                    .depth(340)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .boxBoardThickness(18)
                            .frontMaterial("MDF")
                            .build())
                    .build();
            BoardDto mergedEqualFrontBoards = BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(346)
                    .sideY(596)
                    .quantity(2)
                    .build();

            when(liftMechanismResolver.resolve(LiftMechanismTypeEnum.AVENTOS_HF_TOP)).thenReturn(liftMechanismStrategy);
            when(liftMechanismStrategy.calculateLift(any(LiftCalculationInput.class))).thenReturn(List.of());
            when(liftMechanismStrategy.requiresClassicHinges()).thenReturn(false);

            componentService.getAllComponents(
                    request, Set.of(mergedEqualFrontBoards), new ArrayList<>(), priceCatalogFacade);

            ArgumentCaptor<LiftCalculationInput> captor = ArgumentCaptor.forClass(LiftCalculationInput.class);
            verify(liftMechanismStrategy).calculateLift(captor.capture());
            LiftCalculationInput input = captor.getValue();
            assertThat(input.frontHeightMm()).isEqualTo(692);
            assertThat(input.frontWidthMm()).isEqualTo(596);
            assertThat(input.frontQuantity()).isEqualTo(1);
            assertThat(input.asymmetricUpperFrontHeightMm()).isNull();
        }

        @Test
        void symmetricLiftInputShouldCarryNoAsymmetryFields() {
            // Tryb symetryczny (hfUpperFrontHeightMm == null): pola asymetrii puste, gap 0 — zachowanie V1
            CabinetRequest request = liftCabinetRequest(false);
            BoardDto frontBoard = liftFrontBoard();

            when(liftMechanismResolver.resolve(LiftMechanismTypeEnum.AVENTOS_HK_S)).thenReturn(liftMechanismStrategy);
            when(liftMechanismStrategy.calculateLift(any(LiftCalculationInput.class))).thenReturn(List.of());
            when(liftMechanismStrategy.requiresClassicHinges()).thenReturn(false);

            componentService.getAllComponents(request, Set.of(frontBoard), new ArrayList<>(), priceCatalogFacade);

            ArgumentCaptor<LiftCalculationInput> captor = ArgumentCaptor.forClass(LiftCalculationInput.class);
            verify(liftMechanismStrategy).calculateLift(captor.capture());
            LiftCalculationInput input = captor.getValue();
            assertThat(input.asymmetricUpperFrontHeightMm()).isNull();
            assertThat(input.asymmetricLowerFrontHeightMm()).isNull();
            assertThat(input.frontsGapMm()).isZero();
        }

        private CabinetRequest liftCabinetRequest(boolean allowThirdLiftMechanism) {
            return CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.STANDARD)
                    .frontType(FrontTypeEnum.UPWARDS)
                    .liftMechanismType(LiftMechanismTypeEnum.AVENTOS_HK_S)
                    .openingType(OpeningModelEnum.HANDLE)
                    .allowThirdLiftMechanism(allowThirdLiftMechanism)
                    .width(600)
                    .height(600)
                    .depth(300)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .boxBoardThickness(18)
                            .frontMaterial("MDF")
                            .build())
                    .build();
        }

        private BoardDto liftFrontBoard() {
            return BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(600)
                    .sideY(600)
                    .quantity(1)
                    .build();
        }
    }

    /**
     * Test end-to-end realnej ścieżki doboru Aventos HK-S przez {@link ComponentService} z PRAWDZIWYM
     * {@link LiftMechanismResolver} + {@link AventosHkSLiftMechanismStrategy} (realny {@link AventosLiftCalculator},
     * tylko {@code ComponentCatalogService} / {@code PriceCatalogFacade} mockowane). Pokrywa lukę [P1]: opt-in
     * {@code allowThirdLiftMechanism} faktycznie ratuje zbyt ciężki front, a wymóg trzeciego mechanizmu zostaje
     * widocznym śladem w BOM.
     */
    @Nested
    class LiftMechanismEndToEnd {

        private ComponentService realFlowService;

        @BeforeEach
        void wireRealResolver() {
            AventosLiftCalculator calculator = new AventosLiftCalculator();
            LiftMechanismResolver realResolver = new LiftMechanismResolver(List.of(
                    new AventosHkTopLiftMechanismStrategy(calculator, componentCatalogService),
                    new AventosHkSLiftMechanismStrategy(calculator, componentCatalogService),
                    new AventosHfTopLiftMechanismStrategy(calculator, componentCatalogService)));
            realFlowService = new ComponentService(
                    hingeCalculator,
                    realResolver,
                    componentCatalogService,
                    new CabinetCalculationProfileResolver(),
                    new HingeModelResolver());
        }

        @Test
        void hkSClickFrontUsesIntegratedTipOnSkuWithoutGenericClickOpening() {
            // HK-S ma dedykowane SKU Tip-On (...T06). Generyczny OPENING CLICK nie może pojawić się obok, bo
            // zdublowałby osprzęt i wycenę push-to-open.
            when(componentCatalogService.getVariant(anyString(), anyString())).thenReturn(Optional.empty());
            when(priceCatalogFacade.getPrice(any(ComponentPriceKey.class))).thenReturn(Optional.empty());
            CabinetRequest request = hkSClickRequest();

            Set<ComponentDto> result = realFlowService.getAllComponents(
                    request, Set.of(hkSClickFront()), new ArrayList<>(), priceCatalogFacade);

            assertThat(result)
                    .filteredOn(c -> ComponentCategoryEnum.LIFT.name().equals(c.getCategory()))
                    .singleElement()
                    .satisfies(c -> assertThat(c.getModel()).isEqualTo("20K2C00T06"));
            assertThat(result)
                    .noneMatch(c -> ComponentCategoryEnum.OPENING.name().equals(c.getCategory())
                            && OpeningModelEnum.CLICK.name().equals(c.getModel()));
        }

        @Test
        void hkTopClickFrontStillAddsGenericClickOpeningBecauseItHasNoIntegratedTipOnSku() {
            // HK top nie ma wariantów Tip-On w katalogu, więc CLICK nadal musi zostać widoczny jako osobny komponent.
            when(componentCatalogService.getVariant(anyString(), anyString())).thenReturn(Optional.empty());
            when(priceCatalogFacade.getPrice(any(ComponentPriceKey.class))).thenReturn(Optional.empty());
            CabinetRequest request = hkTopClickRequest();

            Set<ComponentDto> result = realFlowService.getAllComponents(
                    request, Set.of(hkTopClickFront()), new ArrayList<>(), priceCatalogFacade);

            assertThat(result)
                    .filteredOn(c -> ComponentCategoryEnum.LIFT.name().equals(c.getCategory()))
                    .singleElement()
                    .satisfies(c -> assertThat(c.getModel()).isEqualTo("22K2500"));
            assertThat(result)
                    .anyMatch(c -> ComponentCategoryEnum.OPENING.name().equals(c.getCategory())
                            && OpeningModelEnum.CLICK.name().equals(c.getModel()));
        }

        private CabinetRequest hkSClickRequest() {
            return CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.STANDARD)
                    .frontType(FrontTypeEnum.UPWARDS)
                    .liftMechanismType(LiftMechanismTypeEnum.AVENTOS_HK_S)
                    .openingType(OpeningModelEnum.CLICK)
                    .width(450)
                    .height(400)
                    .depth(340)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .boxBoardThickness(18)
                            .frontMaterial("MDF")
                            .build())
                    .build();
        }

        private BoardDto hkSClickFront() {
            return BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(350)
                    .sideY(450)
                    .quantity(1)
                    .build();
        }

        private CabinetRequest hkTopClickRequest() {
            return CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.STANDARD)
                    .frontType(FrontTypeEnum.UPWARDS)
                    .liftMechanismType(LiftMechanismTypeEnum.AVENTOS_HK_TOP)
                    .openingType(OpeningModelEnum.CLICK)
                    .width(600)
                    .height(400)
                    .depth(340)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .boxBoardThickness(18)
                            .frontMaterial("MDF")
                            .build())
                    .build();
        }

        private BoardDto hkTopClickFront() {
            return BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(400)
                    .sideY(600)
                    .quantity(1)
                    .build();
        }

        @Test
        void heavyHkSFrontWithoutThirdMechanismFailsAsUserInputError() {
            // front 900×600×18 MDF, KH=400 → LF≈2955 > 2215 (hardMax HK-S) → ostrzeżenie + brak mechanizmu.
            // allowThirdLiftMechanism=false (domyślnie) → dobór niezgodny → BaseCalculationException (HTTP 422).
            CabinetRequest request = heavyHkSRequest(false);

            assertThatThrownBy(() -> realFlowService.getAllComponents(
                    request, Set.of(heavyHkSFront()), new ArrayList<>(), priceCatalogFacade))
                    .isInstanceOf(BaseCalculationException.class)
                    .satisfies(ex -> {
                        BaseCalculationException calc = (BaseCalculationException) ex;
                        assertThat(calc.getCode()).isEqualTo("ex.lift.aventos.not.compatible");
                        assertThat(calc.isUserInputError()).isTrue();
                        assertThat(calc.getArguments()).containsEntry("mechanism", "AVENTOS_HK_S");
                    });
        }

        @Test
        void heavyHkSFrontWithThirdMechanismPassesAndLeavesThirdMechanismTraceInBom() {
            // ten sam ciężki front z opcją trzeciego mechanizmu → effectiveLf = LF/1.5 ≈ 1970 → mechanizm 20K2E00.06.
            // BOM MUSI nieść 2 wiersze LIFT: standardowa para + oznaczony trzeci mechanizm jako wariant *_SINGLE.
            when(componentCatalogService.getVariant(anyString(), anyString())).thenReturn(Optional.empty());
            when(priceCatalogFacade.getPrice(any(ComponentPriceKey.class))).thenReturn(Optional.empty());
            CabinetRequest request = heavyHkSRequest(true);

            Set<ComponentDto> result = realFlowService.getAllComponents(
                    request, Set.of(heavyHkSFront()), new ArrayList<>(), priceCatalogFacade);

            List<ComponentDto> lifts = result.stream()
                    .filter(c -> ComponentCategoryEnum.LIFT.name().equals(c.getCategory()))
                    .toList();
            assertThat(lifts).hasSize(2);
            assertThat(lifts)
                    .extracting(ComponentDto::getModel)
                    .containsExactlyInAnyOrder("20K2E00.06", "20K2E00.06_SINGLE");

            List<ComponentDto> thirdMechanism = lifts.stream()
                    .filter(c -> c.getAdditionalInfo() != null
                            && c.getAdditionalInfo()
                            .contains(AbstractAventosLiftMechanismStrategy.THIRD_MECHANISM_NOTE))
                    .toList();
            assertThat(thirdMechanism).hasSize(1);
            assertThat(thirdMechanism.get(0).getModel()).isEqualTo("20K2E00.06_SINGLE");
            assertThat(thirdMechanism.get(0).getQuantity()).isEqualTo(1.0);
        }

        @Test
        void thirdMechanismShouldUseSingleVariantPriceInsteadOfPairPrice() {
            when(componentCatalogService.getVariant(anyString(), anyString())).thenReturn(Optional.empty());
            when(priceCatalogFacade.getPrice(any(ComponentPriceKey.class))).thenAnswer(invocation -> {
                ComponentPriceKey key = invocation.getArgument(0);
                if ("20K2E00.06".equals(key.model())) {
                    return Optional.of(priceEntry("104.50"));
                }
                if ("20K2E00.06_SINGLE".equals(key.model())) {
                    return Optional.of(priceEntry("52.25"));
                }
                return Optional.empty();
            });
            CabinetRequest request = heavyHkSRequest(true);

            Set<ComponentDto> result = realFlowService.getAllComponents(
                    request, Set.of(heavyHkSFront()), new ArrayList<>(), priceCatalogFacade);

            ComponentDto standardPair = result.stream()
                    .filter(c -> "20K2E00.06".equals(c.getModel()))
                    .findFirst()
                    .orElseThrow();
            ComponentDto thirdSingle = result.stream()
                    .filter(c -> "20K2E00.06_SINGLE".equals(c.getModel()))
                    .findFirst()
                    .orElseThrow();

            assertThat(standardPair.getTotalPrice()).isEqualByComparingTo(new BigDecimal("104.50"));
            assertThat(thirdSingle.getTotalPrice()).isEqualByComparingTo(new BigDecimal("52.25"));
        }

        private CabinetRequest heavyHkSRequest(boolean allowThirdLiftMechanism) {
            return CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.STANDARD)
                    .frontType(FrontTypeEnum.UPWARDS)
                    .liftMechanismType(LiftMechanismTypeEnum.AVENTOS_HK_S)
                    .openingType(OpeningModelEnum.NONE)
                    .allowThirdLiftMechanism(allowThirdLiftMechanism)
                    .width(900)
                    .height(400)
                    .depth(340)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .boxBoardThickness(18)
                            .frontMaterial("MDF")
                            .build())
                    .build();
        }

        private BoardDto heavyHkSFront() {
            return BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(600)
                    .sideY(900)
                    .quantity(1)
                    .build();
        }

        private PriceEntryDto priceEntry(String price) {
            return PriceEntryDto.builder()
                    .price(new BigDecimal(price))
                    .unit("GENERAL.UNIT_PIECE")
                    .currency("PLN")
                    .build();
        }

        @Test
        void heavyHfTopFrontWithoutThirdMechanismFailsAsUserInputError() {
            // HF top, KH=1200, FG≈20.99 kg (front 1180×1300×18 MDF, brak uchwytu) → LF≈25182 > 19300 (hardMax HF top,
            // overMaxIsWarningOnly=false) → dobór niezgodny. allowThirdLiftMechanism=false → BaseCalculationException (422).
            CabinetRequest request = heavyHfTopRequest(false);

            assertThatThrownBy(() -> realFlowService.getAllComponents(
                    request, Set.of(heavyHfTopFront()), new ArrayList<>(), priceCatalogFacade))
                    .isInstanceOf(BaseCalculationException.class)
                    .satisfies(ex -> {
                        BaseCalculationException calc = (BaseCalculationException) ex;
                        assertThat(calc.getCode()).isEqualTo("ex.lift.aventos.not.compatible");
                        assertThat(calc.isUserInputError()).isTrue();
                        assertThat(calc.getArguments()).containsEntry("mechanism", "AVENTOS_HF_TOP");
                    });
        }

        @Test
        void heavyHfTopFrontWithThirdMechanismPassesAndLeavesThirdMechanismTraceInBom() {
            // ten sam ciężki front HF top z opcją trzeciego mechanizmu → effectiveLf = LF/1.5 ≈ 16788 → mechanizm 22F2801.
            // HF top emituje też ramię (LIFT) i zawiasy (HINGE), więc filtrujemy po SKU mechanizmu: muszą być 2 wiersze
            // 22F2801 (para + oznaczony trzeci mechanizm), a wiersz z THIRD_MECHANISM_NOTE dokładnie jeden.
            when(componentCatalogService.getVariant(anyString(), anyString())).thenReturn(Optional.empty());
            when(priceCatalogFacade.getPrice(any(ComponentPriceKey.class))).thenReturn(Optional.empty());
            CabinetRequest request = heavyHfTopRequest(true);

            Set<ComponentDto> result = realFlowService.getAllComponents(
                    request, Set.of(heavyHfTopFront()), new ArrayList<>(), priceCatalogFacade);

            List<ComponentDto> mechanismLines = result.stream()
                    .filter(c -> ComponentCategoryEnum.LIFT.name().equals(c.getCategory()))
                    .filter(c -> c.getModel().startsWith("22F2801"))
                    .toList();
            assertThat(mechanismLines).hasSize(2);

            List<ComponentDto> thirdMechanism = mechanismLines.stream()
                    .filter(c -> c.getAdditionalInfo() != null
                            && c.getAdditionalInfo()
                            .contains(AbstractAventosLiftMechanismStrategy.THIRD_MECHANISM_NOTE))
                    .toList();
            assertThat(thirdMechanism).hasSize(1);
            assertThat(thirdMechanism.get(0).getModel()).isEqualTo("22F2801_SINGLE");
            assertThat(thirdMechanism.get(0).getQuantity()).isEqualTo(1.0);
        }

        private CabinetRequest heavyHfTopRequest(boolean allowThirdLiftMechanism) {
            return CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.STANDARD)
                    .frontType(FrontTypeEnum.UPWARDS)
                    .liftMechanismType(LiftMechanismTypeEnum.AVENTOS_HF_TOP)
                    .openingType(OpeningModelEnum.NONE)
                    .allowThirdLiftMechanism(allowThirdLiftMechanism)
                    .width(1300)
                    .height(1200)
                    .depth(400)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .boxBoardThickness(18)
                            .frontMaterial("MDF")
                            .build())
                    .build();
        }

        private BoardDto heavyHfTopFront() {
            return BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(1180)
                    .sideY(1300)
                    .quantity(1)
                    .build();
        }
    }

    @Nested
    class HangerCalculation {

        @Test
        void shouldAddHangersForHangingCabinet() {
            // given
            CabinetRequest request = CabinetRequest.builder()
                    .isHanging(true)
                    .frontType(FrontTypeEnum.OPEN)
                    .openingType(OpeningModelEnum.NONE)
                    .build();
            Set<BoardDto> boardSet = new HashSet<>();
            List<ComponentDto> componentList = new ArrayList<>();

            // when
            Set<ComponentDto> result = componentService.getAllComponents(
                    request, boardSet, componentList, priceCatalogFacade);

            // then
            Optional<ComponentDto> hangerOpt = result.stream()
                    .filter(c -> ComponentCategoryEnum.HANGER.name().equals(c.getCategory()))
                    .findFirst();
            assertThat(hangerOpt).isPresent();
            assertThat(hangerOpt.get().getQuantity()).isEqualTo(2);
            assertThat(hangerOpt.get().getModel()).isEqualTo(HANGER_MODEL_BLUM_STANDARD);
        }

        @Test
        void shouldNotAddHangersForNonHangingCabinet() {
            // given
            CabinetRequest request = CabinetRequest.builder()
                    .isHanging(false)
                    .frontType(FrontTypeEnum.OPEN)
                    .openingType(OpeningModelEnum.NONE)
                    .build();
            Set<BoardDto> boardSet = new HashSet<>();
            List<ComponentDto> componentList = new ArrayList<>();

            // when
            Set<ComponentDto> result = componentService.getAllComponents(
                    request, boardSet, componentList, priceCatalogFacade);

            // then
            assertThat(result.stream()
                    .filter(c -> ComponentCategoryEnum.HANGER.name().equals(c.getCategory()))
                    .findAny()).isEmpty();
        }
    }

    @Nested
    class OpeningCalculation {

        @Test
        void shouldAddHandleOpenings() {
            // given
            CabinetRequest request = CabinetRequest.builder()
                    .frontType(FrontTypeEnum.ONE_DOOR)
                    .openingType(OpeningModelEnum.HANDLE)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .frontMaterial("CHIPBOARD")
                            .build())
                    .build();

            BoardDto frontBoard = BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(500)
                    .sideY(700)
                    .quantity(1)
                    .veneerX(0).veneerY(0)
                    .build();
            Set<BoardDto> boardSet = Set.of(frontBoard);
            List<ComponentDto> componentList = new ArrayList<>();

            when(hingeCalculator.hingeQuantityCalc(anyInt(), anyInt(), anyInt(), anyString()))
                    .thenReturn(2);

            // when
            Set<ComponentDto> result = componentService.getAllComponents(
                    request, boardSet, componentList, priceCatalogFacade);

            // then
            Optional<ComponentDto> openingOpt = result.stream()
                    .filter(c -> ComponentCategoryEnum.OPENING.name().equals(c.getCategory()))
                    .findFirst();
            assertThat(openingOpt).isPresent();
            assertThat(openingOpt.get().getModel()).isEqualTo(OpeningModelEnum.HANDLE.name());
            assertThat(openingOpt.get().getQuantity()).isEqualTo(1);
        }

        @Test
        void shouldNotAddOpeningsForNoneType() {
            // given
            CabinetRequest request = CabinetRequest.builder()
                    .frontType(FrontTypeEnum.ONE_DOOR)
                    .openingType(OpeningModelEnum.NONE)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .frontMaterial("CHIPBOARD")
                            .build())
                    .build();

            BoardDto frontBoard = BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(500)
                    .sideY(700)
                    .quantity(1)
                    .veneerX(0).veneerY(0)
                    .build();
            Set<BoardDto> boardSet = Set.of(frontBoard);
            List<ComponentDto> componentList = new ArrayList<>();

            when(hingeCalculator.hingeQuantityCalc(anyInt(), anyInt(), anyInt(), anyString()))
                    .thenReturn(2);

            // when
            Set<ComponentDto> result = componentService.getAllComponents(
                    request, boardSet, componentList, priceCatalogFacade);

            // then
            assertThat(result.stream()
                    .filter(c -> ComponentCategoryEnum.OPENING.name().equals(c.getCategory()))
                    .findAny()).isEmpty();
        }

        @Test
        void shouldCalculateMilledOpeningLengthFromFrontWidthForStandardDoor() {
            // given
            CabinetRequest request = CabinetRequest.builder()
                    .frontType(FrontTypeEnum.ONE_DOOR)
                    .openingType(OpeningModelEnum.MILLED)
                    .materialRequest(MaterialRequest.builder()
                            .frontBoardThickness(18)
                            .frontMaterial("CHIPBOARD")
                            .build())
                    .build();
            BoardDto frontBoard = BoardDto.builder()
                    .boardName(BoardNameEnum.FRONT_NAME.name())
                    .sideX(500)
                    .sideY(700)
                    .quantity(2)
                    .build();

            when(hingeCalculator.hingeQuantityCalc(anyInt(), anyInt(), anyInt(), anyString()))
                    .thenReturn(2);

            // when
            Set<ComponentDto> result = componentService.getAllComponents(
                    request, Set.of(frontBoard), new ArrayList<>(), priceCatalogFacade);

            // then
            ComponentDto opening = result.stream()
                    .filter(component -> ComponentCategoryEnum.OPENING.name().equals(component.getCategory()))
                    .findFirst()
                    .orElseThrow();
            assertThat(opening.getQuantity()).isEqualTo(1.40);
        }
    }

    @Nested
    class DrainerCalculation {

        @Test
        void shouldAddDrainerSystemForDrainerCabinet() {
            // given
            CabinetRequest request = CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.DRAINER)
                    .frontType(FrontTypeEnum.OPEN)
                    .openingType(OpeningModelEnum.NONE)
                    .width(800)
                    .build();

            // when
            Set<ComponentDto> result = componentService.getAllComponents(
                    request, Set.of(), new ArrayList<>(), priceCatalogFacade);

            // then
            assertThat(result)
                    .singleElement()
                    .isInstanceOf(DrainerSystemComponent.class)
                    .extracting(ComponentDto::getModel)
                    .isEqualTo("DRAINER_SYSTEM_800");
        }
    }

    @Nested
    class CargoCalculation {

        @Test
        void shouldAddCargoMechanismComponentForMechanismVariant() {
            CabinetRequest request = CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.CARGO)
                    .cargoVariant(CargoVariantEnum.MECHANISM)
                    .cargoBrand(CargoBrandEnum.GTV)
                    .width(350)
                    .drawerRequest(pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest.builder()
                            .drawerQuantity(2)
                            .build())
                    .frontType(FrontTypeEnum.OPEN)
                    .openingType(OpeningModelEnum.NONE)
                    .build();

            Set<ComponentDto> result = componentService.getAllComponents(
                    request, Set.of(), new ArrayList<>(), priceCatalogFacade);

            assertThat(result)
                    .singleElement()
                    .extracting(ComponentDto::getCategory, ComponentDto::getModel)
                    .containsExactly(ComponentCategoryEnum.CARGO_MECHANISM.name(), "GTV_300_2");
        }
    }
}
