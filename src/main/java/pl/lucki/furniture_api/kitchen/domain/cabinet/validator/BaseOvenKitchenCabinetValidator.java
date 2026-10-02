package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.calculationFormula.OvenCabinetCalcFormula;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseOvenKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator for BASE_OVEN (built-in oven base cabinet).
 *
 * <p>Dimension constraints:</p>
 * <ul>
 *   <li>Width: 500–900mm</li>
 *   <li>Height: 600–950mm (total external height; must fit oven slot + lower section + 2×wreaths)</li>
 *   <li>Depth: 550–650mm (default 560mm; oven body ≈ 540mm + front panel)</li>
 *   <li>Oven apron: 30–150mm (when enabled)</li>
 *   <li>Lower section must be ≥ 50mm (otherwise cabinet is too short for that oven type)</li>
 * </ul>
 */
@Service
public class BaseOvenKitchenCabinetValidator implements KitchenCabinetValidator {

    // Realne wymiary piekarników wbudowanych (Bosch / Siemens / Miele / Whirlpool itd.):
    // standardowy ~600mm (popularne 595–610), szerszy ~700mm. Zakres 590–710 pozwala na obie klasy.
    private static final int WIDTH_MIN = 590;
    private static final int WIDTH_MAX = 710;

    private static final int HEIGHT_MIN = 600;
    private static final int HEIGHT_MAX = 950;

    private static final int DEPTH_MIN = 550;
    private static final int DEPTH_MAX = 650;

    private static final int APRON_MIN = 30;
    private static final int APRON_MAX = 150;

    private static final int LOWER_SECTION_MIN = 50;

    @Override
    public void validate(CabinetRequest request, List<String> errors) {
        int width = request.getWidth();
        int height = request.getHeight();
        int depth = request.getDepth();

        if (width < WIDTH_MIN || width > WIDTH_MAX) {
            errors.add(String.format("Szerokość szafki na piekarnik musi być między %d a %d mm", WIDTH_MIN, WIDTH_MAX));
        }

        if (height < HEIGHT_MIN || height > HEIGHT_MAX) {
            errors.add(
                    String.format("Wysokość szafki na piekarnik musi być między %d a %d mm", HEIGHT_MIN, HEIGHT_MAX));
        }

        if (depth < DEPTH_MIN || depth > DEPTH_MAX) {
            errors.add(String.format("Głębokość szafki na piekarnik musi być między %d a %d mm", DEPTH_MIN, DEPTH_MAX));
        }

        if (request.isOvenApronEnabled()) {
            int apron = request.getOvenApronHeightMm();
            if (apron < APRON_MIN || apron > APRON_MAX) {
                errors.add(
                        String.format("Wysokość blendy piekarnika musi być między %d a %d mm", APRON_MIN, APRON_MAX));
            }
        }

        // Verify lower section is tall enough
        // Validate the corpus thickness that the preparer will actually use.
        int boardThickness = BaseOvenKitchenCabinetPreparer.BOX_BOARD_THICKNESS_MM;
        int ovenSlot = OvenCabinetCalcFormula.ovenSlotHeight(request);
        int apronH = request.isOvenApronEnabled() ? request.getOvenApronHeightMm() : 0;
        int lowerSection = height - (2 * boardThickness) - boardThickness - ovenSlot - apronH;
        if (errors.isEmpty() && lowerSection < LOWER_SECTION_MIN) {
            errors.add(String.format(
                    "Szafka za niska dla wybranego typu piekarnika. Sekcja dolna: %dmm (minimum %dmm). "
                            + "Zwiększ wysokość lub wybierz kompaktowy typ piekarnika.",
                    lowerSection, LOWER_SECTION_MIN));
        }
        VarnishedFrontMaterialValidator.validate(request, errors);

        if (!errors.isEmpty()) {
            throw new KitchenServiceValidationException(errors);
        }
    }
}
