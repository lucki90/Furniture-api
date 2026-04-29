package pl.lucki.furniture_api.domain.component;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.component.drainer.DrainerSystemComponent;
import pl.lucki.furniture_api.domain.component.feet.FeetComponent;
import pl.lucki.furniture_api.domain.component.gasLift.GasLiftCalculator;
import pl.lucki.furniture_api.domain.component.gasLift.LiftComponent;
import pl.lucki.furniture_api.domain.component.hanger.HangerComponent;
import pl.lucki.furniture_api.domain.component.hinge.HingeCalculator;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.component.veneer.VeneerComponent;
import pl.lucki.furniture_api.domain.job.cutting.SheetWasteDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.ComponentPriceKey;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoBrandEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoVariantEnum;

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
    private GasLiftCalculator gasLiftCalculator;

    @Mock
    private pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService componentCatalogService;

    private ComponentService componentService;

    @BeforeEach
    void setUp() {
        componentService = new ComponentService(hingeCalculator, gasLiftCalculator, componentCatalogService);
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
    class GasLiftCalculation {

        @Test
        void shouldAddGasLiftForUpwardsFront() {
            // given
            CabinetRequest request = CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.STANDARD)
                    .frontType(FrontTypeEnum.UPWARDS)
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

            when(gasLiftCalculator.calcGTV(anyInt(), anyInt(), anyString())).thenReturn(lift);
            when(hingeCalculator.hingeQuantityCalc(anyInt(), anyInt(), anyInt(), anyString())).thenReturn(2);

            // when
            Set<ComponentDto> result = componentService.getAllComponents(
                    request, Set.of(frontBoard), new ArrayList<>(), priceCatalogFacade);

            // then
            assertThat(result.stream().anyMatch(LiftComponent.class::isInstance)).isTrue();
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
