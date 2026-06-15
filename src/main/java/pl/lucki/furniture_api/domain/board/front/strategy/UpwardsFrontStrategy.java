package pl.lucki.furniture_api.domain.board.front.strategy;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.FRONT_NAME;

import java.util.ArrayList;
import java.util.List;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Strategia kalkulacji frontu otwieranego do góry (klapa / front składany).
 *
 * <p>Front składany Aventos HF top ({@link LiftMechanismTypeEnum#isFoldingFront()}) zawsze powstaje jako DWA
 * skrzydła (dwie osobne płyty {@code FRONT_NAME}, jedno nad drugim):</p>
 * <ul>
 *   <li>asymetrycznie ({@code hfUpperFrontHeightMm != null}, doc §10.4) — górny front ma nominalną wysokość
 *       {@code hfUpperFrontHeightMm} (płyta = nominal − okleina), dolny dostaje resztę łącznej wysokości frontu
 *       pomniejszoną o szczelinę między frontami ({@code horizontallySpaceBetweenTwoFronts}); warunek
 *       „większy front u góry" pilnuje walidator szafki i {@code AventosLiftCalculator},</li>
 *   <li>symetrycznie ({@code hfUpperFrontHeightMm == null}) — łączną wysokość płyt dzielimy po połowie
 *       (większe skrzydło u góry przy nieparzystej różnicy).</li>
 * </ul>
 *
 * <p>Pozostałe mechanizmy (GAS_GTV, HK top, HK-S) to pojedyncza klapa: jedna płyta frontu o wymiarach
 * {@code frontHeight × singleFrontWidth} — zachowanie identyczne jak dla szafki jednodrzwiowej.</p>
 */
public class UpwardsFrontStrategy implements FrontCalcInterface {

    @Override
    public List<BoardDto> calcFronts(BoardCalculationContext context) {
        CabinetRequest req = context.cabinetRequest();
        CabinetTypeCalcFormulaInterface formula = context.boardCalculator();

        int veneerQ = req.isVarnishedFront() ? 0 : 2;
        int frontW = formula.singleFrontWidth(req, veneerQ);
        int totalBoardH = formula.frontHeight(req, veneerQ);

        List<BoardDto> fronts = new ArrayList<>();
        Integer upperNominal = req.getHfUpperFrontHeightMm();
        if (upperNominal != null) {
            // Front składany asymetryczny (HF top) — górne skrzydło o zadanej wysokości.
            addAsymmetricFronts(req, formula, fronts, totalBoardH, frontW, veneerQ, upperNominal);
        } else if (isFoldingFront(req)) {
            // Front składany symetryczny (HF top bez podanej wysokości górnego frontu) — podział 50/50.
            addSymmetricFoldingFronts(req, formula, fronts, totalBoardH, frontW);
        } else {
            // Pojedyncza klapa na całą wysokość (GAS_GTV, HK top, HK-S).
            addFrontToList(FRONT_NAME, req, fronts, totalBoardH, frontW, null);
        }

        context.addAllBoards(fronts);
        return fronts;
    }

    /**
     * Czy mechanizm podnośnika produkuje front składany z dwóch skrzydeł (Aventos HF top).
     */
    private boolean isFoldingFront(CabinetRequest req) {
        return req.getLiftMechanismType() != null && req.getLiftMechanismType().isFoldingFront();
    }

    private void addSymmetricFoldingFronts(
            CabinetRequest req,
            CabinetTypeCalcFormulaInterface formula,
            List<BoardDto> fronts,
            int totalBoardH,
            int frontW) {

        int gap = formula.horizontallySpaceBetweenTwoFronts();
        // Łączna wysokość płyt obu skrzydeł = totalBoardH − szczelina; dzielimy po połowie.
        int combinedBoardH = totalBoardH - gap;
        // Przy nieparzystej różnicy większe skrzydło ląduje u góry (doc §10.4: większy front u góry).
        int upperBoardH = (combinedBoardH + 1) / 2;
        int lowerBoardH = combinedBoardH - upperBoardH;

        if (lowerBoardH <= 0) {
            throw new BoardServiceException(
                    "ex.validation.failed",
                    "Wysokość płyty frontu składanego HF nie jest dodatnia po podziale 50/50 (łącznie "
                            + combinedBoardH + "mm, szczelina " + gap + "mm).");
        }

        // Górne skrzydło (większe lub równe)
        addFrontToList(FRONT_NAME, req, fronts, upperBoardH, frontW, null);
        // Dolne skrzydło
        addFrontToList(FRONT_NAME, req, fronts, lowerBoardH, frontW, null);
    }

    private void addAsymmetricFronts(
            CabinetRequest req,
            CabinetTypeCalcFormulaInterface formula,
            List<BoardDto> fronts,
            int totalBoardH,
            int frontW,
            int veneerQ,
            int upperNominal) {

        int gap = formula.horizontallySpaceBetweenTwoFronts();
        // Wysokość nominalna to płyta + okleina; płyta górnego frontu = nominal − okleina.
        int upperBoardH = upperNominal - veneerQ;
        // Łączna wysokość płyt obu frontów = totalBoardH − szczelina; dolna płyta dostaje resztę.
        // (totalBoardH jest już pomniejszone o okleinę całości, więc okleina dolnej płyty jest w różnicy.)
        int lowerBoardH = totalBoardH - gap - upperNominal;

        if (upperBoardH <= 0) {
            throw new BoardServiceException(
                    "ex.validation.failed",
                    "Wysokość płyty górnego frontu asymetrycznego HF nie jest dodatnia (" + upperBoardH
                            + "mm) dla hfUpperFrontHeightMm=" + upperNominal + "mm.");
        }
        if (lowerBoardH <= 0) {
            throw new BoardServiceException(
                    "ex.validation.failed",
                    "Wysokość płyty dolnego frontu asymetrycznego HF nie jest dodatnia (" + lowerBoardH
                            + "mm). Górny front (" + upperNominal
                            + "mm) jest zbyt wysoki względem łącznej wysokości frontu (" + totalBoardH + "mm).");
        }

        // Górny front (większe skrzydło — doc §10.4: większy front powinien być u góry)
        addFrontToList(FRONT_NAME, req, fronts, upperBoardH, frontW, null);
        // Dolny front (mniejsze skrzydło)
        addFrontToList(FRONT_NAME, req, fronts, lowerBoardH, frontW, null);
    }
}
