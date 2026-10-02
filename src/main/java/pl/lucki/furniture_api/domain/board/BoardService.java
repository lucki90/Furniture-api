package pl.lucki.furniture_api.domain.board;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcFactory;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.front.strategy.SegmentedFrontCalcStrategy;
import pl.lucki.furniture_api.domain.board.grain.GrainDirections;
import pl.lucki.furniture_api.domain.board.merge.BoardMergeService;
import pl.lucki.furniture_api.domain.board.pricing.BoardPricingService;
import pl.lucki.furniture_api.domain.board.structure.CabinetStructureCalculator;
import pl.lucki.furniture_api.domain.board.structure.SegmentCalculator;
import pl.lucki.furniture_api.domain.board.validation.CabinetRequestValidator;
import pl.lucki.furniture_api.domain.board.veneer.VeneerEdgeResolver;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.cabinet.CabinetCalculationProfileResolver;
import pl.lucki.furniture_api.infrastructure.aspect.LogExecutionTime;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationService;

/**
 * Main service for calculating all boards needed for a cabinet. Delegates to specialized services for structure
 * calculation, pricing, and merging.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@LogExecutionTime
public class BoardService {

    private final CabinetStructureCalculator structureCalculator;
    private final BoardPricingService pricingService;
    private final BoardMergeService mergeService;
    private final CabinetRequestValidator validator;
    private final DrawerCalcFactory drawerCalcFactory;
    private final ComponentCatalogService componentCatalogService;
    private final VeneerEdgeResolver veneerEdgeResolver;
    private final TranslationService translationService;
    private final CabinetCalculationProfileResolver profileResolver;

    /**
     * Calculates all boards needed for a cabinet based on the request.
     *
     * @param cabinetRequest     the cabinet configuration
     * @param componentList      list to populate with required components
     * @param priceCatalogFacade facade for price lookups
     * @return set of calculated boards with prices assigned
     */
    public Set<BoardDto> getAllBoards(CabinetRequest cabinetRequest,
            List<ComponentDto> componentList,
            PriceCatalogFacade priceCatalogFacade) {
        Objects.requireNonNull(cabinetRequest, "cabinetRequest cannot be null");
        Objects.requireNonNull(componentList, "componentList cannot be null");
        Objects.requireNonNull(priceCatalogFacade, "priceCatalogFacade cannot be null");
        validator.validate(cabinetRequest);

        try {
            log.info("Rozpoczynam generowanie płyt dla szafki|summary={}", summarizeRequest(cabinetRequest));
            CabinetTypeCalcFormulaInterface calculator = profileResolver.resolve(cabinetRequest)
                    .createCalculator(cabinetRequest.getDimensionSettings());
            List<BoardDto> boards = new ArrayList<>();

            BoardCalculationContext context = BoardCalculationContext.builder()
                    .cabinetRequest(cabinetRequest)
                    .resultBoardList(boards)
                    .componentList(componentList)
                    .priceCatalogFacade(priceCatalogFacade)
                    .boardCalculator(calculator)
                    .drawerCalcFactory(drawerCalcFactory)
                    .componentCatalogService(componentCatalogService)
                    .build();

            // Calculate structural boards (sides, wreaths, shelves, HDF)
            structureCalculator.calculateStructure(context);
            log.debug("Obliczono {} płyt struktury dla szafki {}.", boards.size(), cabinetRequest.getCabinetType());

            // Calculate front boards (doors, drawers)
            calculateFront(context);
            log.debug("Obliczono łącznie {} płyt (z frontami) dla szafki {}.", boards.size(),
                    cabinetRequest.getCabinetType());

            // Merge duplicates and assign prices
            Set<BoardDto> merged = mergeService.mergeToSet(boards);
            pricingService.assignPrices(merged, priceCatalogFacade);
            enrichLabels(merged, cabinetRequest.getGrainDirections());

            log.info("Wygenerowano {} płyt dla szafki {}.", merged.size(), cabinetRequest.getCabinetType());
            return new TreeSet<>(merged);
        } catch (RuntimeException e) {
            if (e instanceof BoardServiceException) {
                throw e;
            }
            String msg = "Błąd podczas generowania płyt dla szafki: " + cabinetRequest.getCabinetType();
            log.error("{}", msg, e);
            throw new BoardServiceException("ex.board.calculation.error", msg, e);
        }
    }

    private void calculateFront(BoardCalculationContext context) {
        CabinetRequest cabinetRequest = context.cabinetRequest();

        // Use SegmentedFrontCalcStrategy for segmented cabinets
        if (SegmentCalculator.hasSegments(cabinetRequest)) {
            new SegmentedFrontCalcStrategy().calcFronts(context);
        } else if (cabinetRequest.getFrontType() != null) {
            cabinetRequest.getFrontType()
                    .createCalculator()
                    .calcFronts(context);
        }
        // If frontType is null and no segments, no fronts to calculate
    }

    private void enrichLabels(Set<BoardDto> boards, GrainDirections grainDirections) {
        String lang = currentLang();
        GrainDirections effectiveGrain = grainDirections != null ? grainDirections : GrainDirections.DEFAULT;
        boards.forEach(board -> {
            board.setGrainAxis(effectiveGrain.axisFor(board.getBoardName()));
            board.setBoardNameLabel(resolveBoardNameLabel(board.getBoardName(), lang));
            board.setVeneerEdgeLabel(veneerEdgeResolver
                    .resolve(board.getBoardName(), board.getVeneerX(), board.getVeneerY())
                    .toLabel(lang));
        });
    }

    private String resolveBoardNameLabel(String boardName, String lang) {
        if (boardName == null) {
            return null;
        }

        String translationKey = "BOARD_NAME." + boardName;
        String translated = translationService.translate(translationKey, lang);
        if (!translationKey.equals(translated)) {
            return translated;
        }
        return boardName;
    }

    private String currentLang() {
        Locale locale = LocaleContextHolder.getLocale();
        if (locale == null || locale.getLanguage() == null || locale.getLanguage().isBlank()) {
            return "PL";
        }
        return locale.getLanguage().toUpperCase(Locale.ROOT);
    }

    private String summarizeRequest(CabinetRequest cabinetRequest) {
        int segmentCount = cabinetRequest.getSegments() == null ? 0 : cabinetRequest.getSegments().size();
        return "type=" + cabinetRequest.getCabinetType()
                + ", kitchenType=" + cabinetRequest.getKitchenCabinetType()
                + ", width=" + cabinetRequest.getWidth()
                + ", height=" + cabinetRequest.getHeight()
                + ", depth=" + cabinetRequest.getDepth()
                + ", shelves=" + cabinetRequest.getShelfQuantity()
                + ", segments=" + segmentCount
                + ", frontType=" + cabinetRequest.getFrontType();
    }
}
