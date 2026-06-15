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

        // HDF panel for wall A (all cabinets with backs)
        context.addBoard(BoardDto.builder()
                .quantity(1)
                .sideX(hdfHeight)
                .sideY(calculator.backWidthHDF(cabinetRequest))
                .boardThickness(calculator.hdfThickness())
                .color(DEFAULT_HDF_COLOR)
                .material(MaterialCode.BOARD_HDF)
                .boardName(HDF_NAME.name())
                .build());

        // L-shaped corner cabinets (Type A): panel tylny ramienia B z płyty laminowanej 18mm
        // (książka str. 173 — usztywnienie konstrukcji L)
        if (calculator.isCornerLShaped()) {
            addCornerWallBLaminatedPanel(context, calculator);
        }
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
