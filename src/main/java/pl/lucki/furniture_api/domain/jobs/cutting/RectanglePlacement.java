package pl.lucki.furniture_api.domain.jobs.cutting;

import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@Builder
public class RectanglePlacement {
    private final Rectangle rectangle;
    private final int coordinateX;
    private final int coordinateY;
}
