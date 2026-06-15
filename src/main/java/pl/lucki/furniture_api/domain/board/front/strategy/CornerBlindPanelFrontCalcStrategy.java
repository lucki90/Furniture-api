package pl.lucki.furniture_api.domain.board.front.strategy;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BLIND_PANEL;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BLIND_PANEL_HIDDEN;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.FRONT_NAME;

import java.util.ArrayList;
import java.util.List;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CornerBlindCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;

/**
 * Front strategy for Type B (rectangular/blind) corner cabinet.
 *
 * <p>Creates fronts:</p>
 * <ol>
 *   <li><b>Active front (front uchylny)</b> — hinged door opening to reveal inner mechanism (FRONT_NAME).
 *       Width = singleFrontWidth(request) = frontUchylnyWidthMm - 2×gaps - veneer.</li>
 *   <li><b>Blind panel (front ślepy)</b> — fixed, fills remaining width.
 *       <ul>
 *         <li>Gdy {@code blindPanelVisibleWidthMm} NIE jest ustawione → 1 płyta {@link #BLIND_PANEL} z całego materiału frontu</li>
 *         <li>Gdy {@code blindPanelVisibleWidthMm} ustawione (Iteracja 2 [B1]) → 2 płyty:
 *           <ul>
 *             <li>{@link #BLIND_PANEL} (FS1) — materiał frontu, widoczna część (np. 150mm)</li>
 *             <li>{@link #BLIND_PANEL_HIDDEN} (FS2) — materiał korpusu, ukryta część za sąsiednią szafką</li>
 *           </ul>
 *         </li>
 *       </ul>
 *   </li>
 * </ol>
 *
 * <p>Książka Wasiak v.2.3 str. 169 (sekcja 6): podział frontu ślepego pozwala oszczędzać ~75% drogiego materiału frontu
 * (MDF lakier, RAL, fornir) bo widoczne jest tylko ~50mm. Większość panelu chowa się za sąsiednią szafką w narożniku.</p>
 *
 * <p>Used for BLIND_CORNER, MAGIC_CORNER, and LE_MANS mechanisms.</p>
 */
public class CornerBlindPanelFrontCalcStrategy implements FrontCalcInterface {

    @Override
    public List<BoardDto> calcFronts(BoardCalculationContext context) {
        CabinetRequest request = context.cabinetRequest();
        int veneer = request.isVarnishedFront() ? 0 : 2;

        int frontH = context.boardCalculator().frontHeight(request, veneer);
        int activeW = context.boardCalculator().singleFrontWidth(request, veneer);

        List<BoardDto> result = new ArrayList<>();
        // 1. Active front (front uchylny) — hinged door, materiał frontu
        addFrontToList(FRONT_NAME, request, result, frontH, activeW, null);

        // TODO(dno-zewnetrzne): gdy będzie implementowane dokładane dno zewnętrzne ("płyta dolna pod wieloma
        // szafkami", książka Wasiak v.2.3 str. 185–186 "wersja z dokładanym dnem"), trzeba dodać wycięcia CNC:
        //   - we froncie ślepym (BLIND_PANEL poniżej) — wycięcie 40×20 mm (książka str. 186 "Wycięcie we froncie ślepym"),
        //   - w blendzie narożnej (BlindCornerFillerCalculator) — wycięcie 20×20 mm (książka str. 186 "Wycięcie w blendzie").
        // Wycięcia pozwalają wsunąć dokładane dno (DNO Z., S+20 × G−20) pod front i blendę. Świadomie odłożone
        // (decyzja 7 Fazy 3) — dno zewnętrzne to element wielo-szafkowy, nie per-szafka, więc i tak wymaga osobnej iteracji.

        // 2. Blind panel — split lub single
        boolean splitEnabled = isSplitEnabled(request);
        if (splitEnabled && context.boardCalculator() instanceof CornerBlindCabinetCalcFormula formula) {
            // Iteracja 2 [B1] — split FS1 (materiał frontu) + FS2 (materiał korpusu)
            int fs1Width = formula.blindPanelVisibleWidth(request, veneer);
            int fs2Width = formula.blindPanelHiddenWidth(request, veneer);

            // FS1 — materiał frontu (BLIND_PANEL), widoczna część
            if (fs1Width > 0) {
                addFrontToList(BLIND_PANEL, request, result, frontH, fs1Width, null);
            }
            // FS2 — materiał korpusu (BLIND_PANEL_HIDDEN), ukryta część za sąsiednią szafką
            if (fs2Width > 0) {
                result.add(buildHiddenPanel(request, frontH, fs2Width));
            }
        } else {
            // Pre-Iteracja 2 (backward compat) — 1 płyta BLIND_PANEL z materiału frontu
            int blindW = context.boardCalculator().blindPanelWidth(request, veneer);
            addFrontToList(BLIND_PANEL, request, result, frontH, blindW, null);
        }

        context.addAllBoards(result);
        return result;
    }

    private boolean isSplitEnabled(CabinetRequest request) {
        CornerCabinetRequest cornerRequest = request.getCornerRequest();
        if (cornerRequest == null) {
            return false;
        }
        Integer fs1 = cornerRequest.getBlindPanelVisibleWidthMm();
        return fs1 != null && fs1 > 0;
    }

    /**
     * Buduje FS2 (BLIND_PANEL_HIDDEN) z materiału KORPUSU (nie frontu — oszczędność). Brak okleiny (panel jest
     * całkowicie ukryty za sąsiednią szafką).
     */
    private BoardDto buildHiddenPanel(CabinetRequest request, int frontH, int fs2Width) {
        MaterialRequest m = request.getMaterialRequest();
        return BoardDto.builder()
                .quantity(1)
                .sideX(frontH)
                .sideY(fs2Width)
                .veneerX(0)
                .veneerY(0)
                .boardThickness(m.getBoxBoardThickness())
                .color(m.getBoxColor())
                .veneerColor(m.getBoxVeneerColor())
                .material(m.getBoxMaterial())
                .boardName(BLIND_PANEL_HIDDEN.name())
                .build();
    }
}
