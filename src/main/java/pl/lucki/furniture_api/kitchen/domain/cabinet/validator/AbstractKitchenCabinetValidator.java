package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import java.util.Objects;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Template Method base class for kitchen cabinet validators.
 *
 * <p>Subclasses must provide dimension bounds via abstract methods.
 * Shelf and varnished-front validation are opt-in via hook overrides.</p>
 *
 * <p>Validation order (final):</p>
 * <ol>
 *   <li>null guard → throws immediately</li>
 *   <li>height</li>
 *   <li>width</li>
 *   <li>depth</li>
 *   <li>shelf quantity (when {@link #getShelfMax()} is non-null)</li>
 *   <li>additional cabinet-specific checks ({@link #additionalValidations})</li>
 *   <li>varnished-front material (when {@link #hasVarnishedFrontValidation()} is true)</li>
 *   <li>throw if any errors collected</li>
 * </ol>
 */
public abstract class AbstractKitchenCabinetValidator implements KitchenCabinetValidator {

    protected static final String REQ_NULL = "Request must not be null|request=null";
    protected static final String MSG_HEIGHT = "Height must be in the range %d-%d mm|height=%s";
    protected static final String MSG_WIDTH_RANGE = "Width must be between %d and %d mm|width=%s";
    protected static final String MSG_DEPTH = "Depth must be between %d and %d mm|depth=%s";
    protected static final String MSG_SHELF_Q = "Shelf quantity must be between %d and %d|shelfQuantity=%s";
    protected static final String MSG_FRONT_MATERIAL_NULL = "Varnished front requires specifying front material (MDF)|frontMaterial=null";
    protected static final String MSG_FRONT_MATERIAL_WRONG = "Varnished front must use MDF material|frontMaterial=%s";

    /**
     * Template method — defines validation order.
     */
    @Override
    public final void validate(CabinetRequest request, List<String> errors) {
        if (request == null) {
            errors.add(REQ_NULL);
            throw new KitchenServiceValidationException(errors);
        }
        doValidateHeight(request, errors);
        doValidateWidth(request, errors);
        doValidateDepth(request, errors);
        if (getShelfMax() != null) {
            doValidateShelfQuantity(request, errors);
        }
        additionalValidations(request, errors);
        if (hasVarnishedFrontValidation()) {
            doValidateVarnishedFront(request, errors);
        }
        if (!errors.isEmpty()) {
            throw new KitchenServiceValidationException(errors);
        }
    }

    // ---- Abstract dimension bounds ----

    protected abstract int getHeightMin();

    protected abstract int getHeightMax();

    protected abstract int getWidthMin();

    protected abstract int getWidthMax();

    protected abstract int getDepthMin();

    protected abstract int getDepthMax();

    // ---- Optional hooks ----

    /**
     * Minimum shelf count. Used only when {@link #getShelfMax()} is non-null.
     */
    protected int getShelfMin() {
        return 0;
    }

    /**
     * Maximum shelf count. Return {@code null} (default) to skip shelf validation entirely.
     */
    protected Integer getShelfMax() {
        return null;
    }

    /**
     * Return {@code true} to validate varnished-front material (cabinets that have a door/front). Default:
     * {@code false}.
     */
    protected boolean hasVarnishedFrontValidation() {
        return false;
    }

    /**
     * Cabinet-specific extra validations (e.g. drawer model, hood screen height). Called after H/W/D/shelf checks,
     * before varnished-front check.
     */
    protected void additionalValidations(CabinetRequest request, List<String> errors) {
    }

    // ---- Private shared implementations ----

    private void doValidateHeight(CabinetRequest request, List<String> errors) {
        int h = request.getHeight();
        if (h < getHeightMin() || h > getHeightMax()) {
            errors.add(String.format(MSG_HEIGHT, getHeightMin(), getHeightMax(), h));
        }
    }

    private void doValidateWidth(CabinetRequest request, List<String> errors) {
        int w = request.getWidth();
        if (w < getWidthMin() || w > getWidthMax()) {
            errors.add(String.format(MSG_WIDTH_RANGE, getWidthMin(), getWidthMax(), w));
        }
    }

    private void doValidateDepth(CabinetRequest request, List<String> errors) {
        int d = request.getDepth();
        if (d < getDepthMin() || d > getDepthMax()) {
            errors.add(String.format(MSG_DEPTH, getDepthMin(), getDepthMax(), d));
        }
    }

    private void doValidateShelfQuantity(CabinetRequest request, List<String> errors) {
        int qty = request.getShelfQuantity();
        if (qty < getShelfMin() || qty > getShelfMax()) {
            errors.add(String.format(MSG_SHELF_Q, getShelfMin(), getShelfMax(), qty));
        }
    }

    private void doValidateVarnishedFront(CabinetRequest request, List<String> errors) {
        if (!request.isVarnishedFront()) {
            return;
        }
        if (request.getMaterialRequest() == null || request.getMaterialRequest().getFrontMaterial() == null) {
            errors.add(MSG_FRONT_MATERIAL_NULL);
        } else if (!Objects.equals(request.getMaterialRequest().getFrontMaterial(), MaterialCode.BOARD_MDF)) {
            errors.add(String.format(MSG_FRONT_MATERIAL_WRONG, request.getMaterialRequest().getFrontMaterial()));
        }
    }
}
