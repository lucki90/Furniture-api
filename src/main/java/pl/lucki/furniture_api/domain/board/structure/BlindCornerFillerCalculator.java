package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BLIND_FILLER_INNER;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BLIND_FILLER_OUTER;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerHandleTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;

/**
 * Dodaje 2 blendy narożnikowe do szafki ślepej (Type B: BLIND_CORNER / MAGIC_CORNER / LE_MANS).
 *
 * <p>Książka Wasiak v.2.3 str. 169 (sekcja 6 "Szafka narożna ślepa"):</p>
 * <ul>
 *   <li><b>Blenda wewnętrzna</b> (BLIND_FILLER_INNER) — pomiędzy szafką ślepą a sąsiednią szafką w narożniku.
 *       Wymiar: W (wysokość korpusu) × X (zależne od typu uchwytu). Materiał: korpus (płyta lam. 18mm).
 *       Z zewnątrz praktycznie niewidoczna.</li>
 *   <li><b>Blenda zewnętrzna</b> (BLIND_FILLER_OUTER) — widoczna od frontu, węższa o 2mm od wewnętrznej.
 *       Wymiar: W × (X-2). Materiał: front (MDF lakier / okleinowane).</li>
 * </ul>
 *
 * <p>Szerokość X zależy od typu uchwytu ({@link CornerHandleTypeEnum}):</p>
 * <ul>
 *   <li>SCREWED (przykręcany) → X = 50 mm (referencja z książki str. 169)</li>
 *   <li>MILLED (frezowany) → X = 15 mm</li>
 *   <li>PUSH_TO_OPEN → X = 0 mm (brak blend)</li>
 * </ul>
 *
 * <p>Gdy X = 0 (PUSH_TO_OPEN), żadna blenda nie jest tworzona — brak narzutu, brak wpisów w BOM.</p>
 *
 * <p>Blendy są konieczne dla szafki ślepej narożnej — wypełniają geometryczną szczelinę w wewnętrznym rogu kuchni,
 * gdzie dwie szafki spotykają się pod kątem prostym. Bez nich front szafki ślepej nie miałby gdzie się "domknąć"
 * (kolidowałby z sąsiednią szafką). Patrz: _cabinets_doc/06-base-corner.md [B2].</p>
 */
@Component
public class BlindCornerFillerCalculator implements StructurePartCalculator {

    /**
     * Cofnięcie szerokości blendy zewnętrznej względem wewnętrznej (książka str. 169: "o 2mm mniejsza").
     */
    private static final int OUTER_FILLER_REDUCTION_MM = 2;

    @Override
    public void calculate(BoardCalculationContext context) {
        CabinetTypeCalcFormulaInterface calculator = context.boardCalculator();
        if (!calculator.isCornerBlind()) {
            return;
        }

        CabinetRequest req = context.cabinetRequest();
        CornerCabinetRequest corner = req.getCornerRequest();
        if (corner == null) {
            return;
        }

        // TODO(dno-zewnetrzne): przy implementacji dokładanego dna zewnętrznego (książka Wasiak v.2.3 str. 185–186)
        // BLIND_FILLER_OUTER (blenda narożna widoczna) musi dostać wycięcie CNC 20×20 mm ("Wycięcie w blendzie",
        // str. 186), aby zrobić miejsce na wsuwane dno (DNO Z.). Parą jest wycięcie 40×20 we froncie ślepym
        // (patrz CornerBlindPanelFrontCalcStrategy). Świadomie odłożone (decyzja 7 Fazy 3 — dno to element wielo-szafkowy).

        // Default: SCREWED (najczęstszy, referencyjny z książki). Null = backward-compat dla istniejących projektów.
        CornerHandleTypeEnum handleType = corner.getCornerHandleType() != null
                ? corner.getCornerHandleType()
                : CornerHandleTypeEnum.SCREWED;

        int innerWidth = handleType.getFillerWidthMm();
        if (innerWidth <= 0) {
            // PUSH_TO_OPEN — brak blendy
            return;
        }

        int outerWidth = innerWidth - OUTER_FILLER_REDUCTION_MM;
        if (outerWidth <= 0) {
            // Bardzo wąska blenda — pomijamy zewnętrzną, zostawiamy wewnętrzną
            outerWidth = 0;
        }

        int cabinetHeight = req.getHeight();
        MaterialRequest m = req.getMaterialRequest();

        // BLIND_FILLER_INNER — materiał korpusu, niewidoczna
        context.addBoard(BoardDto.builder()
                .quantity(1)
                .sideX(cabinetHeight)
                .sideY(innerWidth)
                .veneerX(0)
                .veneerY(0)
                .boardThickness(m.getBoxBoardThickness())
                .color(m.getBoxColor())
                .veneerColor(m.getBoxVeneerColor())
                .material(m.getBoxMaterial())
                .boardName(BLIND_FILLER_INNER.name())
                .build());

        // BLIND_FILLER_OUTER — materiał frontu, widoczna od przodu
        if (outerWidth > 0) {
            context.addBoard(BoardDto.builder()
                    .quantity(1)
                    .sideX(cabinetHeight)
                    .sideY(outerWidth)
                    .veneerX(0)
                    .veneerY(1) // widoczna krawędź czołowa
                    .boardThickness(m.getFrontBoardThickness())
                    .color(m.getFrontColor())
                    .veneerColor(m.getFrontVeneerColor())
                    .material(m.getFrontMaterial())
                    .boardName(BLIND_FILLER_OUTER.name())
                    .build());
        }
    }
}
