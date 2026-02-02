package pl.lucki.furniture_api.domain.component;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.domain.board.util.MaterialTypeEnum;
import pl.lucki.furniture_api.domain.component.feet.FeetComponent;
import pl.lucki.furniture_api.domain.component.feet.FeetModelEnum;
import pl.lucki.furniture_api.domain.component.hanger.HangerModelEnum;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.component.hinge.HingeTypeEnum;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.component.veneer.VeneerComponent;
import pl.lucki.furniture_api.domain.component.veneer.VeneerModelEnum;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.rest.dto.MaterialRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryDto;

@ExtendWith(MockitoExtension.class)
class ComponentServiceTest {

  @Mock
  private PriceCatalogFacade priceCatalogFacade;

  private ComponentService componentService;

  @BeforeEach
  void setUp() {
    componentService = new ComponentService();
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
  }

  @Nested
  class CalculateVeneerLength {

    @Test
    void shouldThrowExceptionWhenBoardSetIsNull() {
      // when/then
      assertThatThrownBy(() ->
          componentService.calculateVeneerLength(null, new ArrayList<>()))
          .isInstanceOf(NullPointerException.class)
          .hasMessageContaining("boardSet cannot be null");
    }

    @Test
    void shouldThrowExceptionWhenComponentListIsNull() {
      // when/then
      assertThatThrownBy(() ->
          componentService.calculateVeneerLength(new HashSet<>(), null))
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
          .veneerColor("white")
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
      assertThat(veneer.getModel()).isEqualTo(VeneerModelEnum.WHITE_18.name());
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
          .veneerColor("black")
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
      assertThat(veneer.getModel()).isEqualTo(VeneerModelEnum.BLACK_18.name());
    }

    @Test
    void shouldMultiplyByQuantity() {
      // given
      BoardDto board = BoardDto.builder()
          .sideX(1000)
          .sideY(500)
          .veneerX(1)
          .veneerY(0)
          .veneerColor("red")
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
          .veneerColor("white").boardThickness(18)
          .quantity(1)
          .build();
      BoardDto board2 = BoardDto.builder()
          .sideX(400).sideY(200)
          .veneerX(1).veneerY(0)
          .veneerColor("white").boardThickness(18)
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
          .veneerColor("white").boardThickness(18)
          .quantity(1)
          .build();
      BoardDto board2 = BoardDto.builder()
          .sideX(400).sideY(200)
          .veneerX(1).veneerY(0)
          .veneerColor("black").boardThickness(18)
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
          .model(HingeTypeEnum.BLUM_STANDARD_QUIET.name())
          .quantity(2)
          .build();
      HingeComponent hinge2 = HingeComponent.builder()
          .category(ComponentCategoryEnum.HINGE.name())
          .model(HingeTypeEnum.BLUM_STANDARD_QUIET.name())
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
          .model(HingeTypeEnum.BLUM_STANDARD_QUIET.name())
          .quantity(2)
          .build();
      FeetComponent feet = FeetComponent.builder()
          .category(ComponentCategoryEnum.FEET.name())
          .model(FeetModelEnum.KITCHEN_STANDARD.name())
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
          .model(HingeTypeEnum.BLUM_STANDARD_QUIET.name())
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
          .model(FeetModelEnum.KITCHEN_STANDARD.name())
          .quantity(4)
          .build();
      HingeComponent hinge = HingeComponent.builder()
          .category(ComponentCategoryEnum.HINGE.name())
          .model(HingeTypeEnum.BLUM_STANDARD_QUIET.name())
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
      assertThatThrownBy(() ->
          componentService.sumDuplicates(null, new TreeSet<>()))
          .isInstanceOf(NullPointerException.class)
          .hasMessageContaining("newComponents cannot be null");
    }

    @Test
    void shouldThrowExceptionWhenExistingComponentsIsNull() {
      // when/then
      assertThatThrownBy(() ->
          componentService.sumDuplicates(new ArrayList<>(), null))
          .isInstanceOf(NullPointerException.class)
          .hasMessageContaining("existingComponents cannot be null");
    }

    @Test
    void shouldMergeNewComponentsIntoExisting() {
      // given
      HingeComponent existing = HingeComponent.builder()
          .category(ComponentCategoryEnum.HINGE.name())
          .model(HingeTypeEnum.BLUM_STANDARD_QUIET.name())
          .quantity(2)
          .build();
      HingeComponent newComponent = HingeComponent.builder()
          .category(ComponentCategoryEnum.HINGE.name())
          .model(HingeTypeEnum.BLUM_STANDARD_QUIET.name())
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
      assertThatThrownBy(() ->
          componentService.assignPriceInfoToComponents(new TreeSet<>(), null))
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
          .model(HingeTypeEnum.BLUM_STANDARD_QUIET.name())
          .quantity(4)
          .build();
      Set<ComponentDto> componentSet = new TreeSet<>();
      componentSet.add(hinge);

      PriceEntryDto priceEntry = PriceEntryDto.builder()
          .price(new BigDecimal("15.00"))
          .unit("szt")
          .build();

      when(priceCatalogFacade.findPrice(anyString(), anyString()))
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
          .model(HingeTypeEnum.BLUM_STANDARD_QUIET.name())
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
    void shouldFallbackToModelLookupWhenCategoryLookupFails() {
      // given
      HingeComponent hinge = HingeComponent.builder()
          .category(ComponentCategoryEnum.HINGE.name())
          .model(HingeTypeEnum.BLUM_STANDARD_QUIET.name())
          .quantity(2)
          .build();
      Set<ComponentDto> componentSet = new TreeSet<>();
      componentSet.add(hinge);

      PriceEntryDto priceEntry = PriceEntryDto.builder()
          .price(new BigDecimal("10.00"))
          .unit("szt")
          .build();

      when(priceCatalogFacade.findPrice(anyString(), anyString()))
          .thenReturn(Optional.empty());
      when(priceCatalogFacade.getPriceByVariantKey(anyString()))
          .thenReturn(Optional.of(priceEntry));

      // when
      componentService.assignPriceInfoToComponents(componentSet, priceCatalogFacade);

      // then
      ComponentDto result = componentSet.iterator().next();
      assertThat(result.getPriceEntry()).isEqualTo(priceEntry);
    }

    @Test
    void shouldSetEmptyPriceEntryWhenAllLookupsFail() {
      // given
      HingeComponent hinge = HingeComponent.builder()
          .category(ComponentCategoryEnum.HINGE.name())
          .model(HingeTypeEnum.BLUM_STANDARD_QUIET.name())
          .quantity(2)
          .build();
      Set<ComponentDto> componentSet = new TreeSet<>();
      componentSet.add(hinge);

      when(priceCatalogFacade.findPrice(anyString(), anyString()))
          .thenReturn(Optional.empty());
      when(priceCatalogFacade.getPriceByVariantKey(anyString()))
          .thenReturn(Optional.empty());

      // when
      componentService.assignPriceInfoToComponents(componentSet, priceCatalogFacade);

      // then
      ComponentDto result = componentSet.iterator().next();
      assertThat(result.getPriceEntry()).isNotNull();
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
          .frontMaterial(MaterialTypeEnum.CHIPBOARD)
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

      // when
      Set<ComponentDto> result = componentService.getAllComponents(
          request, boardSet, componentList, priceCatalogFacade);

      // then
      Optional<ComponentDto> hingeOpt = result.stream()
          .filter(c -> ComponentCategoryEnum.HINGE.name().equals(c.getCategory()))
          .findFirst();
      assertThat(hingeOpt).isPresent();
      assertThat(hingeOpt.get().getModel()).isEqualTo(HingeTypeEnum.BLUM_STANDARD_QUIET.name());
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
      assertThat(hangerOpt.get().getModel()).isEqualTo(HangerModelEnum.BLUM_STANDARD.name());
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
  class FeetCalculation {

    @Test
    void shouldAddFeetForStandingCabinet() {
      // given
      CabinetRequest request = CabinetRequest.builder()
          .isHanging(false)
          .isStandingOnFeet(true)
          .frontType(FrontTypeEnum.OPEN)
          .openingType(OpeningModelEnum.NONE)
          .build();
      Set<BoardDto> boardSet = new HashSet<>();
      List<ComponentDto> componentList = new ArrayList<>();

      // when
      Set<ComponentDto> result = componentService.getAllComponents(
          request, boardSet, componentList, priceCatalogFacade);

      // then
      Optional<ComponentDto> feetOpt = result.stream()
          .filter(c -> ComponentCategoryEnum.FEET.name().equals(c.getCategory()))
          .findFirst();
      assertThat(feetOpt).isPresent();
      assertThat(feetOpt.get().getQuantity()).isEqualTo(4);
      assertThat(feetOpt.get().getModel()).isEqualTo(FeetModelEnum.KITCHEN_STANDARD.name());
    }

    @Test
    void shouldNotAddFeetForHangingCabinet() {
      // given
      CabinetRequest request = CabinetRequest.builder()
          .isHanging(true)
          .isStandingOnFeet(true) // ignored because hanging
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
          .filter(c -> ComponentCategoryEnum.FEET.name().equals(c.getCategory()))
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
              .frontMaterial(MaterialTypeEnum.CHIPBOARD)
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
              .frontMaterial(MaterialTypeEnum.CHIPBOARD)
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

      // when
      Set<ComponentDto> result = componentService.getAllComponents(
          request, boardSet, componentList, priceCatalogFacade);

      // then
      assertThat(result.stream()
          .filter(c -> ComponentCategoryEnum.OPENING.name().equals(c.getCategory()))
          .findAny()).isEmpty();
    }
  }
}
