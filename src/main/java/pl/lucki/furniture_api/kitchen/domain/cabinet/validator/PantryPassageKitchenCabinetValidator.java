package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;

@Component
public class PantryPassageKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

    private static final int MAX_SINGLE_DOOR_WIDTH_MM = 600;
    private static final String MSG_ATTACHED_PLINTH_HEIGHT_REQUIRED =
            "Attached plinth height is required for pantry passage|attachedPlinthHeightMm=null";
    private static final String MSG_ATTACHED_PLINTH_SETBACK_REQUIRED =
            "Attached plinth setback is required for pantry passage|attachedPlinthSetbackMm=null";
    private static final String MSG_ATTACHED_PLINTH_HEIGHT_RANGE =
            "Attached plinth height must be between 0 and 170 mm|attachedPlinthHeightMm=%s";
    private static final String MSG_ATTACHED_PLINTH_SETBACK_RANGE =
            "Attached plinth setback must be between 0 and cabinet depth|attachedPlinthSetbackMm=%s";
    private static final String MSG_INVALID_FRONT_TYPE =
            "Pantry passage supports only ONE_DOOR or TWO_DOORS|frontType=%s";
    private static final String MSG_SINGLE_DOOR_TOO_WIDE =
            "Single-door pantry passage is allowed only up to 600 mm width|width=%s";

    @Override
    protected int getHeightMin() {
        return 1900;
    }

    @Override
    protected int getHeightMax() {
        return 2500;
    }

    @Override
    protected int getWidthMin() {
        return 450;
    }

    @Override
    protected int getWidthMax() {
        return 1400;
    }

    @Override
    protected int getDepthMin() {
        return 120;
    }

    @Override
    protected int getDepthMax() {
        return 120;
    }

    @Override
    protected Integer getShelfMax() {
        return 0;
    }

    @Override
    protected boolean hasVarnishedFrontValidation() {
        return true;
    }

    @Override
    protected void additionalValidations(CabinetRequest request, List<String> errors) {
        FrontTypeEnum frontType = request.getFrontType() != null
                ? request.getFrontType()
                : FrontTypeEnum.TWO_DOORS;
        Integer heightMm = request.getAttachedPlinthHeightMm();
        Integer setbackMm = request.getAttachedPlinthSetbackMm();

        if (frontType != FrontTypeEnum.ONE_DOOR && frontType != FrontTypeEnum.TWO_DOORS) {
            errors.add(String.format(MSG_INVALID_FRONT_TYPE, frontType));
        } else if (frontType == FrontTypeEnum.ONE_DOOR && request.getWidth() > MAX_SINGLE_DOOR_WIDTH_MM) {
            errors.add(String.format(MSG_SINGLE_DOOR_TOO_WIDE, request.getWidth()));
        }

        if (heightMm == null) {
            errors.add(MSG_ATTACHED_PLINTH_HEIGHT_REQUIRED);
        } else if (heightMm < 0 || heightMm > 170) {
            errors.add(String.format(MSG_ATTACHED_PLINTH_HEIGHT_RANGE, heightMm));
        }

        if (setbackMm == null) {
            errors.add(MSG_ATTACHED_PLINTH_SETBACK_REQUIRED);
        } else if (setbackMm < 0 || setbackMm > request.getDepth()) {
            errors.add(String.format(MSG_ATTACHED_PLINTH_SETBACK_RANGE, setbackMm));
        }
    }
}
