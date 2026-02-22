package pl.lucki.furniture_api.kitchen.exception;

import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

/**
 * Wyjątek rzucany gdy szafki nie mieszczą się na ścianie kuchennej.
 */
public class KitchenLayoutException extends BaseValidationException {

    public KitchenLayoutException(String message) {
        super(message);
    }

    public static KitchenLayoutException cabinetExceedsWallWidth(String cabinetId, int cabinetEndX, int wallLength) {
        return new KitchenLayoutException(
                String.format("Cabinet '%s' exceeds wall width: cabinet ends at %dmm but wall length is %dmm",
                        cabinetId, cabinetEndX, wallLength));
    }

    public static KitchenLayoutException cabinetExceedsWallHeight(String cabinetId, int cabinetTopY, int wallHeight) {
        return new KitchenLayoutException(
                String.format("Cabinet '%s' exceeds wall height: cabinet top at %dmm but wall height is %dmm",
                        cabinetId, cabinetTopY, wallHeight));
    }

    public static KitchenLayoutException cabinetsOverlap(String cabinetId1, String cabinetId2) {
        return new KitchenLayoutException(
                String.format("Cabinets '%s' and '%s' overlap on the wall", cabinetId1, cabinetId2));
    }

    public static KitchenLayoutException invalidPosition(String cabinetId, String reason) {
        return new KitchenLayoutException(
                String.format("Invalid position for cabinet '%s': %s", cabinetId, reason));
    }
}
