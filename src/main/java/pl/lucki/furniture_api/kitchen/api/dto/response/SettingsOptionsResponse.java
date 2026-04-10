package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Available option values for settings dropdowns. Returned by {@code GET /api/furniture/settings/options}.
 *
 * <p>Frontend uses these lists to populate select controls instead of hardcoding values.
 * Future iterations can move these to a DB-backed config table managed from the admin panel.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettingsOptionsResponse {

    /**
     * Available plinth height options in mm.
     */
    private List<Integer> plinthHeights;

    /**
     * Available countertop thickness options in mm.
     */
    private List<Integer> countertopThicknesses;

    /**
     * Available upper filler (blenda górna) height options in mm.
     */
    private List<Integer> upperFillerHeights;

    /**
     * Available enclosure distance-from-wall options in mm.
     */
    private List<Integer> distanceFromWallOptions;
}
