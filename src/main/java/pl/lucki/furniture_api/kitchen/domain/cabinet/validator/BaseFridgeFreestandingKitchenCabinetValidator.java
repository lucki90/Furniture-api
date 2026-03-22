package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator for BASE_FRIDGE_FREESTANDING (freestanding refrigerator — visualization only).
 *
 * <p>Very wide dimension range — purely visual, no boards calculated.</p>
 *
 * <p>Dimension constraints:</p>
 * <ul>
 *   <li>Width:  200–1600mm</li>
 *   <li>Height: 200–2600mm</li>
 *   <li>Depth:  200–1000mm</li>
 * </ul>
 */
@Service
public class BaseFridgeFreestandingKitchenCabinetValidator implements KitchenCabinetValidator {

    private static final int WIDTH_MIN = 200;
    private static final int WIDTH_MAX = 1600;

    private static final int HEIGHT_MIN = 200;
    private static final int HEIGHT_MAX = 2600;

    private static final int DEPTH_MIN = 200;
    private static final int DEPTH_MAX = 1000;

    @Override
    public void validate(CabinetRequest request, List<String> errors) {
        if (request == null) {
            errors.add("Request must not be null|request=null");
            throw new KitchenServiceValidationException(errors);
        }

        int width = request.getWidth();
        int height = request.getHeight();
        int depth = request.getDepth();

        if (width < WIDTH_MIN || width > WIDTH_MAX) {
            errors.add(String.format(
                    "Szerokość wolnostojącej lodówki musi być między %d a %d mm", WIDTH_MIN, WIDTH_MAX));
        }

        if (height < HEIGHT_MIN || height > HEIGHT_MAX) {
            errors.add(String.format(
                    "Wysokość wolnostojącej lodówki musi być między %d a %d mm", HEIGHT_MIN, HEIGHT_MAX));
        }

        if (depth < DEPTH_MIN || depth > DEPTH_MAX) {
            errors.add(String.format(
                    "Głębokość wolnostojącej lodówki musi być między %d a %d mm", DEPTH_MIN, DEPTH_MAX));
        }

        if (!errors.isEmpty()) {
            throw new KitchenServiceValidationException(errors);
        }
    }
}
