package pl.lucki.furniture_api.domain.jobs.cutting;

import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Builder
@Data
@RequiredArgsConstructor
public class Rectangle {

    private final int width;
    private final int height;

}
