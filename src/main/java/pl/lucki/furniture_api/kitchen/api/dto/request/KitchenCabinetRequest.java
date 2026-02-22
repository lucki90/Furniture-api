package pl.lucki.furniture_api.kitchen.api.dto.request;

import lombok.Data;

@Data
public class KitchenCabinetRequest {

    private String cabinetId;
    private String kitchenCabinetType;
    private int width;
    private int height;
}