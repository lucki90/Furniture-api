package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/**
 * Validator for BASE_OVEN_FREESTANDING (freestanding oven + cooktop, visualization only).
 *
 * <p>Dimension constraints (very wide range — purely visual, no boards calculated):</p>
 * <ul>
 *   <li>Width: 200–1200mm — dowolna szerokość (brak kroku, tylko wizualizacja)</li>
 *   <li>Height: 300–2000mm — szeroka rozpiętość, bo tylko wizualizacja bez kalkulacji płyt</li>
 *   <li>Depth: 200–1000mm — dowolna głębokość</li>
 * </ul>
 */
@Service
public class BaseOvenFreestandingKitchenCabinetValidator implements KitchenCabinetValidator {

    private static final int WIDTH_MIN = 200;
    private static final int WIDTH_MAX = 1200;
    private static final int HEIGHT_MIN = 300;
    private static final int HEIGHT_MAX = 2000;
    private static final int DEPTH_MIN = 200;
    private static final int DEPTH_MAX = 1000;

    @Override
    public void validate(CabinetRequest request, List<String> errors) {
        int width = request.getWidth();
        int height = request.getHeight();
        int depth = request.getDepth();

        if (width < WIDTH_MIN || width > WIDTH_MAX) {
            errors.add(String.format("Szerokość wolnostojącego piekarnika musi być między %d a %d mm", WIDTH_MIN, WIDTH_MAX));
        }

        if (height < HEIGHT_MIN || height > HEIGHT_MAX) {
            errors.add(String.format("Wysokość wolnostojącego piekarnika musi być między %d a %d mm", HEIGHT_MIN, HEIGHT_MAX));
        }

        if (depth < DEPTH_MIN || depth > DEPTH_MAX) {
            errors.add(String.format("Głębokość wolnostojącego piekarnika musi być między %d a %d mm", DEPTH_MIN, DEPTH_MAX));
        }
    }
}
