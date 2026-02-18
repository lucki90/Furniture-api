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
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.domain.component.feet.FeetComponent;
import pl.lucki.furniture_api.domain.component.gasLift.GasLiftCalculator;
import pl.lucki.furniture_api.domain.component.hanger.HangerComponent;
import pl.lucki.furniture_api.domain.component.hinge.HingeCalculator;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.opening.OpeningComponent;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.component.corner.CornerMechanismComponent;
import pl.lucki.furniture_api.domain.component.veneer.VeneerComponent;
import pl.lucki.furniture_api.domain.pricing.key.ComponentPriceKey;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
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
  private static final int FEET_QTY = 4;
  private static final String DASH = "_";
  private static final int LENGTH_SCALE = 2; // 2 miejsca po przecinku dla metrów
  private static final RoundingMode ROUND_HALF_UP = RoundingMode.HALF_UP;
  private static final RoundingMode ROUND_UP = RoundingMode.CEILING;

  // Component model codes - match component_variant.model_code in database
  private static final String HINGE_MODEL_BLUM_STANDARD_QUIET = "BLUM_STANDARD_QUIET";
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

  public Set<ComponentDto> getAllComponents(CabinetRequest cabinetRequest, Set<BoardDto> boardSet,
      List<ComponentDto> componentList, PriceCatalogFacade priceCatalogFacade) {
    Objects.requireNonNull(cabinetRequest, "cabinetRequest cannot be null");
    Objects.requireNonNull(boardSet, "boardSet cannot be null");
    Objects.requireNonNull(componentList, "componentList cannot be null");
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
          .forEach(boardDto -> componentList.add(gasLiftCalculator.calcGTV(boardDto.getSideY(), boardDto.getSideX())));
    }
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

  private void calculateFeet(CabinetRequest cabinetRequest, List<ComponentDto> componentList) {
    if (cabinetRequest.isHanging() || !cabinetRequest.isStandingOnFeet()) {
      return;
    }
    componentList.add(FeetComponent.builder()
        .category(ComponentCategoryEnum.FEET.name())
        .model(FEET_MODEL_KITCHEN_STANDARD)
        .translationKey(getTranslationKey(ComponentCategoryEnum.FEET.name(), FEET_MODEL_KITCHEN_STANDARD))
        .quantity(FEET_QTY)
        .build());
  }

  /**
   * Calculates corner cabinet mechanism component (Magic Corner, carousel, Le Mans, etc.).
   * Only applicable when cornerRequest is present and mechanism is not FIXED_SHELVES or NONE.
   */
  private void calculateCornerMechanism(CabinetRequest cabinetRequest, List<ComponentDto> componentList) {
    CornerCabinetRequest cornerRequest = cabinetRequest.getCornerRequest();
    if (cornerRequest == null) {
      return;
    }

    CornerMechanismTypeEnum mechanism = cornerRequest.getMechanism();
    if (mechanism == null || mechanism == CornerMechanismTypeEnum.FIXED_SHELVES
        || mechanism == CornerMechanismTypeEnum.NONE) {
      // No special mechanism to add - shelves are calculated as regular boards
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

    int frontsQty = boardSet.stream()
        .filter(b -> Set.of(BoardNameEnum.FRONT_NAME.name(), BoardNameEnum.FRONT_DRAWER_NAME.name())
            .contains(b.getBoardName()))
        .mapToInt(BoardDto::getQuantity)
        .sum();

    switch (cabinetRequest.getOpeningType()) {
      case HANDLE -> componentList.add(OpeningComponent.builder()
          .category(ComponentCategoryEnum.OPENING.name())
          .model(OpeningModelEnum.HANDLE.name())
          .translationKey(getTranslationKey(ComponentCategoryEnum.OPENING.name(), OpeningModelEnum.HANDLE.name()))
          .quantity(frontsQty)
          .build());
      case CLICK -> componentList.add(OpeningComponent.builder()
          .category(ComponentCategoryEnum.OPENING.name())
          .model(OpeningModelEnum.CLICK.name())
          .translationKey(getTranslationKey(ComponentCategoryEnum.OPENING.name(), OpeningModelEnum.CLICK.name()))
          .quantity(frontsQty)
          .build());
      case MILLED -> boardSet.stream()
          .filter(b -> b.getBoardName().equals(BoardNameEnum.FRONT_NAME.name()))
          .forEach(boardDto -> {
            BigDecimal meters = getFrontMillingLengthMeters(cabinetRequest, boardDto);
            componentList.add(OpeningComponent.builder()
                .category(ComponentCategoryEnum.OPENING.name())
                .model(OpeningModelEnum.MILLED.name())
                .translationKey(getTranslationKey(ComponentCategoryEnum.OPENING.name(), OpeningModelEnum.MILLED.name()))
                // DTO ma double — ustawiamy precyzyjnie wyliczoną długość
                .quantity(meters.doubleValue())
                .build());
          });
      default -> { /* nothing */ }
    }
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
    //TODO ten warunek chyba jest zbedny, bo jesli nie ma frontow pod zawiasy, to ponizsza lista sie nie wykona
//    if (!HINGE_SUPPORTED.contains(cabinetRequest.getFrontType())) {
//      return;
//    }

    boardSet.stream()
        .filter(board -> board.getBoardName().equals(BoardNameEnum.FRONT_NAME.name()))
        .forEach(boardDto -> {
          boolean upwards = UPWARDS.equals(cabinetRequest.getFrontType());
          componentList.add(HingeComponent.builder()
              .category(ComponentCategoryEnum.HINGE.name())
              .model(HINGE_MODEL_BLUM_STANDARD_QUIET)
              .translationKey(getTranslationKey(ComponentCategoryEnum.HINGE.name(), HINGE_MODEL_BLUM_STANDARD_QUIET))
              .quantity(boardDto.getQuantity() * hingeCalculator.hingeQuantityCalc(
                  upwards ? boardDto.getSideY() : boardDto.getSideX(),
                  upwards ? boardDto.getSideX() : boardDto.getSideY(),
                  cabinetRequest.getMaterialRequest().getFrontBoardThickness(),
                  cabinetRequest.getMaterialRequest().getFrontMaterial()))
              .build());
        });
  }

  /**
   * Assigns price information to components using the price catalog. Uses ComponentPriceKey for type-safe lookups via
   * component_variant table.
   */
  public void assignPriceInfoToComponents(Set<ComponentDto> componentSet, PriceCatalogFacade priceCatalogFacade) {
    Objects.requireNonNull(componentSet, "componentSet cannot be null");
    Objects.requireNonNull(priceCatalogFacade, "priceCatalogFacade cannot be null");
    if (componentSet.isEmpty()) {
      log.debug("No components to price.");
      return;
    }

    // Cache for price lookups by ComponentPriceKey
    Map<ComponentPriceKey, PriceEntryDto> cache = new HashMap<>(Math.max(16, componentSet.size()));

    for (ComponentDto c : componentSet) {
      try {
        if (c.getCategory() == null || c.getModel() == null) {
          log.warn("Pomijam pricing komponentu z brakującą kategorią/model: {}", c);
          c.setPriceEntry(PriceEntryDto.empty());
          continue;
        }

        // Try to create ComponentPriceKey and lookup price
        ComponentPriceKey priceKey = ComponentPriceKey.from(c);
        PriceEntryDto priceEntry = cache.computeIfAbsent(
            priceKey, k -> priceCatalogFacade.getPrice(k).orElse(null)
        );

        // If not found, try with category alias (e.g., sheet_waste -> chipboard)
        if (priceEntry == null) {
          String alias = CATEGORY_ALIASES.getOrDefault(c.getCategory(), c.getCategory());
          if (!alias.equals(c.getCategory())) {
            try {
              ComponentPriceKey aliasKey = ComponentPriceKey.fromStrings(alias.toUpperCase(), c.getModel());
              priceEntry = cache.computeIfAbsent(aliasKey,
                  k -> priceCatalogFacade.getPrice(k).orElse(null));
            } catch (IllegalArgumentException ignored) {
              // Alias is not a valid ComponentCategoryEnum - skip
            }
          }
        }

        // Always set priceEntry (never null for frontend compatibility)
        c.setPriceEntry(priceEntry != null ? priceEntry : PriceEntryDto.empty());
        if (priceEntry != null && priceEntry.hasPrice()) {
          c.setTotalPrice(priceEntry.getPrice()
              .multiply(BigDecimal.valueOf(c.getQuantity()))
              .setScale(2, ROUND_HALF_UP));
        }
      } catch (Exception ex) {
        log.warn("Błąd przypisywania ceny do komponentu '{}-{}': {}", c.getCategory(), c.getModel(), ex.getMessage());
        // Ensure priceEntry is never null for frontend compatibility
        if (c.getPriceEntry() == null) {
          c.setPriceEntry(PriceEntryDto.empty());
        }
      }
    }
    log.debug("Assigned prices to components.");
  }

  public Set<ComponentDto> sumDuplicatesAndCastToSet(List<ComponentDto> componentList) {
    Objects.requireNonNull(componentList, "componentList cannot be null");
    return mergeDuplicates(componentList);
  }

  public Set<ComponentDto> sumDuplicates(Collection<ComponentDto> newComponents, Set<ComponentDto> existingComponents) {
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
    Objects.requireNonNull(componentList, "componentList cannot be null");

    // Sumowanie długości okleiny w mm per klucz: veneerColor + "\_" + thickness (uwzględnia quantity)
    Map<String, Long> mmByKey = new HashMap<>();
    for (BoardDto b : boardSet) {
      long perBoardMm = (long) b.getVeneerX() * b.getSideX() + (long) b.getVeneerY() * b.getSideY();
      long totalMm = perBoardMm * b.getQuantity();
      if (totalMm <= 0) {
        continue;
      }
      String key = b.getVeneerColor() + DASH + b.getBoardThickness();
      mmByKey.merge(key, totalMm, Long::sum);
    }

    for (Map.Entry<String, Long> e : mmByKey.entrySet()) {
      long lengthMm = e.getValue();
      if (lengthMm > 0) {
        BigDecimal meters = millimetersToMeters(lengthMm);
        // Model code format: COLOR_THICKNESS (e.g., WHITE_18, BLACK_16)
        // Matches component_variant.model_code in database
        String modelCode = e.getKey().toUpperCase();
        componentList.add(VeneerComponent.builder()
            .category(ComponentCategoryEnum.VENEER.name())
            .model(modelCode)
            .translationKey(getTranslationKey(ComponentCategoryEnum.VENEER.name(), modelCode))
            .quantity(meters.doubleValue())
            .build());
      }
    }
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
