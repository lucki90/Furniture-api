package pl.lucki.furniture_api.kitchen.api.dto.response;

import lombok.Data;

@Data
public class CabinetPositionDto {

    private String cabinetId;
    private int x;
    private int y;
    private int width;
    private int height;
}
