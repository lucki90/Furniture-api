package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.CORNER_BACK_PANEL_B;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.HDF_NAME;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.material.MaterialCode;

/**
 * Calculator for cabinet HDF back panel(s).
 *
 * <p>Standard cabinets: creates one HDF panel (back wall A).</p>
 * <p>Szafka segmentowa z wnęką AGD (piekarnik, mikrofala w słupku): osobne plecy dla każdej ciągłej grupy segmentów
 * bez wnęki ({@link SegmentLayout#backPanelSpans()}), z tym samym marginesem co plecy na całą wysokość; za wnęką
 * brak pleców — jak w szafce dolnej z piekarnikiem.</p>
 * <p>L-shaped corner cabinets (isCornerLShaped=true): creates one HDF panel for wall A
 * AND one laminated 18mm panel for wall B.</p>
 *
 * <p>Ramię B w szafce narożnej L-shape (Type A) — książka Wasiak v.2.3 str. 173 (sekcja 7):
 * panel tylny ramienia B jest z <b>płyty laminowanej 18mm</b> (nie HDF 3mm). Powody:</p>
 * <ul>
 *   <li>Usztywnienie konstrukcji L-kształtu</li>
 *   <li>Możliwość przykręcenia elementów wewnątrz (HDF 3mm jest za cienki)</li>
 *   <li>Często ramię B pełni rolę stelaża dla zawiasów lub belki nośnej blatu</li>
 * </ul>
 * <p>Wymiar: pełna wysokość korpusu × szerokość B (bez odejmowania 4mm tak jak w HDF — panel
 * laminowany nie wchodzi w "ramkę" jak HDF, jest po prostu przykręcany z tyłu).</p>
 */
@Component
public class BackPanelCalculator implements StructurePartCalculator {

    private static final String DEFAULT_HDF_COLOR = "WHITE";

    @Override
    public void calculate(BoardCalculationContext context) {
        CabinetRequest cabinetRequest = context.cabinetRequest();

        if (!cabinetRequest.isNeedBacks()) {
            return;
        }

        CabinetTypeCalcFormulaInterface calculator = context.boardCalculator();

        int hdfHeight = calculator.backHeightHDF(cabinetRequest);
        if (hdfHeight <= 0) {
            // Formula returns 0 → no back panel (e.g. gas cooktop requires ventilation opening)
            return;
        }

        if (hasBacklessSegments(cabinetRequest)) {
            addSegmentBackPanels(context, calculator, hdfHeight);
        } else {
            // HDF panel for wall A (all cabinets with backs)
            addHdfPanel(context, calculator, hdfHeight);
        }

        // L-shaped corner cabinets (Type A): panel tylny ramienia B z płyty laminowanej 18mm
        // (książka str. 173 — usztywnienie konstrukcji L)
        if (calculator.isCornerLShaped()) {
            addCornerWallBLaminatedPanel(context, calculator);
        }
    }

    private static boolean hasBacklessSegments(CabinetRequest cabinetRequest) {
        return SegmentCalculator.hasSegments(cabinetRequest) && cabinetRequest.getSegments().stream()
                .anyMatch(segment -> SegmentLayout.BACKLESS_SEGMENTS.contains(segment.getSegmentType()));
    }

    /**
     * Plecy grup segmentów bez wnęki AGD; margines jak w plecach na całą wysokość ({@code H − backHeightHDF}).
     */
    private static void addSegmentBackPanels(BoardCalculationContext context,
            CabinetTypeCalcFormulaInterface calculator, int fullHeightHdf) {
        CabinetRequest request = context.cabinetRequest();
        int border = request.getHeight() - fullHeightHdf;
        SegmentLayout layout = SegmentLayout.of(request.getSegments(),
                request.getMaterialRequest().getBoxBoardThickness());
        for (SegmentLayout.BackPanelSpan span : layout.backPanelSpans()) {
            addHdfPanel(context, calculator, span.heightMm() - border);
        }
    }

    private static void addHdfPanel(BoardCalculationContext context, CabinetTypeCalcFormulaInterface calculator,
            int height) {
        context.addBoard(BoardDto.builder()
                .quantity(1)
                .sideX(height)
                .sideY(calculator.backWidthHDF(context.cabinetRequest()))
                .boardThickness(calculator.hdfThickness())
                .color(DEFAULT_HDF_COLOR)
                .material(MaterialCode.BOARD_HDF)
                .boardName(HDF_NAME.name())
                .build());
    }

    /**
     * Dodaje panel tylny ramienia B z płyty laminowanej 18mm (Type A L-shape). Wymiar: cabinetHeight ×
     * backWidthHDFWallB (książka str. 173 wzór "PLECY W × B").
     */
    private void addCornerWallBLaminatedPanel(BoardCalculationContext context,
            CabinetTypeCalcFormulaInterface calculator) {
        CabinetRequest req = context.cabinetRequest();
        int wallBWidth = calculator.backWidthHDFWallB(req);
        if (wallBWidth <= 0) {
            return;
        }
        MaterialRequest m = req.getMaterialRequest();

        context.addBoard(BoardDto.builder()
                .quantity(1)
                .sideX(req.getHeight())             // W (pełna wysokość korpusu)
                .sideY(wallBWidth)                  // B (z formuły backWidthHDFWallB)
                .boardThickness(m.getBoxBoardThickness())  // 18mm — płyta lam. korpusu
                .color(m.getBoxColor())
                .veneerColor(m.getBoxVeneerColor())
                .material(m.getBoxMaterial())
                .boardName(CORNER_BACK_PANEL_B.name())
                .veneerX(0)
                .veneerY(0)
                .build());
    }
}
