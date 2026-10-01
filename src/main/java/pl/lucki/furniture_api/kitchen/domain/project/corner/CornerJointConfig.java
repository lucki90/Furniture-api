package pl.lucki.furniture_api.kitchen.domain.project.corner;

import org.springframework.lang.Nullable;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerJointType;

/**
 * Połączenie blatów w narożniku po rozstrzygnięciu ustawień i fallbacków ({@link CornerJointConfigResolver}).
 *
 * @param type                   sposób łączenia blatów
 * @param passThroughWallIndex   indeks ściany, której blat przechodzi przez narożnik z wyboru użytkownika;
 *                               {@code null} — decyduje reguła z układu narożnika
 */
public record CornerJointConfig(CornerJointType type, @Nullable Integer passThroughWallIndex) {

    public static final CornerJointConfig DEFAULT = new CornerJointConfig(CornerJointType.LYZWA, null);
}
