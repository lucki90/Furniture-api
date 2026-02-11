package pl.lucki.furniture_api.kitchen.domain.project;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetSummary;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallSummary;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

/**
 * Serwis do kalkulacji całego projektu kuchni.
 * Orchestruje walidację placementu, kalkulację poszczególnych szafek
 * i agregację wyników.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KitchenProjectService {

  private final PlacementValidator placementValidator;
  private final KitchenService kitchenService;

  /**
   * Kalkuluje cały projekt kuchni.
   *
   * @param request żądanie z wymiarami ściany i listą szafek
   * @return odpowiedź z layoutem i kosztami
   */
  public KitchenProjectResponse calculateProject(KitchenProjectRequest request) {
    log.info("Starting kitchen project calculation for {} cabinets on wall {}x{}mm",
        request.getCabinets().size(),
        request.getWall().getLength(),
        request.getWall().getHeight());

    // 1. Walidacja placementu - rzuci wyjątek jeśli szafki się nie mieszczą
    placementValidator.validate(request.getWall(), request.getCabinets());

    // 2. Kalkulacja każdej szafki
    List<CabinetSummary> cabinetSummaries = new ArrayList<>();
    for (ProjectCabinetRequest cabinetRequest : request.getCabinets()) {
      CabinetSummary summary = calculateSingleCabinet(cabinetRequest);
      cabinetSummaries.add(summary);
    }

    // 3. Agregacja wyników
    return buildProjectResponse(request.getWall(), cabinetSummaries);
  }

  /**
   * Kalkuluje pojedynczą szafkę i tworzy jej podsumowanie.
   * Public version for use by other services.
   */
  public CabinetSummary calculateSingleCabinetPublic(ProjectCabinetRequest cabinetRequest) {
    return calculateSingleCabinet(cabinetRequest);
  }

  /**
   * Kalkuluje pojedynczą szafkę i tworzy jej podsumowanie.
   */
  private CabinetSummary calculateSingleCabinet(ProjectCabinetRequest cabinetRequest) {
    log.debug("Calculating cabinet '{}' of type {}",
        cabinetRequest.getCabinetId(),
        cabinetRequest.getKitchenCabinetType());

    // Konwertuj na CabinetRequest używany przez istniejący serwis
    CabinetRequest request = mapToCabinetRequest(cabinetRequest);

    // Wykonaj kalkulację przez istniejący serwis
    CabinetResponse response = kitchenService.calculate(request);

    // Zmapuj wynik na CabinetSummary
    return CabinetSummary.builder()
        .cabinetId(cabinetRequest.getCabinetId())
        .kitchenCabinetType(cabinetRequest.getKitchenCabinetType().name())
        .positionX(cabinetRequest.getPositionX())
        .positionY(cabinetRequest.getPositionY())
        .width(cabinetRequest.getWidth())
        .height(cabinetRequest.getHeight())
        .depth(cabinetRequest.getDepth())
        .boards(response.getBoards())
        .components(response.getComponents())
        .jobs(response.getJobs())
        .boardCost(response.getBoardTotalCost())
        .componentCost(response.getComponentTotalCost())
        .jobCost(response.getJobTotalCost())
        .totalCost(response.getSummaryCosts())
        .build();
  }

  /**
   * Mapuje ProjectCabinetRequest na CabinetRequest.
   */
  private CabinetRequest mapToCabinetRequest(ProjectCabinetRequest pcr) {
    return CabinetRequest.builder()
        .kitchenCabinetType(pcr.getKitchenCabinetType())
        .openingType(pcr.getOpeningType())
        .height(pcr.getHeight())
        .width(pcr.getWidth())
        .depth(pcr.getDepth())
        .shelfQuantity(pcr.getShelfQuantity())
        .varnishedFront(pcr.isVarnishedFront())
        .materialRequest(pcr.getMaterialRequest())
        .build();
  }

  /**
   * Buduje odpowiedź projektu z agregacją kosztów.
   */
  private KitchenProjectResponse buildProjectResponse(
      KitchenWallRequest wall,
      List<CabinetSummary> cabinets) {

    // Oblicz zużycie szerokości dla szafek dolnych (Y = 0) i górnych (Y > 0)
    int usedWidthBottom = 0;
    int usedWidthTop = 0;

    for (CabinetSummary cabinet : cabinets) {
      if (isBottomCabinet(cabinet)) {
        usedWidthBottom += cabinet.getWidth();
      } else {
        usedWidthTop += cabinet.getWidth();
      }
    }

    // Agregacja kosztów
    BigDecimal totalBoardCost = BigDecimal.ZERO;
    BigDecimal totalComponentCost = BigDecimal.ZERO;
    BigDecimal totalJobCost = BigDecimal.ZERO;
    BigDecimal totalProjectCost = BigDecimal.ZERO;

    for (CabinetSummary cabinet : cabinets) {
      totalBoardCost = totalBoardCost.add(nullSafe(cabinet.getBoardCost()));
      totalComponentCost = totalComponentCost.add(nullSafe(cabinet.getComponentCost()));
      totalJobCost = totalJobCost.add(nullSafe(cabinet.getJobCost()));
      totalProjectCost = totalProjectCost.add(nullSafe(cabinet.getTotalCost()));
    }

    // Sprawdź czy wszystko się mieści
    boolean fits = usedWidthBottom <= wall.getLength() && usedWidthTop <= wall.getLength();

    log.info("Kitchen project calculated: {} cabinets, total cost: {}, fits: {}",
        cabinets.size(), totalProjectCost, fits);

    return KitchenProjectResponse.builder()
        .wall(WallSummary.builder()
            .length(wall.getLength())
            .height(wall.getHeight())
            .build())
        .cabinets(cabinets)
        .usedWidthBottom(usedWidthBottom)
        .remainingWidthBottom(wall.getLength() - usedWidthBottom)
        .usedWidthTop(usedWidthTop)
        .remainingWidthTop(wall.getLength() - usedWidthTop)
        .fits(fits)
        .totalBoardCost(totalBoardCost)
        .totalComponentCost(totalComponentCost)
        .totalJobCost(totalJobCost)
        .totalProjectCost(totalProjectCost)
        .build();
  }

  /**
   * Szafka dolna ma pozycję Y = 0 (stoi na podłodze).
   */
  private boolean isBottomCabinet(CabinetSummary cabinet) {
    // Przyjmujemy że szafki z Y < 500mm są dolne (stojące)
    // Szafki górne mają Y >= 500mm (np. 1400mm od podłogi)
    return cabinet.getPositionY() < 500;
  }

  private BigDecimal nullSafe(BigDecimal value) {
    return value != null ? value : BigDecimal.ZERO;
  }
}
