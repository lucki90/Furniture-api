package pl.lucki.furniture_api.kitchen.domain.project.corner;

/**
 * Koniec ściany w widoku z wnętrza kuchni.
 *
 * <ul>
 *   <li>{@link #START} — lewa krawędź elewacji ({@code positionX = 0}),</li>
 *   <li>{@link #END} — prawa krawędź elewacji ({@code positionX = widthMm}).</li>
 * </ul>
 *
 * <p>Spójne z frontendem: {@code WallEnd} w {@code service/corner-layout/corner-layout.model.ts}.</p>
 */
public enum WallEnd {
    START,
    END
}
