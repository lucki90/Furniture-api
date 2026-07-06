package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/**
 * Validator for UPPER_DRAINER kitchen cabinet (dish drainer cabinet).
 *
 * <p>Width is restricted to a fixed set matching standard drainer system sizes:
 * 400, 500, 600, 800, 900mm (REJS, PEKA, KESSEBÖHMER, METALTEX standard sizes). Note: 700mm is intentionally excluded —
 * no standard drainer system fits this width.</p>
 */
@Component
public class UpperDrainerKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

    private static final Set<Integer> VALID_WIDTHS = Set.of(400, 500, 600, 800, 900);

    @Override
    protected int getHeightMin() {
        return 300;
    }

    @Override
    protected int getHeightMax() {
        return 900;
    }

    @Override
    protected int getWidthMin() {
        return 400;
    }

    @Override
    protected int getWidthMax() {
        return 900;
    }

    @Override
    protected int getDepthMin() {
        return 280;
    }

    @Override
    protected int getDepthMax() {
        return 320;
    }

    @Override
    protected boolean hasVarnishedFrontValidation() {
        return true;
    }

    @Override
    protected void additionalValidations(CabinetRequest request, List<String> errors) {
        if (!VALID_WIDTHS.contains(request.getWidth())) {
            errors.add(String.format(
                    "Width must be one of the standard drainer sizes: 400, 500, 600, 800 or 900 mm|width=%s",
                    request.getWidth()));
        }
    }
}
