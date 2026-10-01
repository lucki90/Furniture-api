package pl.lucki.furniture_api.kitchen.exception;

import java.util.Map;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

/**
 * Wyjątek rzucany gdy szafki nie mieszczą się na ścianie kuchennej.
 */
@SuppressWarnings("java:S110") // S110: exception hierarchy intentionally deep
public class KitchenLayoutException extends BaseValidationException {

    private static final String CABINET_ID = "cabinetId";

    public KitchenLayoutException(String code, String logMessage) {
        super(code, logMessage);
    }

    public KitchenLayoutException(String code, String logMessage, Map<String, String> arguments) {
        super(code, logMessage, arguments);
    }

    public static KitchenLayoutException cabinetExceedsWallWidth(String cabinetId, int cabinetEndX, int wallLength) {
        return new KitchenLayoutException(
                "ex.cabinet.exceeds.wall.width",
                String.format("Cabinet '%s' exceeds wall width: cabinet ends at %dmm but wall length is %dmm",
                        cabinetId, cabinetEndX, wallLength),
                Map.of(
                        CABINET_ID, cabinetId,
                        "actual", String.valueOf(cabinetEndX),
                        "max", String.valueOf(wallLength)));
    }

    public static KitchenLayoutException cabinetExceedsWallHeight(String cabinetId, int cabinetTopY, int wallHeight) {
        return new KitchenLayoutException(
                "ex.cabinet.exceeds.wall.height",
                String.format("Cabinet '%s' exceeds wall height: cabinet top at %dmm but wall height is %dmm",
                        cabinetId, cabinetTopY, wallHeight),
                Map.of(
                        CABINET_ID, cabinetId,
                        "actual", String.valueOf(cabinetTopY),
                        "max", String.valueOf(wallHeight)));
    }

    public static KitchenLayoutException cabinetsOverlap(String cabinetId1, String cabinetId2) {
        return new KitchenLayoutException(
                "ex.cabinets.overlap",
                String.format("Cabinets '%s' and '%s' overlap on the wall", cabinetId1, cabinetId2),
                Map.of(
                        "cabinetId1", cabinetId1,
                        "cabinetId2", cabinetId2));
    }

    /**
     * Konflikt szafek w narożniku: {@code ex.cabinets.overlap.cross.wall} albo {@code ex.corner.cabinet.duplicate}
     * z argumentami {@code cabinetId1}, {@code wallType1}, {@code cabinetId2}, {@code wallType2}, {@code level}.
     */
    public static KitchenLayoutException cornerConflict(String code, Map<String, String> arguments) {
        return new KitchenLayoutException(
                code,
                String.format("Corner conflict between cabinets '%s' (%s) and '%s' (%s)",
                        arguments.get("cabinetId1"), arguments.get("wallType1"),
                        arguments.get("cabinetId2"), arguments.get("wallType2")),
                arguments);
    }

    public static KitchenLayoutException invalidPosition(String cabinetId, String reason) {
        return new KitchenLayoutException(
                "ex.cabinet.position.invalid",
                String.format("Invalid position for cabinet '%s': %s", cabinetId, reason),
                Map.of(
                        CABINET_ID, cabinetId,
                        "reason", reason));
    }
}
