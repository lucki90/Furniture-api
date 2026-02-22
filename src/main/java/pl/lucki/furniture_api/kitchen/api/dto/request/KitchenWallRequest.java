package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request dla wymiarów ściany kuchennej.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KitchenWallRequest {

    @Min(value = 500, message = "Wall length must be at least 500mm")
    @Max(value = 10000, message = "Wall length must be at most 10000mm")
    private int length;

    @Min(value = 1500, message = "Wall height must be at least 1500mm")
    @Max(value = 3500, message = "Wall height must be at most 3500mm")
    private int height;
}
